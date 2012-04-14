/*
*  TableReader  -- A Java Application for reading, viewing, and writing out functional tables.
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
import java.awt.Frame;
import java.awt.FileDialog;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.datatransfer.Clipboard;
import java.io.File;
import java.io.FilenameFilter;
import java.net.URL;
import java.util.List;
import java.util.ArrayList;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JMenuBar;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.UIManager;
import javax.swing.event.HyperlinkListener;
import javax.swing.event.HyperlinkEvent;

import com.Ostermiller.util.Browser;

import net.roydesign.ui.StandardMacAboutFrame;
import net.roydesign.app.QuitJMenuItem;
import net.roydesign.app.AboutJMenuItem;

import jahuwaldt.swing.MDIApplication;
import jahuwaldt.swing.AppUtilities;
import jahuwaldt.io.ExtFilenameFilter;
import jahuwaldt.js.tables.*;


/**
*  An application that can read, view, and write out a number
*  of different functional table formats.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author    Joseph A. Huwaldt    Date:  February 19, 2000
*  @version   April 14, 2012
**/
public class TableReader extends MDIApplication {

	// Some strings of information about this program.
	private static final String aName = "Table Reader";
	private static final String aVersion = "1.11.0";
	public static final String aAuthor = "Joseph A. Huwaldt";
	public static final String aModDate = "Arpil 14, 2012";
	public static final String cwYear = "2000-2012";

	// Definition of this application's menus.
	private static final 
		String[][] fileMStrings ={  { "New", null, null },
									{ "Open...", "O", "handleOpen" },
									{ null, null, null },
									{ "Close", "W", null },
									{ "Save As...", null, null} };

	private static final 
		String[][] editMStrings = { { "Undo", "Z", null },
									{ null, null, null },
									{ "Cut", "X", null },
									{ "Copy", "C", null },
									{ "Paste", "V", null } };

	/**
	*  A file filter that recognizes MacOS file types.
	**/
	private ExtFilenameFilter fnFilter = new ExtFilenameFilter();
	

	//-----------------------------------------------------------------------------------
    /**
    *  Entry point for this application.  This is where
    *  it starts up from.
    **/
	public static void main( String[] args ) {
	
		try {
			// Set the system look and feel to hide that hideous Java LAF.
			AppUtilities.setSystemLAF();

			//  Initialize the Browser Opener class.
			Browser.init();
			
			// Create an instance of our application to get things rolling.
			new TableReader(args);
			
			
         } catch (NoSuchMethodException e) {
			e.printStackTrace();
			AppUtilities.showException(null, "No Such Method Error",
							"Please copy the following error message and send it to the author.", e);
			System.exit(0);

		} catch (Throwable e) {
		    e.printStackTrace();
			AppUtilities.showException(null, "Initialization Error",
							"Please copy the following error message and send it to the author.", e);
			System.exit(0);
		}
		
		
	}


    /**
    *  Construct a new TableReader application and open and empty window.
    **/
    public TableReader(String[] args) throws NoSuchMethodException {
        super(aName);

		//	Define the file name filter for this application.
		defineFNFilter();

		//  Create the menu bar.
		JMenuBar menuBar = createMenuBar();
	    
		// Add the menu bar to this application.
		//  Cause the application to stay open when the last window is closed under MacOS.
		//  When the last window is closed, a menu bar will remain for the application with no
		//  window open.  This is standard MacOS behavior and will not happen on other platforms.
		setFramelessJMenuBar( menuBar );
		
		if (args.length > 0) {
			//	Deal with the command line arguments.
			
			//	Return a list of arguments without the options.
			List<String> argsNoOptions = argumentsWithoutOptions(args);
				
			if (argumentStartsWith(args, "-h") >= 0 || argumentStartsWith(args, "--help") >=0)
				printHelpAndDie();
				
			if (argumentStartsWith(args, "-v") >= 0) {
				System.out.print("TableReader version ");
				System.out.println(aVersion);
				System.out.println();
			}
			
			//	Create an instance of the application window using the supplied data files.
			MainWindow window = null;
			if (argsNoOptions.size() > 0) {
				List<File> files = new ArrayList();
				for (String filename : argsNoOptions) {
					File file = new File(filename);
					files.add(file);
				}
				window = MainWindow.newWindowFromDataFiles(this, files);
			}
			
			int idx = argumentStartsWith(args, "--dir");
			if (idx >= 0) {
				//	The user wants to have the user select a file from the specified directory.
				
				//	Parse out the file path name.
				String path = args[idx+1].trim();
				File dir = new File(path);
				if (dir.exists()) {
					
					//	Create a new window if it hasn't been created already.
					if (window == null) {
						window = new MainWindow(this);
						window.setVisible(true);
						this.addWindow(window);
					}
					
					//	Bring up the file selection dialog.
					window.openFileDialog(dir.getAbsoluteFile(), true);
				}
				
			}
			
			//	If the command-line options did not include opening any files, then exit.
			if (idx < 0 && argsNoOptions.size() <= 0)
				System.exit(0);
				

		} else {
			//	No command line options, just create an empty window.
			//  Create a main window frame for this application.
			MainWindow window = new MainWindow(this);
			window.setVisible(true);
			this.addWindow(window);
		}
    }
	
