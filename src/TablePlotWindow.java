/*
*  TablePlotWindow -- Window that plots selected n-dimensional tables.
*
*  Copyright (C) 2000-2009, Joseph A. Huwaldt
*
*  This program is free software; you can redistribute it and/or
*  modify it under the terms of the GNU General Public License
*  as published by the Free Software Foundation; either version 2
*  of the License, or (at your option) any later version.
*  
*  This program is distributed in the hope that it will be useful,
*  but WITHOUT ANY WARRANTY; without even the implied warranty of
*  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
*  GNU General Public License for more details.
*
*  You should have received a copy of the GNU General Public License
*  along with this program; if not, write to the Free Software
*  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
*  Or visit:  http://www.gnu.org/licenses/gpl.html
*/
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.GridLayout;
import java.awt.BorderLayout;
import java.awt.SystemColor;
import java.awt.print.PrinterJob;
import java.awt.print.PageFormat;
import java.awt.print.PrinterException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.border.Border;
import java.text.NumberFormat;
import java.text.DecimalFormat;
import java.util.List;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.io.OutputStreamWriter;
import java.io.FileOutputStream;

import net.roydesign.app.QuitJMenuItem;
import net.roydesign.app.AboutJMenuItem;

import org.jfree.chart.JFreeChart;
import org.jfree.chart.ChartUtilities;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.title.LegendTitle;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.chart.plot.PlotOrientation;

import org.w3c.dom.DOMImplementation;
import org.apache.batik.dom.svg.SVGDOMImplementation;
import org.apache.batik.dom.GenericDOMImplementation;
import org.apache.batik.svggen.SVGGraphics2D;

import javolution.util.FastTable;
import org.jscience.mathematics.number.Integer64;
import org.jscience.mathematics.vector.Float64Vector;

import jahuwaldt.swing.AppUtilities;
import jahuwaldt.io.ExtFilenameFilter;
import jahuwaldt.js.tables.*;


/**
*  An application window for the application TableReader
*  that displays a plot of a selected n-dimensional table.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author    Joseph A. Huwaldt    Date:  December 21, 2000
*  @version   March 24, 2009
**/
public class TablePlotWindow extends JFrame {

	// Definition of this window's menus.
	private static final 
		String[][] fileMStrings ={  { "New", null, "handleNew" },
									{ "Open...", null, null },
									{ null, null, null },
									{ "Close", "W", "handleClose" },
									{ "Save", null, null },
									{ "Save As PNG...", null, "handleSaveAsPNG" },
									{ "Save As SVG...", null, "handleSaveAsSVG" },
									{ null, null, null },
									{ "Page Setup...", null, "handlePageSetup" },
									{ "Print...", "P", "handlePrint" } };
	private static final 
		String[][] editMStrings = { { "Undo", "Z", null },
									{ null, null, null },
									{ "Cut", "X", null },
									{ "Copy", "C", null },
									{ "Paste", "V", null } };

	//	The content pane for our window.
	JPanel cp = new JPanel(new BorderLayout());
	
	//	References to the left/right buttons.
	private JButton leftButton = new JButton("<");
	private JButton rightButton = new JButton(">");

	// A copy of the table we are doing the plot of.
	private Float64Table table;

	// A reference to the panel containing the plot.
	private ChartPanel plotPanel;
	
	// A reference to the panel containing the current high dimension breakpoints.
	private JPanel bpPanel;
	
	// The number format used to format numbers.
	private DecimalFormat nf = (DecimalFormat)NumberFormat.getInstance();
	
	//  Reference to the main application class.
	private TableReader app;
	
	//	The page format used for printing.
	private PageFormat pf = null;

	//	Storage for indexes into multi-dimensioned tables.
	private List<Integer64> _index;
	
	//	Indicies that give the order of the plotting of dimensions in the table.
	private int[] dimOrder;


