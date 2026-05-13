package br.com.pereiraeng.math.advanced.swing.statistics;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Calendar;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.SpinnerNumberModel;

import br.com.pereiraeng.core.ExtendedMath;
import br.com.pereiraeng.math.advanced.dsp.Filter;
import br.com.pereiraeng.math.advanced.dsp.Filter.FilterType;
import br.com.pereiraeng.math.advanced.swing.input.FilterInput;
import br.com.pereiraeng.swing.Grade;
import br.com.pereiraeng.swing.input.ButtonInput;
import br.com.pereiraeng.swing.input.time.PeriodInput;

public class MedStatToolsPanel extends JTabbedPane implements ActionListener {
	private static final long serialVersionUID = 6818587451717708331L;

	private static final String[] RED_OPS = { "Eliminação", "Soma", "Média", "Média quadrática", "Máximo", "Mínimo" };

	private static final char EXC = 'e', SUM = '+', MED = 'm', SUM2 = '2', MAX = 'g', MIN = 'p';

	public static final String TITLE = "Ferramentas estatísticas";

	public static final String SPLINE_COMM = "SS";

	public static final String HRM_COMM = "SH";

	public static final String FREQ_RED_COMM = "FR";

	public static final String FREQ_AUM_COMM = "FA";

	private PeriodInput pi;

	private JCheckBox fi;

	private ButtonInput<Filter> fib;

	private JComboBox<String> rfm;

	private JSpinner fas, frs;

	public MedStatToolsPanel(ActionListener listener, Calendar[] cs, int f) {
		this.listener = listener;
		JTabbedPane tp = new JTabbedPane();

		// -------------------------------------------------

		Grade grade = new Grade();
		int i = 0;

		grade.add(new JLabel("Janela de análise"), 0, i++, 1, 1);
		this.pi = new PeriodInput(cs[0], cs[1], false);
		grade.add(pi, 0, i++, 1, 1);
		grade.add(new JSeparator(), 0, i++, 1, 1);

		grade.add(new JLabel("Curvas de tendência"), 0, i++, 1, 1);

		JButton bt = new JButton("Análise harmônica");
		bt.setActionCommand(HRM_COMM);
		bt.addActionListener(this);
		grade.add(bt, 0, i, 1, 1);

		grade.add(fi = new JCheckBox("Aplicar filtro", true), 1, i, 1, 1);

		Filter def = new Filter(FilterType.SPECIAL, 2, ExtendedMath.TWO_PI / 480);
		this.fib = new ButtonInput<Filter>(new FilterInput(def), "Inserir filtro");
		grade.add(fib, 2, i++, 1, 1);

		bt = new JButton("Splines interpoladores");
		bt.setActionCommand(SPLINE_COMM);
		bt.addActionListener(this);
		grade.add(bt, 0, i++, 1, 1);

		tp.addTab("Curvas de tendência", grade);

		// -------------------------------------------------

		grade = new Grade();
		i = 0;

		grade.add(new JLabel("Espaçar medições"), 0, i++, 2, 1);

		grade.add(new JLabel("Método de agrupamento"), 0, i, 1, 1);

		this.rfm = new JComboBox<>(RED_OPS);
		grade.add(rfm, 1, i++, 1, 1);

		grade.add(new JLabel("Nova frequência (min.)"), 0, i, 1, 1);

		grade.add(this.frs = new JSpinner(new SpinnerNumberModel(f, f, Integer.MAX_VALUE, f)), 1, i++, 1, 1);

		bt = new JButton("Reduzir");
		bt.setActionCommand(FREQ_RED_COMM);
		bt.addActionListener(this);
		grade.add(bt, 0, i++, 2, 1);

		grade.add(new JSeparator(), 0, i++, 2, 1);

		grade.add(new JLabel("Inserir medições"), 0, i++, 2, 1);

		grade.add(new JLabel("Nova frequência (min.)"), 0, i, 1, 1);

		grade.add(this.fas = new JSpinner(new SpinnerNumberModel(f, 1, f, 1)), 1, i++, 1, 1);

		bt = new JButton("Aumentar");
		bt.setActionCommand(FREQ_AUM_COMM);
		bt.addActionListener(this);
		grade.add(bt, 0, i++, 2, 1);

		addTab("Alterar frequência", grade);
	}

	private ActionListener listener;

	@Override
	public void actionPerformed(ActionEvent event) {
		if (listener != null)
			listener.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, event.getActionCommand()));
	}

	public Calendar[] getPeriod() {
		return pi.get();
	}

	public Filter getFilter() {
		return fib.get();
	}

	public boolean isFiltering() {
		return fi.isSelected();
	}

	/**
	 * 
	 * @return operação selecionada
	 *         <ul>
	 *         <li>'e' eliminação;</i>
	 *         <li>'+' soma;</i>
	 *         <li>'m' média;</i>
	 *         <li>'2' média quadrática;</i>
	 *         <li>'g' máximo;</i>
	 *         <li>'p' mínimo.</i>
	 *         </ul>
	 */
	public char getSelectedFreqRedMethod() {
		char op = ' ';
		switch (rfm.getSelectedIndex()) {
		case 0:
			op = EXC;
			break;
		case 1:
			op = SUM;
			break;
		case 2:
			op = MED;
			break;
		case 3:
			op = SUM2;
			break;
		case 4:
			op = MAX;
			break;
		case 5:
			op = MIN;
			break;
		}
		return op;
	}

	public int getNewFreq(boolean aum) {
		return ((Number) (aum ? fas.getValue() : frs.getValue())).intValue();
	}
}