	/**
	*  Method that prints a help message to standard out and then exits the program.
	**/
	private static void printHelpAndDie() {
		System.out.println();
		System.out.println("TableReader -- Functional Table Reading/Plotting/Converting Program");
		System.out.println("Usage:");
		System.out.println("    java -jar TableReader.jar [--dir path] filename1 [filename2] [filename3] ...");
		System.out.println("    where:");
		System.out.println("        path = Optional directory where the user will be asked to select from a list of files.");
		System.out.println("        filename = The functional table file to be plotted.");
		System.out.println();
		System.exit(0);
	}
	
	/**
	*  Returns the index of of the argument that starts with the specified string (ignoring case)
	*  or -1 if the argument is not found.
	**/
	private int argumentStartsWith(String[] args, String value) {
		value = value.toLowerCase();
		int length = args.length;
		for (int i=0; i < length; ++i) {
			if (args[i].toLowerCase().startsWith(value))	return i;
		}
		return -1;
	}
	
	/**
	*  Takes the input list of arguments and strips out any arguments that are options
	*  (i.e.: start with "-").
	**/
	private List<String> argumentsWithoutOptions(String[] args) {
		List<String> list = new java.util.ArrayList();
		int length = args.length;
		for (int i=0; i < length; ++i) {
			if (!args[i].startsWith("-"))
				list.add(args[i]);
				
			//	Skip the next argument if this one starts with "--".
			if (args[i].startsWith("--"))
				++i;
		}
		return list;
	}
	
	/**
	*  Return the index to the argument that starts with the specified
	*  value (ignoring case).
	*
	*  @param args  The list of all the arguments.
	*  @param value The value we are looking for.
	*  @return the index to the argument that starts with the specified
	*          value ignoring case or -1 if none could be found.
	**/
	private int argumentIndex(String[] args, String value) {
		value = value.toLowerCase();
		int length = args.length;
		for (int i=0; i < length; ++i)
			if (args[i].toLowerCase().startsWith(value))
				return i;
		return -1;
	}
	
	/**
	*  Method that sets up the file name filter for this application.
	**/
	private void defineFNFilter() {
	
		//  Get the list of data readers that are available.
		FTableReader[] allReaders = FTReaderFactory.getAllReaders();
		
		// Set up the file name filter.
		if (allReaders != null) {
			for (FTableReader reader : allReaders)
				fnFilter.addExtension( reader.getExtension() );
				
			//  Add any other extensions that might be encountered that we should be able to read.
			fnFilter.addExtension( "FDHS" );
			fnFilter.addExtension( "itd" );
			fnFilter.addExtension( "inp" );
		}

	}
	
	/**
	*  Method that returns the version string for this application.
	**/
	public String getVersion() {
		return aVersion;
	}
	
	/**
	*  Method that returns a reference to this application's file name filter.
	**/
	public FilenameFilter getFilenameFilter() {
		return fnFilter;
	}
	
	/**
	*  Handle the user requesting a new document window.
	*  Creates a new instance of this application's main document window.
	*
	*  @param  event  The event that caused this method to be called.  May be "null"
	*                 if this method is called by MDIApplication or one of it's subclasses.
	**/
	public Frame handleNew( ActionEvent event) {
		MainWindow window = null;
		try {
		
			window = new MainWindow(this);
			window.setVisible(true);
			this.addWindow(window);
			
        } catch (NoSuchMethodException e) {
			e.printStackTrace();
			AppUtilities.showException(null, "No Such Method Error",
								"Copy the following message and e-mail it to the author:", e);
		}
		
		return window;
	}
	

