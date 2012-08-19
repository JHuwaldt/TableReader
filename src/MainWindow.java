/*
*  MainWindow  -- The main application window for the TableReader program.
*
*  Copyright (C) 2000-2012, Joseph A. Huwaldt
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
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.FileDialog;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.border.*;
import java.io.*;
import java.util.*;

import net.roydesign.app.QuitJMenuItem;
import net.roydesign.app.AboutJMenuItem;

import jahuwaldt.swing.AppUtilities;
import jahuwaldt.js.tables.*;


/**
*  An application that can read, view, and write out a number
*  of different functional table formats.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author    Joseph A. Huwaldt    Date:  February 19, 2000
*  @version   July 23, 2012
**/
public class MainWindow extends JFrame {

	// Definition of this application's menus.
	private static final 
		String[][] fileMStrings ={  { "New", null, "handleNew" },
									{ "Open...", "O", "handleOpen" },
									{ null, null, null },
									{ "Close", "W", "handleClose" } };

	private static final 
		String[][] editMStrings = { { "Undo", "Z", null },
									{ null, null, null },
									{ "Cut", "X", null },
									{ "Copy", "C", null },
									{ "Paste", "V", null } };

	private static final int kSaveAsMItem = 4;
	
	// The buttons used by this application.
	private JButton addButton = new JButton( "Add" );
	private JButton removeButton = new JButton( "Remove" );
	private JButton plotButton = new JButton( "Plot" );
	private JButton lookupButton = new JButton( "Lookup" );
	private JButton viewButton = new JButton( "View" );

	// The list of tables shown in the GUI.
	private JList tableList = null;

	// The data model for the tableList.
	private DefaultListModel listModel;
	
	/**
	*  A reference to the file that this data is stored in.
	**/
	private File fileRef;

	/**
	*  Database of all the tables that have been read in.
	**/
	private FTableList allTables = null;
	
	/**
	*  Reference to the main application class for this program.
	**/
	private TableReader app;
	
	//  A count of the number of windows that have been created.
	private static int windowCount = 0;
	

