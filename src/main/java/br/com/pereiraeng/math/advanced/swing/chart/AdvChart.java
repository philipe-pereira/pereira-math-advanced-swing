package br.com.pereiraeng.math.advanced.swing.chart;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Collection;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import br.com.pereiraeng.core.ColorUtils;
import br.com.pereiraeng.drawing.GraphicsExporter;
import br.com.pereiraeng.icons.Icons;
import br.com.pereiraeng.icons.PereiraIcon;
import br.com.pereiraeng.math.set.RealInterval;
import br.com.pereiraeng.math.swing.chart.Chart;
import br.com.pereiraeng.math.swing.chart.Curve;
import br.com.pereiraeng.math.swing.chart.Plotable;
import br.com.pereiraeng.math.swing.chart.grid.NumGrid;
import br.com.pereiraeng.math.swing.input.IntervalInput;
import br.com.pereiraeng.math.timeseries.DtD;
import br.com.pereiraeng.swing.Grid;

/**
 * Painel sobre o qual serão desenhado um gráfico, com pontos, curvas e áreas,
 * assim como {@link Chart}, porém o painel também contém:
 * 
 * <ul>
 * <li>legenda, com controle de visibilidade;</i>
 * <li>ajuste dos intervalos da janela;</i>
 * <li>botão de exportação para
 * {@link GraphicsExporter#exportChart(java.awt.Component, Chart) vários
 * formatos};</i>
 * <li>par default, a forma como o zoom é modificado é escolhida na
 * {@link Chart#setZoomPopUp(boolean) caixa de pop-up}</i>
 * </ul>
 * 
 * @author Philipe PEREIRA
 */
