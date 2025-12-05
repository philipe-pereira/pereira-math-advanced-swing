package br.com.pereiraeng.math.advanced.swing.chart;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;

import br.com.pereiraeng.math.advanced.dsp.Filter;
import br.com.pereiraeng.math.advanced.dsp.FourierSerie;
import br.com.pereiraeng.math.advanced.dsp.FourierSerieSampled;
import br.com.pereiraeng.math.advanced.dsp.HarmSerieSampled;
import br.com.pereiraeng.math.advanced.dsp.PairFourierSerie;
import br.com.pereiraeng.math.advanced.dsp.PairFourierSerieSampled;
import br.com.pereiraeng.math.advanced.swing.input.FilterInput;
import br.com.pereiraeng.math.swing.chart.AdvChart;
import br.com.pereiraeng.math.swing.chart.Curve;
import br.com.pereiraeng.swing.input.ButtonInput;
import br.com.pereiraeng.swing.table.Table;

/**
 * 
 * @author Philipe PEREIRA
 *
 */
public class FourierChart extends JPanel implements ActionListener, TableModelListener {
	private static final long serialVersionUID = -2729452379077075639L;

	// constantes

	public static final int DFT_OPT = 0;

	public static final int DCT_OPT = 1;

	// dados

	/**
	 * curvas amostradas (por ora, não se guarda os x's e y's, mas os coeficientes
	 * da série de Fourier completa)
	 */
	private Map<String, FourierSerieSampled> fsss;

	/**
	 * curvas harmônicas
	 */
	private Map<String, HarmSerieSampled> hss;

	private static final String[] TAB_HEADER = new String[] { "Curva", "Amst.", "Sér. Hr.", "Filt.", "Trunc." };

	// parte gráfica

	private JCheckBox tr;
	private JSpinner max;
	private JSpinner periodSp;
	private ButtonInput<Filter> fib;

	//

	private JPanel cs;

	private Table ct;
	private AdvChart ep;

	private ComplexDiscChart<String> cdc;

	public FourierChart(int width, int height) {
		this(width, height, 7 * 24 * 60 * 60., true, null, true, 140, true);
	}

	/**
	 * 
	 * @param width
	 * @param height
	 * @param T      período sobre o qual se supõe periodicidade, em segundos
	 * @param def
	 * @param trunc
	 */
	public FourierChart(int width, int height, double T, Filter def, int trunc) {
		this(width, height, T, false, def, false, trunc, false);
	}

	/**
	 * 
	 * @param width
	 * @param height
	 * @param T      período sobre o qual se supõe periodicidade, em segundos
	 * @param wCh
	 * @param def
	 * @param fCh
	 * @param trunc
	 * @param tCh
	 */
	private FourierChart(int width, int height, double T, boolean wCh, Filter def, boolean fCh, int trunc,
			boolean tCh) {
		super(new BorderLayout());
		JPanel p = new JPanel();

		ButtonGroup bg = new ButtonGroup();

		JRadioButton rb = new JRadioButton("tempo", true);
		bg.add(rb);
		rb.setActionCommand("TM");
		rb.addActionListener(this);
		p.add(rb);

		rb = new JRadioButton("frequência");
		bg.add(rb);
		rb.setActionCommand("FQ");
		rb.addActionListener(this);
		p.add(rb);

		this.periodSp = new JSpinner(new SpinnerNumberModel(T, 1., T, 1.));
		this.periodSp.setVisible(wCh);
		p.add(periodSp);

		this.fib = new ButtonInput<Filter>(new FilterInput(def), "Inserir filtro");
		this.fib.setVisible(fCh);
		p.add(this.fib);

		p.add(tr = new JCheckBox("Truncar", trunc > 0));
		tr.setVisible(tCh);
		p.add(max = new JSpinner(new SpinnerNumberModel(trunc, 0, 4000, 1)));
		max.setVisible(tCh);

		super.add(p, BorderLayout.NORTH);

		// ------------------------------------------

		this.cs = new JPanel(new CardLayout());
		p = new JPanel(new BorderLayout());
		p.add(ep = new AdvChart(width, height, false, null), BorderLayout.CENTER);
		p.add(ct = new Table(0, TAB_HEADER), BorderLayout.EAST);
		ct.setColumnsWidth(60);
		ct.setPreferredSize(new Dimension(TAB_HEADER.length * 60 + 20, -1));
		ct.setColumnClass(Boolean.class);
		ct.setColumnClass(String.class, 0);
		ct.addTableModelListener(this);
		this.cs.add(p, "TM");

		this.cs.add(cdc = new ComplexDiscChart<>(width, height), "FQ");

		super.add(this.cs, BorderLayout.CENTER);
	}

