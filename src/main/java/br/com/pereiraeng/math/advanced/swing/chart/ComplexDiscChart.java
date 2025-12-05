package br.com.pereiraeng.math.advanced.swing.chart;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

import br.com.pereiraeng.math.Complex;
import br.com.pereiraeng.math.advanced.dsp.HarmSerie;
import br.com.pereiraeng.math.swing.chart.DiscChart;

/**
 * Classe do objeto gráfico do gráfico discreto do módulo e fase de uma série
 * inteira de números complexos
 * 
 * @author Philipe PEREIRA
 * @data October 13th, 2020
 *
 */
public class ComplexDiscChart<K> extends JPanel implements ActionListener {
	private static final long serialVersionUID = 688203350501802228L;

	private Map<K, HarmSerie> series;

	private JRadioButton mrb;

	private DiscChart disc;

	// TODO nyquist (x e y para o módulo e fase; w paramétrico) e 3D (x para o
	// inteiro, y e z para o módulo e fase)

	/**
	 * só se mostra um por vez
	 */
	private JComboBox<K> spectres;

	public ComplexDiscChart(int width, int height) {
		super(new BorderLayout());

		JPanel p0 = new JPanel();

		spectres = new JComboBox<>();
		spectres.addActionListener(this);
		spectres.setActionCommand("S");
		p0.add(spectres);

		ButtonGroup bg = new ButtonGroup();

		this.mrb = new JRadioButton("Módulo", true);
		bg.add(mrb);
		mrb.addActionListener(this);
		mrb.setActionCommand("MOD");
		p0.add(mrb);

		JRadioButton rb = new JRadioButton("Ângulo", false);
		bg.add(rb);
		rb.addActionListener(this);
		rb.setActionCommand("ANG");
		p0.add(rb);

		super.add(p0, BorderLayout.NORTH);

		super.add(this.disc = new DiscChart(width, height), BorderLayout.CENTER);

	}

	private transient Complex[] cn;

	public void setCoefs(Complex[] cn) {
		this.cn = cn;
		setSpectre();
	}

	// listener's

	private transient boolean innerChange = true;

	private transient HarmSerie selected;

	@Override
	public void actionPerformed(ActionEvent event) {
		switch (event.getActionCommand()) {
		case "MOD":
		case "ANG":
			setSpectre();
			break;
		case "S": // select
			if (!innerChange) {
				String label = (String) this.spectres.getSelectedItem();
				this.selected = series.get(label);
				setCoefs(this.selected.getCoefs());
			}
			break;
		default:
			break;
		}
	}

	private void setSpectre() {
		if (cn != null) {
			float[] vs = new float[cn.length];
			for (int i = 0; i < cn.length; i++)
				vs[i] = (float) (mrb.isSelected() ? cn[i].getMod() : Math.toDegrees(cn[i].getArg()));
			this.disc.setBars(vs);
		} else
			this.disc.clear();
	}

	public void add(K key, HarmSerie serie) {
		// ver se já não está no ComboBox (e se não estiver, add)
		boolean add = true;
		for (int i = 0; i < spectres.getItemCount(); i++) {
			if (key.equals(spectres.getItemAt(i))) {
				add = false;
				break;
			}
		}
		if (add) {
			innerChange = true;
			spectres.addItem(key);
			spectres.setSelectedIndex(-1);
			innerChange = false;
		}
		if (series == null)
			series = new HashMap<>();
		series.put(key, serie);
	}
}
