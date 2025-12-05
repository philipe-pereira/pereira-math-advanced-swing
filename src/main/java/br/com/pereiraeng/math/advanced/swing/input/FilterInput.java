package br.com.pereiraeng.math.advanced.swing.input;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import br.com.pereiraeng.swing.Grade;
import br.com.pereiraeng.swing.input.DoubleInput;
import br.com.pereiraeng.swing.input.Input;
import br.com.pereiraeng.core.ExtendedMath;
import br.com.pereiraeng.math.advanced.dsp.Filter;
import br.com.pereiraeng.math.advanced.dsp.Filter.FilterType;

public class FilterInput extends Grade implements Input<Filter>, ActionListener, ChangeListener {
	private static final long serialVersionUID = 1L;

	public FilterInput() {
		this(null);
	}

	public FilterInput(Filter f) {
		// tipo de filtro
		add(new JLabel("Tipo de filtro"), 0, 0, 1, 1);
		JComboBox<FilterType> cb = new JComboBox<>(FilterType.values());
		cb.addActionListener(this);
		add(cb, 1, 0, 1, 1);

		// ordem
		add(new JLabel("Ordem"), 0, 1, 1, 1);
		JSpinner s = new JSpinner(new SpinnerNumberModel(2, 1, 5, 1));
		s.addChangeListener(this);
		add(s, 1, 1, 1, 1);

		// frequência de corte (múltiplo da fundamental)
		add(new JLabel("Frequência de corte"), 0, 2, 2, 1);

		ButtonGroup bg = new ButtonGroup();

		this.freq = true;

		JRadioButton b = new JRadioButton("Frequência", true);
		bg.add(b);
		b.addActionListener(this);
		add(b, 0, 3, 1, 1);

		b = new JRadioButton("Tempo");
		bg.add(b);
		b.addActionListener(this);
		add(b, 1, 3, 1, 1);

		DoubleInput di = new DoubleInput(8);
		add(di, 0, 4, 2, 1);

		set(f);
	}

	@Override
	public Filter get() {
		FilterType ft = (FilterType) ((JComboBox<?>) this.getComponent(1)).getSelectedItem();
		if(ft==null)
			return null;
		int order = (int) ((JSpinner) this.getComponent(3)).getValue();
		boolean f = ((JRadioButton) this.getComponent(5)).isSelected();
		double cutoff = (Double) ((DoubleInput) this.getComponent(7)).get();

		return new Filter(ft, order, f ? cutoff : ExtendedMath.TWO_PI / cutoff);
	}

	@Override
	public void set(Filter f) {
		JComboBox<?> cbf = (JComboBox<?>) this.getComponent(1);
		JSpinner spO = (JSpinner) this.getComponent(3);
		((JRadioButton) this.getComponent(5)).setSelected(true);
		DoubleInput di = (DoubleInput) this.getComponent(7);
		if (f == null) {
			cbf.setSelectedIndex(-1);
			spO.setValue(1);
			di.set(1.);
		} else {
			cbf.setSelectedItem(f.getType());
			Object[] params = f.getParams();
			spO.setValue(params[0]);
			di.set((Double) params[1]);
		}
	}

	@Override
	public Component getComponent() {
		return this;
	}

	// ---------------------------------------------------------------

	private ActionListener listener;

	public void addActionListener(ActionListener listener) {
		this.listener = listener;
	}

	/**
	 * flag que indica se o valor mostrado na caixa de texto é o da frequência de
	 * corte (<code>true</code>) ou do período de tempo associada
	 */
	private transient boolean freq;

	@Override
	public void actionPerformed(ActionEvent event) {
		Object source = event.getSource();
		if (source instanceof JRadioButton) {
			boolean f = ((JRadioButton) this.getComponent(5)).isSelected();
			if (freq ^ f) {
				DoubleInput di = (DoubleInput) this.getComponent(7);
				di.set(ExtendedMath.TWO_PI / di.get());
			}
			this.freq = f;
		} else { // combo box - tipo de filtro
			if (listener != null)
				listener.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "TYPE"));
		}
	}

	@Override
	public void stateChanged(ChangeEvent event) {
		// spinner - ordem do filtro
		if (listener != null)
			listener.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "ORDER"));
	}
}