	public void calculate(int m) {
		for (String key : fsss.keySet())
			calculate(key, m);
	}

	public void calculate(String key, int m) {
		double newT = ((Number) this.periodSp.getValue()).doubleValue();

		if (hss == null)
			hss = new HashMap<>();
		else
			hss.clear();

		FourierSerieSampled fss = fsss.get(key);
		cdc.add(key, fss.getSerie());

		// reconstroi o sinal a partir da série de Fourier (com double precision)
		double[][] ty = FourierSerieSampled.getSerie(fss);
		double dt = ty[0][1] - ty[0][0];
		int pts = ty[0].length;

//			// teste: a curva reconstruída deve ser igual à amostrada
//			 ep.put("F", new Curve(ty[0], ty[1], Color.RED.darker(), "F"));

		// compressão e erro
		FourierSerieSampled fssNewPeriod = null;
		PairFourierSerieSampled pfssNewPeriod = null;
		if (m == DFT_OPT) {
			fssNewPeriod = FourierSerieSampled.getFourierSerie(ty[0], ty[1], dt, newT);
			cdc.add("H" + key, fssNewPeriod.getSerie());
			hss.put(key, fssNewPeriod);
		} else if (m == DCT_OPT) {
			pfssNewPeriod = PairFourierSerieSampled.getPairFourierSerie(ty[0], ty[1], dt, newT);
			cdc.add("H" + key, pfssNewPeriod.getSerie());
			hss.put(key, pfssNewPeriod);
		}

		// filtragem
		FourierSerieSampled fssNewPeriodFilter = null;
		PairFourierSerieSampled pfssNewPeriodFilter = null;
		Filter filter = this.fib.get();
		if (filter != null) {
			if (m == DFT_OPT) {
				fssNewPeriodFilter = new FourierSerieSampled(fssNewPeriod, filter);
				cdc.add("F" + key, fssNewPeriodFilter.getSerie());
				hss.put("F" + key, fssNewPeriodFilter);
			} else if (m == DCT_OPT) { // TODO parece que já está funcionando...
				pfssNewPeriodFilter = new PairFourierSerieSampled(pfssNewPeriod, filter);
				cdc.add("F" + key, pfssNewPeriodFilter.getSerie());
				hss.put("F" + key, pfssNewPeriodFilter);
			}
		}

		// truncagem
		FourierSerieSampled fssNewPeriodTrunc = null;
		PairFourierSerieSampled pfssNewPeriodTrunc = null;
		if (tr.isSelected()) {
			if (m == DFT_OPT) {
				fssNewPeriodTrunc = new FourierSerieSampled(fssNewPeriod, ((Number) this.max.getValue()).intValue());
				cdc.add("T" + key, fssNewPeriodTrunc.getSerie());
				hss.put("T" + key, fssNewPeriodTrunc);
			} else if (m == DCT_OPT) { // TODO parece que já está funcionando...
				pfssNewPeriodTrunc = new PairFourierSerieSampled(pfssNewPeriod,
						((Number) this.max.getValue()).intValue());
				cdc.add("T" + key, pfssNewPeriodTrunc.getSerie());
				hss.put("T" + key, pfssNewPeriodTrunc);
			}
		}

		// ----------------------------------------------

		// montar novos vetores com os valores da nova função e calcular o erro
		double[] h = new double[pts];
		double[] hf = null, ht = null;
		if (fssNewPeriodFilter != null || pfssNewPeriodFilter != null)
			hf = new double[pts];
		if (fssNewPeriodTrunc != null || pfssNewPeriodTrunc != null)
			ht = new double[pts];
		double erro = 0., errof = 0., errot = 0.;
		for (int j = 0; j < pts; j++) {
			if (m == DFT_OPT) {
				h[j] = FourierSerie.dft(fssNewPeriod.getOffset() + j * dt, fssNewPeriod.getCoefs(),
						fssNewPeriod.getFf());
				if (fssNewPeriodFilter != null)
					hf[j] = FourierSerie.dft(fssNewPeriodFilter.getOffset() + j * dt, fssNewPeriodFilter.getCoefs(),
							fssNewPeriodFilter.getFf());
				if (fssNewPeriodTrunc != null)
					ht[j] = FourierSerie.dft(fssNewPeriodTrunc.getOffset() + j * dt, fssNewPeriodTrunc.getCoefs(),
							fssNewPeriodTrunc.getFf());
			} else if (m == DCT_OPT) {
				h[j] = PairFourierSerie.dct(pfssNewPeriod.getOffset() + j * dt, pfssNewPeriod.getCoefsD(),
						pfssNewPeriod.getFf(), pfssNewPeriod.getOffset(), dt);
				if (pfssNewPeriodFilter != null)
					hf[j] = PairFourierSerie.dct(pfssNewPeriodFilter.getOffset() + j * dt,
							pfssNewPeriodFilter.getCoefsD(), pfssNewPeriodFilter.getFf(),
							pfssNewPeriodFilter.getOffset(), dt);
				if (pfssNewPeriodTrunc != null)
					ht[j] = PairFourierSerie.dct(pfssNewPeriodTrunc.getOffset() + j * dt,
							pfssNewPeriodTrunc.getCoefsD(), pfssNewPeriodTrunc.getFf(), pfssNewPeriodTrunc.getOffset(),
							dt);
			}
			erro += Math.pow(ty[1][j] - h[j], 2);
			if (hf != null)
				errof += Math.pow(ty[1][j] - hf[j], 2);
			if (ht != null)
				errot += Math.pow(ty[1][j] - ht[j], 2);
		}
		erro = Math.sqrt(erro) / (pts - 1);
		if (m == DFT_OPT)
			fssNewPeriod.setError(erro);
		else
			pfssNewPeriod.setError(erro);
		if (hf != null) {
			errof = Math.sqrt(errof) / (pts - 1);
			fssNewPeriodFilter.setError(errof);
		}
		if (ht != null) {
			errot = Math.sqrt(errot) / (pts - 1);
//			pfssNewPeriodTrunc.setError(errot);
		}

		// repassar ao gráfico
		ep.put("H" + key, new Curve(ty[0], h, Color.BLUE, key));
		if (hf != null)
			ep.put("F" + key, new Curve(ty[0], hf, Color.MAGENTA, "F" + key));
		if (ht != null)
			ep.put("T" + key, new Curve(ty[0], ht, Color.PINK, "T" + key));

		ep.repaint();
	}