	//-----------------------------------------------------------------------------------
    /**
    *  Constructs a new TableReader application window.
    **/
	public MainWindow(TableReader application) throws NoSuchMethodException {
		super( application.getName() + (windowCount>0?", " + String.valueOf(windowCount):"") );

		app = application;

		//  Have the window dispose of itself when it closes.
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		
		this.setResizable( true );

		// Layout the main application window's user interface.
		JLabel selectLabel = new JLabel();
		selectLabel.setText( "  Select table:" );
		selectLabel.setHorizontalTextPosition( JLabel.LEFT );

		// Set up buttons.
		ButtonL theBL = new ButtonL();
		removeButton.addActionListener( theBL );
		removeButton.setActionCommand( "Remove" );
		removeButton.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
		removeButton.setToolTipText( "Removes selected tables" );
		addButton.addActionListener( theBL );
		addButton.setActionCommand( "Add" );
		addButton.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
		addButton.setToolTipText( "Adds new tables from selected file" );
		plotButton.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
		plotButton.setEnabled( true );
		plotButton.setToolTipText( "Create a plot of the selected table" );
		plotButton.addActionListener( theBL );
		plotButton.setActionCommand( "Plot" );
		lookupButton.addActionListener( theBL );
		lookupButton.setActionCommand( "Lookup" );
		lookupButton.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
		lookupButton.setToolTipText( "Lookup values in selected table" );
		viewButton.addActionListener( theBL );
		viewButton.setActionCommand( "View" );
		viewButton.setCursor( Cursor.getPredefinedCursor( Cursor.HAND_CURSOR ) );
		viewButton.setToolTipText( "View data in a tabular format." );

		JPanel addRemoveBtnPanel = new JPanel( new GridLayout( 2, 1, 15, 15 ) );
		addRemoveBtnPanel.setBorder( new EmptyBorder( 20, 10, 20, 10 ) );
		addRemoveBtnPanel.add( addButton );
		addRemoveBtnPanel.add( removeButton );

		JPanel plotBtnPanel = new JPanel( new FlowLayout( FlowLayout.CENTER, 10, 5 ) );
		plotBtnPanel.add( plotButton );
		plotBtnPanel.add( lookupButton );
		plotBtnPanel.add( viewButton );

		// Set up the table list.
		Box listBox = Box.createVerticalBox();
		listBox.setBorder(BorderFactory.createEmptyBorder(5,20,0,0));
		listBox.add(selectLabel);
		listModel = new DefaultListModel();
		
		tableList = new JList( listModel );
		tableList.setPrototypeCellValue( "A Table Entry Size" );
		tableList.setSelectionMode( ListSelectionModel.MULTIPLE_INTERVAL_SELECTION );
		JScrollPane scrollPane = new JScrollPane( tableList );
		scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		listBox.add(scrollPane);
		
		// Set up application information.
		JPanel appInfoPanel = new JPanel( new GridLayout( 2, 2, 5, 5 ) );
		appInfoPanel.setBorder( new EmptyBorder( 5, 20, 0, 10 ) );
		Font aFont = new Font( "Serif", Font.PLAIN, 14 );
		JLabel appName = new JLabel( app.getName() );
		JLabel version = new JLabel( "Version " + app.getVersion() );
		JLabel authName = new JLabel( app.aAuthor );
		JLabel modDate = new JLabel( app.aModDate );
		appName.setFont( aFont );
		version.setFont( aFont );
		authName.setFont( aFont );
		modDate.setFont( aFont );
		appInfoPanel.add( appName );
		appInfoPanel.add( version );
		appInfoPanel.add( authName );
		appInfoPanel.add( modDate );

		// Layout main content pane.
		Container cp = getContentPane();
		cp.add( "North", appInfoPanel );
		cp.add( "East", addRemoveBtnPanel );
		cp.add( "South", plotBtnPanel );
		cp.add( "Center", listBox );

		//  Create a menu bar for this window.
		JMenuBar menuBar = createMenuBar();
		this.setJMenuBar(menuBar);
		
		//  Size the window.
		this.pack();
		
		//  Position the window so that each new window can be seen.
		AppUtilities.positionWindow( this, getWidth(), getHeight() );
		
		//  Increment the window count.
		++windowCount;
	}


	/**
	*  Method that reads in the specified file and creates a new window for displaying
	*  it's contents.
	*
	*  @param  app      A reference to the application that created this window.
	*  @param  theFiles  The list of files to be loaded and displayed.  If null is passed, this
	*                   method will simply create an empty window.
	*  @return A reference to the new window that is created and displayed.
	**/
	public static MainWindow newWindowFromDataFiles(TableReader app, List<File> theFiles)
										throws NoSuchMethodException {
		if (theFiles == null)	theFiles = new ArrayList();
		
		// Create an instance of this window.
		MainWindow window = new MainWindow(app);
		
		String windowName = "";
		
		//	Add the specified data files to the new window.
		for (File file : theFiles) {
			
			//	Read the file and add it to the current window.
			FTableList data = readData(window, file, false);
		
			if (data != null) {
				//	Add the new tables to the new window.
				window.addNewTables(data);
				
				//	Build up a window name from the files opened.
				if (!windowName.equals(""))
					windowName += ",";
				windowName += file.getName();
			}
		}
		
		if (!windowName.equals(""))
			window.setName(windowName);
		window.setVisible(true);
		app.addWindow(window);
		
		return window;
	}
	
