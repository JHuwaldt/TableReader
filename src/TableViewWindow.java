/*
*  TableViewWindow -- Window that displays an n-dimensional table in tabular form.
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
import java.text.NumberFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.awt.Dimension;
import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableModel;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

import net.roydesign.app.QuitJMenuItem;
import net.roydesign.app.AboutJMenuItem;

import javolution.util.FastTable;
import org.jscience.mathematics.number.Integer64;

import jahuwaldt.swing.AppUtilities;
import jahuwaldt.swing.TableClipboardAdapter;
import jahuwaldt.swing.DecimalField;
import jahuwaldt.js.tables.*;


/**
*  A window for displaying the contents of an n-dimensional functional
*  table in tabular (spreadsheet) form.
*
*  <p>  Modified by:  Joseph A. Huwaldt  </p>
*
*  @author  Joseph A. Huwaldt   Date:  June 27, 2002
*  @version March 24, 2009
**/
public class TableViewWindow extends JFrame {

	/**
	*  Definitions for our map window's menus.
	**/
	private static final 
		String[][] fileMStrings ={  { "New", null, "handleNew" },
									{ "Open...", "O", null },
									{ null, null, null },
									{ "Close", "W", "handleClose" },
									{ "Save", "S", null },
									{ "Save as...", null, null } };

	private static final 
			String[][] editMStrings = { { "Undo", "Z", null },
										{ null, null, null },
										{ "Cut", "X", null },
										{ "Copy", "C", "handleCopy" },
										{ "Paste", "V", "handlePaste" } };

	//  An adapter that will place our table data on the clipboard in an
	//  Excel compatible format.
	private TableClipboardAdapter clipboard;
	
	//	Number formats used to parse/format text strings.
	private NumberFormat nfd = (DecimalFormat)NumberFormat.getInstance();
	private NumberFormat nfi = (DecimalFormat)NumberFormat.getInstance();

	//	The table to be displayed in this window.
	private Float64Table table;
	
	//	Names of the independent and dependent variables in the table.
	private String[] names;
	
	//	Array used to set position in a multi-dimensional table.
	private List<Integer64> _pos;

	//  Reference to the main application class.
	private TableReader app;
		