	/**
	 * Função que adiciona ao gráfico uma série temporal a partir dos pares de
	 * pontos (t's e y's)
	 * 
	 * @param label etiqueta da série
	 * @param t     série temporal
	 * @param y     sinal amostrado
	 * @param dt    espaço entre duas amostras (não precisa ser necessariamente a
	 *              distância entre as medições - afinal, se trata de
	 *              {@link FourierSerie#nudft(double, double[], double[])} - mas
	 *              neste caso poderá ocorrer problemas de dispersão espectral)
	 * @param T     largura do domínio do sinal
	 * @param color curva da curva a ser plotada para o sinal
	 * @return coeficientes da série harmônica
	 */
	public FourierSerieSampled put(String label, double[] t, double[] y, double dt, double T, Color color) {
		// curva medida
		this.ep.put(label, new Curve(t, y, color, label));
		// solução exata (i.e., fss == y return true)
		FourierSerieSampled fss = FourierSerieSampled.getFourierSerie(t, y, dt, T);
		putFourier(label, fss);

		return fss;
	}

	/**
	 * Função que adiciona ao gráfico uma série temporal a partir dos coeficientes
	 * da série harmônica
	 * 
	 * @param label etiqueta da série
	 * @param color curva da curva a ser plotada para o sinal
	 * @param fss   coeficientes da série harmônica
	 */
	public void put(String label, Color color, FourierSerieSampled fss) {
		// solução exata (i.e., fss == y return true)
		double[][] ty0 = FourierSerieSampled.getSerie(fss);
		// curva reconstruída
		ep.put(label, new Curve(ty0[0], ty0[1], Color.MAGENTA, "I"));
		putFourier(label, fss);
	}

	private FourierSerieSampled putFourier(String label, FourierSerieSampled fss) {
		if (fsss == null)
			fsss = new HashMap<>();
		fsss.put(label, fss);
		cdc.add(label, fss.getSerie());
		ct.addRow(new Object[] { label, true, true, true, true });
		return fss;
	}

	// -----------------------------------------------------------------

	@Override
	public void actionPerformed(ActionEvent event) {
		String command = event.getActionCommand();
		switch (command) {
		case "TM":
		case "FQ":
			((CardLayout) this.cs.getLayout()).show(this.cs, command);
			break;
		default:
			break;
		}
	}

	@Override
	public void tableChanged(TableModelEvent event) {
		if (event.getType() == TableModelEvent.UPDATE && event.getColumn() > 0) {
			System.out.println(event);
			// TODO control visibility setDrawable
		}
	}
}