	/**
	*  Initializes the menus associated with this window.
	**/
	private JMenuBar createMenuBar() throws NoSuchMethodException {

		JMenuBar menuBar = new JMenuBar();
		
		// Set up the file menu.
		JMenu menu = AppUtilities.buildMenu( this, "File", fileMStrings );

		//	Add the Save As sub-menu.
		JMenu saveMenu = buildSaveAsMenu("Save As");
		if (saveMenu != null)
			menu.add(saveMenu, kSaveAsMItem);
		menuBar.add( menu );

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
	*  Method that will build an "Save As" menu containing a list of all the FTableReader objects that
	*  are capable of writing to files.
	*
	*  @param  title	The title for the menu that is created.
	*  @returns A JMenu instance containing a list of all FTableReader objects that can write to
	*           files in various formats.  If there are no appropriate readers available,
	*           null is returned.
	**/
	private JMenu buildSaveAsMenu(String title) {
	
		//  Get the list of data readers that are available.
		FTableReader[] allReaders = FTReaderFactory.getAllReaders();
		if (allReaders == null || allReaders.length < 1)
			return null;

		//	Create the menu
		JMenu menu = new JMenu(title);
		
		//  Loop over all the readers.
		boolean noneFound = true;
		for (FTableReader reader : allReaders) {
			
			if (reader.canWriteData()) {
				//  Found a "writer".
				noneFound = false;
				
				//  Create a menu item for it.
				JMenuItem menuItem = new JMenuItem(reader.toString() + "...");
				menuItem.addActionListener( new SaveAsMenuListener(reader) );
				menuItem.setActionCommand( reader.toString() );
				menuItem.setEnabled( true );
				
				//  Add the menu item to the menu.
				menu.add(menuItem);
			}
		}
		
		if (noneFound)  menu = null;
		
		return menu;
	}

	/**
	*  Defines an action listener for our save as menu items.
	**/
	private class SaveAsMenuListener implements ActionListener {
		//  Keep a reference to the reader used by this menu.
		private final FTableReader reader;
		
		public SaveAsMenuListener(FTableReader reader) {
			this.reader = reader;
		}
		
		public void actionPerformed( ActionEvent evt ) {
			if (allTables != null && allTables.size() > 0)
				handleSaveAs();
		}

		/**
		*  Handles saving the data using this menu item's FTableReader instance.
		**/
		private void handleSaveAs() {

			// Get a list of the items the user has selected.
			Object[] selection = tableList.getSelectedValues();
			if ( selection == null || selection.length < 1 )
				return ;
		
			// Bring up a file chooser.
			File file = saveChooser(reader.toString(), "." + reader.getExtension());
			if (file != null) {
				fileRef = file;
				
				//	Export the data.
				exportData(selection, reader, file);
			}

		}


		/**
		*  Method that exports the specified data to the specified file using
		*  the specified writer.
		*
		*  @param selection  A list of the names of the selected tables to be saved.
		*  @param writer     The FTableReader to use to write out the data.
		*  @param theFile    Reference to the file path where the file should be written.
		**/
		private void exportData(Object[] selection, FTableReader writer, File theFile) {

			// Create a new table database containing only the selected tables.
			FTableList theTables = FTableList.newInstance();
			for ( Object item : selection )
				theTables.add( (Float64Table)allTables.get( (String) item ) );

			// Copy over the notes.
			theTables.addAllNotes( allTables.getAllNotes() );

			OutputStream output = null;
			try {
				// Write out the selected tables using the specified writer.
				output = new FileOutputStream(theFile);
				writer.write( output, theTables );
				
			} catch( IOException e ) {
				theFile.delete();
				JOptionPane.showMessageDialog( MainWindow.this, e.getMessage(), "I/O Error",
							JOptionPane.ERROR_MESSAGE );
			} catch( ArrayIndexOutOfBoundsException e ) {
				theFile.delete();
				JOptionPane.showMessageDialog( MainWindow.this, e.getMessage(), "I/O Error",
							JOptionPane.ERROR_MESSAGE );
			} finally {
				//  Make sure an close the file when we are done.
				if (output != null) {
					try { output.close(); } catch (IOException ignore) {}
				}
			}
		}

	}   //  end class SaveAsMenuListener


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
	*  Handle the user clicking on the "Add" button.
	*  Reads in a table file selected by the user and adds
	*  those tables to mthe ones already in memory (if any).
	**/
	public void handleAdd( ActionEvent event ) {

		// Does this data already have a file name/path associated with it?
		File theFile = fileRef;
		
		// Bring up a file chooser.
		FileDialog fd = new FileDialog( this, "Choose a table file to add:", FileDialog.LOAD );
		// Prompt the user with the existing name/path.
		if ( theFile != null )
			fd.setDirectory( theFile.getParent() );

		fd.setFilenameFilter( app.getFilenameFilter() );
		fd.setVisible(true);

		// Get user input from the file dialog.
		String fileName = fd.getFile();
		if (fileName != null) {
			// The user has supplied a file name/path.
            theFile = new File(fd.getDirectory(), fileName);
			
			//	Attempt to read in the data file.
			FTableList newDB = readData(this, theFile, false);
			
			//	Add the newly read in tables to this window's display.
			addNewTables(newDB);
			if (newDB != null)
				//	Save off a reference to the last opened file.
				fileRef = theFile;
		}
		
	}
	
	/**
	*  Add a new table database to the list of tables in this window.
	*
	*  @param newDB  A new list of data tables.
	**/
	public void addNewTables(FTableList newDB) {
		if (newDB != null) {
			if (allTables == null) {
				//	Window currently has no data in it.
				allTables = newDB;
				
				//	Add all the new tables to our displayed list.
				listModel.clear();
				for (Float64Table newTable : allTables) {
					listModel.addElement(newTable.getName().toString());
				}
				
			} else {
				//	Add to existing window's data.
				for (Float64Table newTable : newDB) {
					allTables.add( newTable );
					listModel.addElement(newTable.getName().toString());
				}
			}
			
			// Update the display.
			this.repaint();
		}
	}
	
	/**
	*  Method that reads in a data file and return the resulting model data structure.
	*
	*  @param parent    The parent frame for dialogs (null is fine).
	*  @param theFile   The file to be read in.  If null is passed, this
	*                   method will do nothing.
	*  @param skipUnknown If <code>true</code>, then files with unknown types will be silently ignored.
	*                     If <code>false</code>, then files with unknown types are reported to the user.
	**/
	private static FTableList readData(Frame parent, File theFile, boolean skipUnkown) {
		if (theFile == null)	return null;
		
		FTableList tables = null;
		InputStream input = null;
		try  {
			//  Get a reader for the selected file.
			FTableReader reader = FTReaderFactory.getReader(theFile);
			if (reader == null) {
				if (skipUnkown)	return null;
				throw new IOException("A reader for the file, \"" + theFile.getName() + "\", can not be found.");
			}
			
			// The user has selected one of the formats we support.
			input = new FileInputStream(theFile);
			tables = reader.read(input);

		} catch( FileNotFoundException e ) {
			JOptionPane.showMessageDialog( parent, "The file \"" + theFile.getName() +
					"\" was not found!", "File Not Found", JOptionPane.ERROR_MESSAGE );
		} catch( IOException e ) {
			e.printStackTrace();
			JOptionPane.showMessageDialog( parent, e.getMessage(), "I/O Error",
					JOptionPane.ERROR_MESSAGE );
		} finally {
			//  Make sure we close the stream no matter what happens.
			if (input != null) {
				try { input.close(); } catch(IOException ignore) {}
			}
		}
		
		return tables;
	}
	
	
	/**
	*  Handle the user clicking on the "Remove" button.  Removes
	*  the selected tables from the list of currently open tables.
	**/
	public void handleRemove( ActionEvent event ) {

		if ( ! tableList.isSelectionEmpty() ) {

			// Get a list of the items the user has selected.
			Object[] selection = tableList.getSelectedValues();
			int length = selection.length;

			// Create a message to display to the user.
			StringBuffer buffer = new StringBuffer( "Are you sure you want to remove these tables?\n    " );
			for ( int i = 0; i < length; ++i ) {
				buffer.append( (String)selection[i] );
				if ( i < length - 1 )
					buffer.append( ", " );
			}

			// Ask the user for confirmation.
			int result = JOptionPane.showConfirmDialog( this, buffer.toString(), "Warning",
			JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE );
			if ( result == JOptionPane.YES_OPTION ) {
				//	Get the indicies for the selected rows of the table.
				int[] rows = tableList.getSelectedIndices();
				
				// The user has confirmed, so remove the selected tables from database and list.
				length = rows.length;
				for ( int i = length-1; i >= 0; --i ) {
					int row = rows[i];
					allTables.remove( row );
					listModel.remove( row );
				}
				
				if ( allTables.size() == 0 )
					// No more tables, allow garbage collection on table database.
					allTables = null;

				tableList.clearSelection();

				// Update the display.
				this.repaint();
			}
		}
		
	}

	/**
	*  Handle the user clicking on the "Lookup" button.  Opens a
	*  lookup window and lets the user interactively lookup values
	*  in the table.
	**/
	public void handleLookup( ActionEvent event ) {
		try {
			if ( !tableList.isSelectionEmpty() ) {

				// Get a list of the items the user has selected.
				int[] selection = tableList.getSelectedIndices();

				for (int item : selection ) {
					// Create an instance of a lookup window for each selected table.
					Float64Table theTable = allTables.get( item );
					LookupWindow lookup = new LookupWindow( app, theTable );
					lookup.setVisible(true);
					app.addWindow(lookup);
				}
			}
        } catch (NoSuchMethodException e) {
			e.printStackTrace();
			AppUtilities.showException(null, "No Such Method Error",
								"Copy the following message and e-mail it to the author:", e);
		}
	}

	/**
	*  Handle the user clicking on the "Plot" button.  Opens a
	*  plot window and displays the currently selected table's data.
	**/
	public void handlePlot() {
		try {
			if ( !tableList.isSelectionEmpty() ) {

				// Get a list of the items the user has selected.
				int[] selection = tableList.getSelectedIndices();

				for ( int item : selection ) {
					// Create an instance of a plot window for each selected table.
					Float64Table theTable = allTables.get( item );
					TablePlotWindow plot = new TablePlotWindow( app, theTable );
					plot.setVisible(true);
					app.addWindow(plot);
				}
			}
        } catch (NoSuchMethodException e) {
			e.printStackTrace();
			AppUtilities.showException(null, "No Such Method Error",
								"Copy the following message and e-mail it to the author:", e);
		}
	}

	/**
	*  Handle the user clicking on the "View" button.  Opens a
	*  view window and displays the currently selected table's data.
	**/
	public void handleView() {
		try {
			if ( !tableList.isSelectionEmpty() ) {

				// Get a list of the items the user has selected.
				int[] selection = tableList.getSelectedIndices();

				for ( int item : selection ) {
					// Create an instance of a view window for each selected table.
					Float64Table theTable = allTables.get( item );
					TableViewWindow window = new TableViewWindow( app, theTable );
					window.setVisible(true);
					app.addWindow(window);
				}
			}
        } catch (NoSuchMethodException e) {
			e.printStackTrace();
			AppUtilities.showException(null, "No Such Method Error",
								"Copy the following message and e-mail it to the author:", e);
		}
	}
	
	/**
	*  Handle the user choosing "Open" from the File menu.
	*  Reads in a table file selected by the user and replaces any
	*  existing tables with the ones from that file.
	**/
	public void handleOpen( ActionEvent event ) {
		//	Open a file using the stored path.
		openFileDialog(fileRef, false);
	}
	
	/**
	*  Method that brings up an "Open" dialog allowing the user to select a file from the specified directory.
	*
	*  @param dir  The directory where the dialog should be opened (or <code>null</code> to use the default).
	*  @param addFlag If true, then the new tables are added to the existing list of tables, if false, then
	*				the existing tables are replaced with the new ones.
	**/
	public void openFileDialog(File dir, boolean addFlag) {
	
		// Bring up a file chooser.
		FileDialog fd = new FileDialog( this, "Choose a name for this analysis file",
											FileDialog.LOAD );
		// Prompt the user with the existing path.
		if ( dir != null )
			fd.setDirectory( dir.getPath() );

		fd.setFilenameFilter( app.getFilenameFilter() );
		fd.setVisible(true);

		// Get user input from the file dialog.
		String fileName = fd.getFile();
		if (fileName != null) {
			
			// The user has supplied a file name/path.
            File theFile = new File(fd.getDirectory(), fileName);

			//	Attempt to read in the data file.
			FTableList newDB = readData(this, theFile, false);
			
			if (newDB != null) {
				if (addFlag) {
					//	Add the new ones to the existing list of tables.
					addNewTables(newDB);
					
				} else {
					//	Replace any existing tables with the new ones.
					allTables = newDB;
					
					//	Add all the new tables to our displayed list.
					listModel.clear();
					for (Float64Table newTable : newDB)
						listModel.addElement(newTable.getName().toString());
					
					//	Save off a reference to the last opened file.
					fileRef = theFile;

					// Update the display.
					this.repaint();
				}
				
			}
		}
		
	}

    /**
    *  Displays a file chooser that prompts the user to select
    *  or enter the name of the file to save a table into.
    *
    *  @param  type       The type of file in English.
    *  @param  extension  The extension to use for the file including the ".".
    *  @return Returns a File object for the selected file or "null" if the
    *          user cancels.
    **/
    private File saveChooser(String type, String extension) {
        File chosenFile = null;
        
		// Does this data already have a file name/path associated with it?
		File theFile = fileRef;
		
		// Bring up a file chooser.
		FileDialog fd = new FileDialog( this, "Choose a name for this " + type + " file.",
											FileDialog.SAVE );
		// Prompt the user with the existing path.
		if ( theFile != null ) {
			fd.setDirectory( theFile.getParent() );
			fd.setFile(theFile.getName());
		}
		
		fd.setFilenameFilter( app.getFilenameFilter() );
		fd.setVisible(true);

        String fileName = fd.getFile();
		if (fileName != null) {
		    if ( fileName.toLowerCase().endsWith( extension ) )
		        chosenFile = new File(fd.getDirectory(), fileName);
		    else {
		        chosenFile = new File(fd.getDirectory(), fileName + extension);
				if (chosenFile.exists()) {
					// Build up a message to show the user.
					StringBuffer buffer = new StringBuffer( "The file " );
					buffer.append( chosenFile.getName() );
					buffer.append( " already exists.\nDo you want to overwrite it?" );
					
					//	Ask the user if they want to replace the existing file.
					int result = JOptionPane.showConfirmDialog( this, buffer.toString(), "Warning",
											JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE );
					if ( result != JOptionPane.YES_OPTION )
						// The user does not want to overwrite the existing file.
						chosenFile = null;
					
				}
			}
		}
		
		return chosenFile;
    }
    
	/**
	*  Defines a button listener for our buttons.
	**/
	class ButtonL implements ActionListener {

		public void actionPerformed( ActionEvent evt ) {
			String cmd = evt.getActionCommand();
			
			if ( cmd.equals( "Add" ) )
				handleAdd( evt );
				
			else if ( cmd.equals( "Remove" ) )
				handleRemove( evt );
				
			else if ( cmd.equals( "Lookup" ) )
				handleLookup( evt );
			
			else if ( cmd.equals( "Plot" ) )
				handlePlot();
				
			else if ( cmd.equals( "View" ) )
				handleView();
		}

	}

}