public class AdvChart extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	protected Chart<String> chart;

	/**
	 * Construtor do gráfico avançado
	 * 
	 * @param width             largura, em pixels
	 * @param height            altura, em pixels
	 * @param showZero          se <code>true</code>, o ponto do zero é mostrado
	 *                          quando se redesenha o gráfico
	 * @param firstColumnHeader nome das curvas para o cabeçalho das legendas,
	 *                          <code>null</code> para não ter legenda
	 */
	public AdvChart(int width, int height, boolean showZero, String firstColumnHeader) {
		this(width, height, showZero, firstColumnHeader, true);
	}

	/**
	 * Construtor do gráfico avançado
	 * 
	 * @param width             largura, em pixels
	 * @param height            altura, em pixels
	 * @param showZero          se <code>true</code>, o ponto do zero é mostrado
	 *                          quando se redesenha o gráfico
	 * @param firstColumnHeader nome das curvas para o cabeçalho das legendas,
	 *                          <code>null</code> para não ter legenda
	 * @param south             <code>true</code> para os
	 *                          {@link #getExtraButtonsPanel() botões adicionais}
	 *                          estarem abaixo do gráfico, <code>false</code> para
	 *                          estarem acima
	 */
	public AdvChart(int width, int height, boolean showZero, String firstColumnHeader, boolean south) {
		super(new BorderLayout());

		this.chart = new Chart<>(width, height, new NumGrid(true), showZero, false);
		this.chart.setZoomPopUp(true);

		add(chart, BorderLayout.CENTER);

		if (firstColumnHeader != null) {
			JPanel panel = new JPanel();
			panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

			JScrollPane sp = new JScrollPane(chart.getLegend(firstColumnHeader, true));
			sp.setPreferredSize(new Dimension(200, 183));
			panel.add(sp);

			add(panel, BorderLayout.EAST);
		}

		JPanel panel = new JPanel();

		// enquadrar
		JButton b = new JButton(PereiraIcon.ZOOM.create());
		b.setPreferredSize(Icons.DIM_BUTTON_ICON);
		b.setToolTipText("Alterar a janela de zoom do gráfico");
		b.setActionCommand("ZOOM");
		b.addActionListener(this);
		panel.add(b);

		// exportar
		b = new JButton(PereiraIcon.EXPORT.create());
		b.setPreferredSize(Icons.DIM_BUTTON_ICON);
		b.setToolTipText("Exportar gráfico");
		b.setActionCommand("EXPORT");
		b.addActionListener(this);
		panel.add(b);

		add(panel, south ? BorderLayout.SOUTH : BorderLayout.NORTH);
	}

	public Chart<String> getChart() {
		return this.chart;
	}

	public JPanel getEastPanel() {
		return (JPanel) getComponent(1);
	}

	public JPanel getExtraButtonsPanel() {
		return (JPanel) getComponent(2);
	}

	// --------------- MÉTODOS DE INTERFACEAMENTO ---------------

	public void setTrack(Color color) {
		this.chart.setTrack(color);
	}

	public void setxLabel(String text) {
		this.chart.setxLabel(text);
	}

	public void setyLabel(String text) {
		this.chart.setyLabel(text);
	}

	public void setTitle(String text) {
		this.chart.setTitle(text);
	}

	public void setGrid(Grid grid) {
		this.chart.setGrid(grid);
	}

	/**
	 * Função que adiciona um dado objeto gráfico a ser desenhado no gráfico
	 * 
	 * @param key      sequência de caracteres que designa o objeto gráfico
	 * @param plotable objeto {@link Plotable}
	 */
	public void put(String key, Plotable plotable) {
		this.chart.put(key, plotable);
	}

	/**
	 * Função que adiciona um conjunto de curvas a serem desenhadas no gráfico
	 * 
	 * @param curves objeto de registro dos dados numéricos
	 */
	public void put(DtD<? extends Number, ? extends Number> curves) {
		for (int i = 0; i < curves.length(); i++) {
			String label = curves.getLabel(i);
			put(label, new Curve(curves.getValues(i), ColorUtils.getColor(i), label));
		}
	}

	/**
	 * Função que retira um dado objeto gráfico que estava pintado na tela
	 * 
	 * @param key sequência de caracteres de designa o objeto gráfico
	 */
	public void remove(Object key) {
		this.chart.remove(key);
	}

	/**
	 * Função que remove todos os objetos gráficos que estavam pintados na tela
	 */
	public void clear() {
		this.chart.clear();
	}

	/**
	 * Função que retorna um determinado objeto gráfico desenhado na tela a partir
	 * de sua designação
	 * 
	 * @param s sequência de caracteres de designa o objeto gráfico
	 * @return objeto {@link Plotable}
	 */
	public Plotable get(Object key) {
		return this.chart.get(key);
	}

	/**
	 * Função que retorna a sequência de caracteres que identifica uma dada
	 * {@link Plotable curva}
	 * 
	 * @param p curva
	 * @return sequência de caracteres que a identifica
	 */
	public String getKey(Plotable p) {
		return this.chart.getKey(p);
	}

	public Collection<Plotable> getList() {
		return this.chart.getList();
	}

	/**
	 * Função que retorna o número de curvas representadas no gráfico
	 * 
	 * @return número de curvas plotadas
	 */
	public int getCurvesCount() {
		return this.chart.getCurvesCount();
	}

	/**
	 * Função que indica se um há um objeto gráfico designado por uma dada chave
	 * 
	 * @param key sequência de caracteres que designa o objeto gráfico
	 * @return <code>true</code> se há um objeto gráfico associado a essa chave,
	 *         <code>false</code> se não há
	 */
	public boolean containsKey(String key) {
		return this.chart.containsKey(key);
	}

	public void setHorizontalCursor(float value) {
		this.chart.setHorizontalCursor(value);
	}

	public void setVerticalCursor(float value) {
		this.chart.setVerticalCursor(value);
	}

	// --------------- LISTENER ---------------

	@Override
	public void actionPerformed(ActionEvent event) {
		String command = event.getActionCommand();
		switch (command) {
		case "EXPORT": // exportar para: excel, tikz, matlab (.m) e .png
			GraphicsExporter.exportChart(this, chart);
			break;
		case "ZOOM": // zoom
			JPanel p = new JPanel();
			p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

			double d = chart.getX0();
			IntervalInput ix = new IntervalInput(new RealInterval(d, d + chart.getDx()));
			p.add(ix);

			d = chart.getY0();
			IntervalInput iy = new IntervalInput(new RealInterval(d - chart.getDy(), d));
			p.add(iy);

			JOptionPane.showMessageDialog(this, p, "Intervalo em x e y", JOptionPane.QUESTION_MESSAGE);

			RealInterval i = ix.get();
			chart.setXdX(i.getLower().floatValue(), (float) (i.getUpper() - i.getLower()));
			i = iy.get();
			chart.setYdY(i.getUpper().floatValue(), (float) (i.getUpper() - i.getLower()));
			chart.repaint();
			break;
		}
	}
}