	/**
	*  Constructs a new table view window that displays the specified
	*  table in tabular form.
	*
	*  @param  application Reference to the main application class.
	*  @param  theTable    The table we want to do a table lookup on.
	**/
	public TableViewWindow( TableReader application, Float64Table tbl) throws NoSuchMethodException {
		super( tbl.toString() );
		
		app = application;
		
		//  Have the window dispose of itself when it closes.
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		this.setResizable( true );

        nfi.setMinimumFractionDigits(2);
		nfd.setMinimumFractionDigits(4);
        
		//	Save off the table.
		this.table = tbl;

		//  Allocate memory for some arrays.
		int numDims = tbl.getDimensions();
		names = new String[numDims+1];
		
		_pos = FastTable.newInstance();
		for (int i=0; i < numDims; ++i)
			_pos.add(Integer64.ZERO);
		
		//	Create a column for each independent variable followed by the dependent.
		for (int i=0; i < numDims; ++i)
		    names[i] = tbl.getIndepName(i).toString();
		names[numDims] = tbl.getName().toString();
		
        // Create a table to show the data.
        final DecimalField decField = new DecimalField(8, nfd);
        DefaultCellEditor decEditor = new DefaultCellEditor(decField) {
            //Override DefaultCellEditor's getCellEditorValue method
            //to return an Float, not a String:
            public Object getCellEditorValue() {
                return nfd.format(decField.getValue());
            }
        };
        TableModel dataModel = new ViewTableModel();
        JTable tableView = new JTable(dataModel);
        tableView.setDefaultEditor(String.class, decEditor);
        tableView.setCellSelectionEnabled(true);
        clipboard = new TableClipboardAdapter(tableView);
        JScrollPane scrollpane = new JScrollPane(tableView);
        scrollpane.setPreferredSize(new Dimension(250, 300));
        scrollpane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

		//	Create a border for the scroll pane.
		Border border = scrollpane.getBorder();
		border = BorderFactory.createCompoundBorder(new EmptyBorder(0,0,12,0), border);
		scrollpane.setBorder(border);

		//	Layout the main window.
		Container cp = getContentPane();
		cp.add("Center", scrollpane);
		
		
		//  Create a menu bar for this window.
		JMenuBar menuBar = createMenuBar();
		this.setJMenuBar(menuBar);
		
		//  Size the window.
		this.pack();
		
		//  Position the window so that each new window can be seen.
		AppUtilities.positionWindow( this, getWidth(), getHeight() );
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
	*  Handles the user choosing "Copy" from the Edit menu.
	**/
	public void handleCopy( ActionEvent event ) {
	    clipboard.copy();
	}
	
	/**
	*  Handles the user choosing "Paste" from the Edit menu.
	**/
	public void handlePaste( ActionEvent event ) {
	    try {
	        clipboard.paste();
	    } catch (Exception e) {
	        //  Simply ignore any attempt to paste bad data.
	    }
	}
	
    /**
    *  A model for our table that figures out what value to put
    *  in what cell.
    **/
	private class ViewTableModel extends AbstractTableModel {
	    
        // These methods always need to be implemented.
        public int getColumnCount() { return names.length; }
        public int getRowCount() { return table.size(); }
        
        public Object getValueAt(int row, int col) {
        	String value = null;

        	int numDims = table.getDimensions();
        	if (col == numDims) {
                //  We are dealing with the dependent value.
        	    
        	    //  Determine position in the table.
        	    _pos = tablePosition(row, numDims, _pos);

        	    //  Get the value from the table.
        		value = nfd.format(table.getValue(_pos));
        		
        	} else {
        	    //  We are dealing with one of the independents.

                //  Determine position in the table.
        	    int idx = indepPosition(row, col);

        	    //  Get the value from the table.
        		value = nfi.format(table.getBreakpoint(col, idx));
        	}

        	return value;
        }

        // The default implementations of these methods in
        // AbstractTableModel would work, but we can refine them.
        public String getColumnName(int column) {return names[column];}
        public Class getColumnClass(int col) {return getValueAt(0,col).getClass();}
        public boolean isCellEditable(int row, int col) {
            boolean value = true;
            if (col < table.getDimensions())
                value = false;
            return value;
        }
        public void setValueAt(Object aValue, int row, int col) {
        	try {
        		
            	int numDims = table.getDimensions();
            	if (col == numDims) {
                    //  We are dealing with the dependent value.
        	    
        		    double value = nfd.parse((String)aValue).doubleValue();
        		    
            	    //  Determine position in the table.
            	    _pos = tablePosition(row, numDims, _pos);

                    //  Set the dependent value.
                    table.set(_pos, value);

            	} else {
            	    //  We are dealing with one of the independents.

        		    double value = nfi.parse((String)aValue).doubleValue();
        		    
                    //  Determine position in the table.
            	    int idx = indepPosition(row, col);

                    //  Set the independent value.
        			table.setBreakpoint(col, idx, value);
        		}
        		
        	} catch (ParseException e) {
        		JOptionPane.showMessageDialog( TableViewWindow.this, "Illegal input, please try again.",
							"Parsing Error", JOptionPane.ERROR_MESSAGE );
				TableViewWindow.this.repaint();
        	}
        	
        }


        private List<Integer64> tablePosition(int row, int numDims, List<Integer64> pos) {
            
            int numElements = table.size();
    	    for (int i=0; i < numDims; ++i) {
    		    numElements /= table.getNumBreakpoints(i);

    		    int idx = 0;
    		    if (numElements > 1) {
    	            int diff = row - numElements;
    	            while (diff >= 0) {
    	                diff -= numElements;
    	                ++idx;
    	            }

    	        } else
    	            idx = row;
				_pos.set(i, Integer64.valueOf(idx));			//	_pos[i] = idx;
    		    row -= idx*numElements;
    	    }

    	    return pos;
        }

		/**
		*  Determine the index into the specified independent variable dimmension
		*  that corresponds to the specified row in the table.
		**/
        private int indepPosition(int row, int dimension) {
            int numDim = table.getDimensions();
			
			int pos = recursivepos(row, dimension, numDim, 0, 0);
            
            return pos;
        }
		
		private int recursivepos(int row, int tdim, int numDim, int dim, int pposf) {
		
			int denom = 1;
			for (int i=dim+1; i < numDim; ++i)
				denom *= table.getNumBreakpoints(i);
			
			int pos = (row - pposf)/denom;
			if (dim != tdim)
				pos = recursivepos(row, tdim, numDim, ++dim, pposf+pos*denom);
				
			return pos;
		}
		
        
     }
     
}