	/**
	*  Handles the user choosing "Open" from the File menu.
	**/
	public void handleOpen( ActionEvent event ) {
		//  Create a new document window.
		MainWindow window = (MainWindow)handleNew(null);
		
		//  Have the new window handle opening the files.
		window.handleOpen(null);
	}
	

	/**
	*  Initializes the menus associated with this window.
	**/
	private JMenuBar createMenuBar() throws NoSuchMethodException {

		JMenuBar menuBar = new JMenuBar();
		
		// Set up the file menu.
		JMenu menu = menu = AppUtilities.buildMenu( this, "File", fileMStrings );
		menuBar.add( menu );

		//  Add a Quit menu item.
		QuitJMenuItem quit = this.getQuitJMenuItem();
		quit.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				handleQuit(e);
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
		menu = this.newWindowsMenu("Windows");
		menuBar.add(menu);
		
		//	Create an about menu item.
		AboutJMenuItem about = createAboutMenuItem();
		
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
	*  Create an about menu item for use in this application.
	**/
	public AboutJMenuItem createAboutMenuItem() {
	
		AboutJMenuItem about = this.getAboutJMenuItem();
		about.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				//  Load in the application's icon image.
				Icon appIcon = null;
				try {
					URL imgURL = TableReader.class.getResource( "Icon64x64.png" );
					appIcon = new ImageIcon(imgURL);
				} catch (Exception ex) {ex.printStackTrace();}
				
				//  Create a standard looking dialog box that displays the credits.
				String credits = "<html><body><b>Author:</b><br>" + aAuthor + "<br>";
				credits += "<a href=\"mailto:jhuwaldt@me.com\">jhuwaldt@me.com</a><br>";
				credits += "<br>The following open source libraries are used by this program and can be made available by the author:<br>";
				credits += "<br><b>Apache Batik</b><br>";
				credits += "<a href=\"http://xmlgraphics.apache.org/batik/\">http://xmlgraphics.apache.org/batik/</a><br>";
				credits += "by <a href=\"http://xmlgraphics.apache.org/\">The Apache XML Graphics Project</a><br>";
				credits += "<br><b>Bare Bones Browser Launch</b><br>";
				credits += "<a href=\"http://www.centerkey.com/java/browser/\">http://www.centerkey.com/java/browser/</a><br>";
				credits += "by Dem Pilafian: &nbsp;<a href=\"mailto:dem@pilafian.com\">dem@pilafian.com</a><br>";
				credits += "<br><b>JScience</b><br>";
				credits += "<a href=\"http://jscience.org/\">http://jscience.org/</a><br>";
				credits += "by Jean-Marie Dautelle:  <a href=\"jean-marie@dautelle.com\">jean-marie@dautelle.com</a><br>";
				credits += "<br><b>The JFreeChart Project</b><br>";
				credits += "<a href=\"http://www.jfree.org/jfreechart/\">http://www.jfree.org/jfreechart/</a><br>";
				credits += "<br><b>MRJ Adapter</b><br>";
				credits += "<a href=\"http://java.net/projects/mrjadapter\">http://java.net/projects/mrjadapter</a><br>";
				credits += "by Steve Roy: &nbsp;<a href=\"mailto:sroy@mac.com\">sroy@mac.com</a><br>";
				credits += "<P ALIGN=CENTER><BR>" + aName + " comes with ABSOLUTELY NO WARRANTY;";
				credits += "<BR>This is free software, and you are welcome to redistribute ";
				credits += "it and it's source code under certain conditions.";
				credits += "<BR>Source code is available at:";
				credits += "<BR><a href=\"http://thehuwaldtfamily.org/java/\">";
				credits += "http://thehuwaldtfamily.org/java/</a></P>";
				credits += "</body></html>";
				StandardMacAboutFrame f = new StandardMacAboutFrame(aName, getVersion() + " - " + aModDate);
				f.setApplicationIcon(appIcon);
				f.setCopyright("Copyright " + cwYear + ", " + aAuthor);
				f.setCredits(credits, "text/html");
				f.setHyperlinkListener(new HyperlinkListener() {
					public void hyperlinkUpdate(HyperlinkEvent e) {
						if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
							try {
								//  Display the selected URL in the default browser for this platform.
								Browser.displayURL(e.getURL().toString());
							} catch (Exception ex) {
								AppUtilities.showException(null, "Unexpected Error",
													"Copy the following message and e-mail it to the author:", ex);
								ex.printStackTrace();
							}
						}
					}
				});
				f.setVisible(true);
			}
		});
		
		return about;
	}
	
	
}