	/**
	*  Creates a new instance of a table plot window using the
	*  specified table.
	*
	*  @param  application Reference to the main application class.
	*  @param  theTable    The table we want to do a plot of.
	**/
	public TablePlotWindow( TableReader application, Float64Table theTable ) throws NoSuchMethodException {
		super( "Plot of " + theTable.getName() );

		app = application;
		
		setResizable( true );
		setSize(600, 450);
		
		//  Position the window so that each new window can be seen.
		AppUtilities.positionWindow( this, 600, 450 );

		//  Have the window dispose of itself when it closes.
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		// Set up some class variables.
		this.table = theTable;
		nf.setMinimumFractionDigits(3);
		
		int numDim = theTable.getDimensions();
		_index = FastTable.newInstance();
		for (int i=0; i < numDim; ++i)
			_index.add(Integer64.ZERO);
		
		dimOrder = new int[numDim];
		for (int i=0; i < numDim; ++i)
			dimOrder[i] = i;

		// Set up this window's user interface.
		getContentPane().add(cp);
		
		//	Create navigation buttons.
		JButton fullLeftBtn = new JButton("<<");
		fullLeftBtn.setHorizontalAlignment(SwingConstants.CENTER);
		fullLeftBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				doFullLeftButton();
			}
		} );
		
		leftButton.setEnabled(false);
		leftButton.setHorizontalAlignment(SwingConstants.CENTER);
		leftButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				doLeftButton();
			}
		} );
		
		rightButton.setEnabled(table.getDimensions() > 2);
		rightButton.setHorizontalAlignment(SwingConstants.CENTER);
		rightButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				doRightButton();
			}
		} );
			
		JButton fullRightBtn = new JButton(">>");
		fullRightBtn.setHorizontalAlignment(SwingConstants.CENTER);
		fullRightBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				doFullRightButton();
			}
		} );
		
		JButton xPlotBtn = new JButton("X-Plot");
		xPlotBtn.setHorizontalAlignment(SwingConstants.CENTER);
		xPlotBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				doXPlotButton();
			}
		} );
		
		JButton closeButton = new JButton("Close");
		this.getRootPane().setDefaultButton(closeButton);
		closeButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				handleClose(null);
			}
		} );
		
		//	Create a button panel and add all the buttons to it.
		Box box = new Box(BoxLayout.X_AXIS);
		box.setBackground( SystemColor.window );
		box.add(Box.createGlue());
		box.add(fullLeftBtn);
		box.add(leftButton);
		box.add(rightButton);
		box.add(fullRightBtn);
		box.add(Box.createHorizontalStrut(20));
		box.add(xPlotBtn);
		box.add(Box.createGlue());
		box.add(Box.createHorizontalStrut(20));
		box.add(closeButton);
		if (table.getDimensions() < 3) {
            fullLeftBtn.setEnabled(false);
            leftButton.setEnabled(false);
            rightButton.setEnabled(false);
            fullRightBtn.setEnabled(false);
		}
		if (table.getDimensions() < 2) {
            xPlotBtn.setEnabled(false);
		}
		
		JPanel buttonPanel = new JPanel();
		buttonPanel.add(box);
		buttonPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
		cp.add("South", buttonPanel);
		
		//	Create the plot panel containing the plot itself.
		plotPanel = createPlotPanel(theTable, nf, _index);
		cp.add("Center", plotPanel);
		
		//	Create a higher order breakpoint panel if necessary.
		bpPanel = createBPPanel(table, nf, _index, dimOrder);
		if (bpPanel != null)
			cp.add("North", bpPanel);
		
		//  Create a menu bar for this window.
		JMenuBar menuBar = createMenuBar();
		this.setJMenuBar(menuBar);
	}


	/**
	*  Initializes the menus associated with this window.
	**/
	private JMenuBar createMenuBar() throws NoSuchMethodException {

		JMenuBar menuBar = new JMenuBar();
		
		// Set up the file menu.
		JMenu menu = AppUtilities.buildMenu( this, "File", fileMStrings );

		//  Add a Quit menu item.
		QuitJMenuItem quit = app.getQuitJMenuItem();
		quit.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				app.handleQuit(e);
			}
		});
		if (!quit.isAutomaticallyPresent()) {
			menu.addSeparator();
			menu.add(quit);
		}
		menuBar.add( menu );

		// Set up the edit menu.
		menu = AppUtilities.buildMenu( this, "Edit", editMStrings );
		menuBar.add( menu );
		
		//  Create a Window's menu.
		menu = app.newWindowsMenu("Windows");
		menuBar.add(menu);
		
		//	Create an about menu item.
		AboutJMenuItem about = app.createAboutMenuItem();
		
		//	Create a "Help" menu for non-MacOS platforms.
		if (!about.isAutomaticallyPresent()) {
			//	Create Help menu.
			menu = new JMenu("Help");
			menuBar.add(menu);
			
			//	Add the "About" item to the Help menu.
			menu.add(about);
		}
		
		return menuBar;
	}


	/**
	*  Handles the user choosing "New..." from the File menu.
	*  Creates a new application window instance.
	**/
	public void handleNew( ActionEvent event) {
		app.handleNew(event);
	}

	/**
	*  Handle the user choosing "Close" from the File menu.  This implementation
	*  dispatches a "Window Closing" event to this window.
	**/
	public void handleClose( ActionEvent event ) {
		this.dispatchEvent( new WindowEvent( this, WindowEvent.WINDOW_CLOSING ) );
	}
	
	/**
	*  Handle the user choosing "Save As PNG..." from the File menu.  Saves the currently displayed
	*  plot as a PNG format image file.
	**/
	public void handleSaveAsPNG( ActionEvent event ) {
		try {
			//	Go off and actually do the Save As PNG....  Catch exceptions here.
			doSaveAsPNG();
			
		} catch( IOException e ) {
			String msg = e.getMessage();
			if (msg == null) {
				Throwable cause = e.getCause();
				if (cause != null)
					msg = cause.getMessage();
			}
			JOptionPane.showMessageDialog( this, msg, "I/O Error", JOptionPane.ERROR_MESSAGE );
		
		} catch (Exception e) {
			AppUtilities.showException(this, "Unexpected Error", "Copy the following message and e-mail it to the author:", e);
			e.printStackTrace();
		}
		
	}
	
	/**
	*  Handle the user choosing "Save As SVG..." from the File menu.  Saves the currently displayed
	*  plot as an SVG format file.
	**/
	public void handleSaveAsSVG( ActionEvent event ) {
		try {
			//	Go off and actually do the Save As SVG....  Catch exceptions here.
			doSaveAsSVG();
			
		} catch( IOException e ) {
			String msg = e.getMessage();
			if (msg == null) {
				Throwable cause = e.getCause();
				if (cause != null)
					msg = cause.getMessage();
			}
			JOptionPane.showMessageDialog( this, msg, "I/O Error", JOptionPane.ERROR_MESSAGE );
		
		} catch (Exception e) {
			AppUtilities.showException(this, "Unexpected Error", "Copy the following message and e-mail it to the author:", e);
			e.printStackTrace();
		}
		
	}
	
	/**
	*  Handle the user choosing "Page Setup..." from the File menu.  Displays a
	*  Page Setup dialog allowing the user to change the page settings.
	**/
	public void handlePageSetup( ActionEvent event ) {
		PrinterJob job = PrinterJob.getPrinterJob();
		if (pf == null)	pf = job.defaultPage();
		pf = job.pageDialog(pf);
	}

	/**
	*  Handle the user choosing "Print" from the File menu.
	*  Prints the currently displayed plot.
	**/
	public void handlePrint( ActionEvent event ) {
		PrinterJob job = PrinterJob.getPrinterJob();

		if (pf == null)	pf = job.defaultPage();
		job.setPrintable(plotPanel, pf);

		if (job.printDialog()) {
			try {

				job.print();

			} catch (PrinterException e) {
				JOptionPane.showMessageDialog(this, e);
			}
		}

	}

	
	/**
	*  Method that regenerates and redraws the plot in the window.
	**/
	private void redrawPlot() {
		
		try {
			//	Remove the old plot.
			if (plotPanel != null)
				cp.remove(plotPanel);
			
			//	Create the new plot and add it to the window.
			plotPanel = createPlotPanel(table, nf, _index);
			cp.add("Center", plotPanel);
			
			//	Remove the high dimension breakpoint panel.
			if (bpPanel != null)
				cp.remove(bpPanel);

			//	Create a new breakpoint label at the top (if necissary).
			bpPanel = createBPPanel(table, nf, _index, dimOrder);
			if (bpPanel != null)
				cp.add("North", bpPanel);
			
			validate();
		
		} catch( NoSuchMethodException e ) {
			System.err.println( "Menu action listener method not found!" );
			e.printStackTrace();
		}

	}
	
	/**
	*  Creates a panel that contains the plot of the data.
	*
	*  @param  theTable  The table being plotted.
	*  @param  nf        Number format used to format plot labels.
	*  @param  index     Pre-allocated storage space for indicies into the plot table.
	**/
	private ChartPanel createPlotPanel(Float64Table theTable, NumberFormat nf, List<Integer64> index) throws NoSuchMethodException {
	
        JFreeChart chart = createChart(theTable, nf, index, dimOrder);

		ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setMouseZoomable(true);
        chartPanel.setHorizontalAxisTrace(false);
        chartPanel.setVerticalAxisTrace(false);
        chartPanel.setPreferredSize(new java.awt.Dimension(550, 400));
		
		
		//	Modify the chart panel's pop-up menu.
		JPopupMenu chartMenu = chartPanel.getPopupMenu();
		
		//	Replace the default Print... menu item with our own.
		chartMenu.remove(4);
		
		//	Add our own Print... item to chart menu.
		JMenuItem item = new JMenuItem("Print...");
		ActionListener listener = AppUtilities.getActionListenerForMethod(this, "handlePrint");
		item.addActionListener( listener );
		item.setActionCommand( "Print..." );
		item.setEnabled( true );
		chartMenu.add(item, 4);

		//	Add Page Setup to the chart menu.
		item = new JMenuItem("Page Setup...");
		listener = AppUtilities.getActionListenerForMethod(this, "handlePageSetup");
		item.addActionListener( listener );
		item.setActionCommand( "Page Setup..." );
		item.setEnabled( true );
		chartMenu.add(item, 4);
		
		
		//	Replace the default Save As... item with our own implementation.
		chartMenu.remove(2);
		
		//	Add our own Save As PNG... item to chart menu.
		item = new JMenuItem("Save As PNG...");
		listener = AppUtilities.getActionListenerForMethod(this, "handleSaveAsPNG");
		item.addActionListener( listener );
		item.setActionCommand( "Save As PNG..." );
		item.setEnabled( true );
		chartMenu.add(item, 2);
		
		//	Add our own Save As SVG... item to chart menu.
		item = new JMenuItem("Save As SVG...");
		listener = AppUtilities.getActionListenerForMethod(this, "handleSaveAsSVG");
		item.addActionListener( listener );
		item.setActionCommand( "Save As SVG..." );
		item.setEnabled( true );
		chartMenu.add(item, 3);
		
		return chartPanel;
	}
	
	/**
	*  Creates the plot of the table showing the 1st & 2nd independents at
	*  the current breakpoint for higher independents.
	*
	*  @param table  The table being plotted.
	*  @param  nf        Number format used to format plot labels.
	*  @param  index     Pre-allocated storage space for indicies into the plot table.
	**/
	private static JFreeChart createChart(Float64Table table, NumberFormat nf, List<Integer64> index, int[] dimOrder) {
	
		// List of indexes into the n-dimensional table.
		int dim = table.getDimensions();

		String indepName = table.getIndepName(dimOrder[dim - 1]).toString();

		//	Build up a run list.
		Float64Vector xArr = table.getBreakpoints(dimOrder[dim - 1]);
		XYSeriesCollection runList = new XYSeriesCollection();

		if (dim < 2) {
			//	Just a single run for 1D plots.
			runList.addSeries(createRun(table, indepName, xArr, index, dimOrder));

		} else {
			//	All higher dimension plots are represented by a plot with multiple runs and panes.
			String indepName2 = table.getIndepName(dimOrder[dim - 2]).toString();
			Float64Vector d2BrkPoints = table.getBreakpoints(dimOrder[dim - 2]);
			int length = d2BrkPoints.getDimension();
			for (int i=0; i < length; ++i) {
				index.set(dimOrder[dim - 2], Integer64.valueOf(i));			//	index[dimOrder[dim - 2]] = i;
				String runName = indepName2 + " = " + nf.format(d2BrkPoints.getValue(i));
				runList.addSeries(createRun(table, runName, xArr, index, dimOrder));
			}
		}

		//	Create the chart.
        JFreeChart chart = ChartFactory.createXYLineChart(
												null,						//	No Title
												indepName,					//	Domain axis label
												table.getName().toString(),	//	Range axis label
												runList,					//	Data to be plotted
												PlotOrientation.VERTICAL,	//	Horizontal orientation
												true,						//	Include legend
												true,						//	Include tooltips
												false);						//	Do not include URLs

		//	Move legend to the right hand side of the plot.
        LegendTitle legend = chart.getLegend();
		legend.setPosition(org.jfree.ui.RectangleEdge.RIGHT);

		//	If there are more than 100 data points, don't use plot symbols.
		if (xArr.getDimension() < 100) {
			XYPlot plot = (XYPlot)chart.getPlot();
			plot.setRenderer(new StandardXYItemRenderer(StandardXYItemRenderer.SHAPES_AND_LINES));
		}

		return chart;
	}


	/**
	*  Creates a single run from a table at the specified dimension.
	**/
	private static XYSeries createRun(Float64Table table, String runName, Float64Vector xArr, List<Integer64> index, int[] dimOrder) {
	
		XYSeries run = new XYSeries(runName);
		int dim = table.getDimensions();
		int length = xArr.getDimension();
		for (int i=0; i < length; ++i) {
			index.set(dimOrder[dim - 1], Integer64.valueOf(i));			//	index[dimOrder[dim - 1]] = i;
			double depValue = table.getValue(index);
			run.add(xArr.getValue(i), depValue);
		}
		
		return run;
	}
	
	/**
	*  Create a high dimension breakpoint panel.  These are for breakpoints shown as different plot panes.
	**/
	private static JPanel createBPPanel(Float64Table table, NumberFormat nf, List<Integer64> index, int[] dimOrder) {
		JPanel thePanel = null;
		
		int dim = table.getDimensions();
		if (dim > 2) {
			int numElements = dim - 2;
			thePanel = new JPanel(new GridLayout(numElements, 1));
			
			for (int i=0; i < numElements; ++i) {
				Float64Vector breakpoints = table.getBreakpoints(dimOrder[i]);
				String indepName = table.getIndepName(dimOrder[i]).toString();
				double bpValue = breakpoints.getValue(index.get(dimOrder[i]).intValue());
				String message = indepName + " = " + nf.format(bpValue);
				JLabel label = new JLabel(message, SwingConstants.CENTER);
				thePanel.add(label);
			}
		}
		
		return thePanel;
	}
	
	/**
	*  Handles the user clicking on the full-left button.
	**/
	private void doFullLeftButton() {
		leftButton.setEnabled(false);
		rightButton.setEnabled(true);
		
		int dim = table.getDimensions() - 3;
		for (int i=0; i <= dim; ++i) {
			_index.set(dimOrder[i], Integer64.ZERO);			//	_index[dimOrder[i]] = 0;
		}

		redrawPlot();
	}

	/**
	*  Handles the user clicking on the left button.
	**/
	private void doLeftButton() {
		rightButton.setEnabled(true);
		int dim = table.getDimensions() - 3;
		int old_dim = dim;
		
		_index.set(dimOrder[dim], _index.get(dimOrder[dim]).minus(Integer64.ONE));		//	--_index[dimOrder[dim]];
		while (dim != 0 && _index.get(dimOrder[dim]).intValue() < 0) {
			int bpIdx = table.getNumBreakpoints(dimOrder[dim]) - 1;
			_index.set(dimOrder[dim], Integer64.valueOf(bpIdx));						//	_index[dimOrder[dim]] = bpIdx;
			--dim;
			_index.set(dimOrder[dim], _index.get(dimOrder[dim]).minus(Integer64.ONE));	//	--_index[dimOrder[dim]];
		}
		
		//	Have we reached the end of all the breakpoints of
		//	all the dimensions of the table?
		dim = old_dim;
		while (dim != 0 && _index.get(dimOrder[dim]).intValue() == 0) {
			--dim;
		}
		if (dim == 0 && _index.get(dimOrder[dim]).intValue() == 0)
			leftButton.setEnabled(false);
		
		redrawPlot();
	}
	
	/**
	*  Handles the user clicking on the right button.
	**/
	private void doRightButton() {
		leftButton.setEnabled(true);
		int dim = table.getDimensions() - 3;
		int old_dim = dim;
		
		_index.set(dimOrder[dim], _index.get(dimOrder[dim]).plus(Integer64.ONE));		//	++_index[dimOrder[dim]];
		while ( dim != 0 && _index.get(dimOrder[dim]).intValue() == table.getNumBreakpoints(dimOrder[dim]) ) {
			_index.set(dimOrder[dim], Integer64.ZERO);			//	_index[dimOrder[dim]] = 0;
			--dim;
			_index.set(dimOrder[dim], _index.get(dimOrder[dim]).plus(Integer64.ONE));	//	++_index[dimOrder[dim]];
		}
		
		//	Have we reached the end of all the breakpoints of
		//	all the dimensions of the table?
		dim = old_dim;
		while (dim != 0 && _index.get(dimOrder[dim]).intValue() == table.getNumBreakpoints(dimOrder[dim]) - 1) {
			--dim;
		}
		if (dim == 0 && _index.get(dimOrder[dim]).intValue() == table.getNumBreakpoints(dimOrder[dim]) - 1)
			rightButton.setEnabled(false);
		
		redrawPlot();
	}
	
	/**
	*  Handles the user clicking on the full-right button.
	**/
	private void doFullRightButton() {
		leftButton.setEnabled(true);
		rightButton.setEnabled(false);
		
		int dim = table.getDimensions() - 3;
		for (int i=0; i <= dim; ++i) {
			int bpIdx = table.getNumBreakpoints(dimOrder[i]) - 1;
			_index.set(dimOrder[i], Integer64.valueOf(bpIdx));			//	_index[dimOrder[i]] = bpIdx;
		}

		redrawPlot();
	}

	/**
	*  Handles the user clicking on the X-Plot button.
	**/
	private void doXPlotButton() {
		
		if (table.getDimensions() == 2) {
			int tmp = dimOrder[0];
			dimOrder[0] = dimOrder[1];
			dimOrder[1] = tmp;
			
		} else {
		
			//  If there is more than two dimensions, 
			//	ask the user to select the order of the dimensions to plot.
			SelectPlotDimsDialog dimDialog = new SelectPlotDimsDialog(this, "Select Dimension Plot Order",
													"Select order of the dimensions to plot:", table, dimOrder);
			dimDialog.setLocation(AppUtilities.dialogPosition(dimDialog));
			dimDialog.setVisible(true);

			//	Retrieve the selected cases.
			List dimensions = dimDialog.getSelected();
			dimDialog.dispose();
			if (dimensions == null)	return;		//	User canceled.
			
			//	Copy the output from the dialog to the dimensions order array.
			int dims = dimOrder.length;
			for (int i=0; i < dims; ++i) {
				Integer element = (Integer)dimensions.get(i);
				dimOrder[i] = element.intValue();
			}
			
			//	Reset the plot to the left end of the 3rd independent variable.
			doFullLeftButton();
			
		}

		//	Draw the plot with the new order of dimensions.
		redrawPlot();
	}

	/**
	*  Handle the user choosing "Save As PNG..." from the File menu.  This asks
	*  the user for input and then saves the file.  This
	*  method throws all exceptions.
	*
	*  @return true if the user cancels, false if the file was saved.
	**/
	private boolean doSaveAsPNG() throws IOException {
		
		//	Build the filename to prompt the user with.
		String extension = "png";
		String fileName = this.table.getName() + "." + extension;
		
		ExtFilenameFilter fnFilter = new ExtFilenameFilter();
		fnFilter.addExtension( extension );
		
		//	Ask the user to select a file for saving.
		File theFile = AppUtilities.selectFile4Save(this,
						"Choose a name for this " + extension.toUpperCase() + " file:",
						null, fileName, fnFilter, extension,
						"<html>A file with the name \"", "\" already exists.<br>Do you want to replace it?</html>" );
		
		if (theFile != null) {
			if (theFile.exists() && !theFile.canWrite())
				throw new IOException("<html>Can not write to the selected file.<br>" + 
								"Make sure it is not locked or in use by another program.</html>");
			
			//	Write out the PNG file.
			ChartUtilities.saveChartAsPNG(theFile, plotPanel.getChart(),
                    plotPanel.getWidth(), plotPanel.getHeight());
						
			return false;
		}
		
		return true;
	}

	/**
	*  Handle the user choosing "Save As SVG..." from the File menu.  This asks
	*  the user for input and then saves the file.  This
	*  method throws all exceptions.
	*
	*  @return true if the user cancels, false if the file was saved.
	**/
	private boolean doSaveAsSVG() throws IOException {
	
		//	Build the filename to prompt the user with.
		String extension = "svg";
		String fileName = this.table.getName() + "." + extension;
		
		ExtFilenameFilter fnFilter = new ExtFilenameFilter();
		fnFilter.addExtension( extension );
		
		//	Ask the user to select a file for saving.
		File theFile = AppUtilities.selectFile4Save(this,
						"Choose a name for this " + extension.toUpperCase() + " file:",
						null, fileName, fnFilter, extension,
						"<html>A file with the name \"", "\" already exists.<br>Do you want to replace it?</html>" );
		
		if (theFile != null) {
			if (theFile.exists() && !theFile.canWrite())
				throw new IOException("<html>Can not write to the selected file.<br>" + 
								"Make sure it is not locked or in use by another program.</html>");
			
			//	Write out the PNG file.
			FileOutputStream outputStream = null;
			try {
			
				outputStream = new FileOutputStream(theFile);
				saveChartAsSVG(plotPanel.getChart(), outputStream, plotPanel.getWidth(), plotPanel.getHeight());
				
			} finally {
				if (outputStream != null)
					outputStream.close();
			}
									
			return false;
		}
	
		return true;
	}

	/**
	* Write .svg file based on provided JFreeChart.
	*
	* @param aChart Chart to be written out as SVG.
	* @param an OutputStream to a file that will hold SVG XML.
	* @param aWidth Width of image.
	* @param aHeight Height of image.
	**/
	public void saveChartAsSVG( JFreeChart aChart, OutputStream outputStream, int aWidth, int aHeight ) throws IOException {
		
		//	Get an SVG XML document object model.
		final String svgNS = SVGDOMImplementation.SVG_NAMESPACE_URI;
		final DOMImplementation dom = GenericDOMImplementation.getDOMImplementation();
		org.w3c.dom.Document document = dom.createDocument(svgNS, "svg", null);
		
		//	Render the chart into an SVG graphics context.
		SVGGraphics2D svgGraphic = new SVGGraphics2D(document);
		aChart.draw( svgGraphic, new java.awt.Rectangle(aWidth, aHeight) );
		
		boolean useCSS = true; // we want to use CSS style attributes
		Writer output = new OutputStreamWriter(outputStream, "UTF-8");
		svgGraphic.stream(output, useCSS);
		outputStream.flush();
		outputStream.close();
		
	}
}

