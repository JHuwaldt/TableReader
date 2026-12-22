README for:  Table Reader
Written by:  Joseph A. Huwaldt <jhuwaldt@mac.com>
Version:  1.14.1
Date:  December 22, 2026
Web site:  https://github.com/JHuwaldt/TableReader


Table Reader is a Java program that can read n-dimensional functional tables from various file formats and convert between them. In addition, the program allows you to interactively do lookups into the tables and make simple plots of the tables. The Table Reader program can currently read and write several table file formats including: FDA, specially formatted CSV, ART FlightLab SAV, POST, POST 2, and OTIS table files.  In addition, it can read, but cannot write, C81 format airfoil aerodynamics tables and S/HABP print files.  Examples of most of these table file formats can be found in the "Sample Data" folder.

FDA stands for "Function Data Handling System ASCII". FDA is the most complete ASCII format that this program supports. It allows for any number of tables per file, with any number of dimensions per table, and it allows for both table level and file level comments (which are currently ignored by the table classes implemented in Table Reader).

CSV stands for "Comma Separated Values". The CSV format is convenient for moving tables to and from Excel, but it requires that all the tables in the file have the exact same set of breakpoints and has only file level notes (not table level) that are contained in 4 lines of header at the start of the file.

The SAV file formats are specific to ART's (Advanced Rotorcraft Technology's) FlightLab simulation system (http://www.flightlab.com/).  These formats are only useful when working with FlightLab and are not useful for any other purpose.  Per FlightLab's requirements, they are hard coded with certain table names and relationships.  There are actually two different FlightLab SAV formats supported:  2D airfoil aero data SAV files and 3D uniform fuselage aero data SAV files.

C81 airfoil aerodynamics tables are data tables used to provide airfoil aerodynamics data to the Bell C81 helicopter simulation system.  Table Reader assumes that there are three tables per file and that they are (in order):  sectional cl, cd, and cm.  Each of these three tables can have a different set of Mach and angle of attack breakpoints.

POST, POST II, and OTIS (http://otis.grc.nasa.gov/background.html) are trajectory optimization programs commonly used in the U.S. aerospace industry.  POST and POST II were developed by Lockheed Martin and NASA, and OTIS was developed by Boeing and NASA.

S/HABP is the Supersonic/Hypersonic Arbitrary Body Program and is a simple hypersonic impact angle method that has a long history.  This program attempts to read tables from S/HABP Mark V print files, but will not work with S&C derivatives or overly complex combinations of cases.


Installing on macOS:
Download TableReader_MacOS.dmg, mount it by double-clicking on it, and drag the Table Reader icon to a convenient location on your hard drive (usually the "Applications" folder).  No additional software is required.

On macOS the security settings will prevent you from being able to run this program since it was downloaded from the internet and does not have an Apple Developer ID signature (I am not an "identified developer").  After trying to run it for the first time and dismissing the warnings, you will need to do the following:

1) Open System Settings
2) Open Privacy & Security
3) Scroll down to "Security"
4) Find a message saying that Table Reader was prevented from running because it is from an unknown developer and click the "Open Anyway" button.

You should be able to run Table Reader from then on.

Alternatively, you can remove the quarantine flag that macOS puts on downloaded files, using the Terminal.  Copy the application to its final location first, then open Terminal and run this command (adjust the path if you put the application somewhere other than "Applications"):

    xattr -dr com.apple.quarantine "/Applications/Table Reader.app"

After that the application should start with a double-click.  You can also drag the application icon onto the Terminal window after typing "xattr -dr com.apple.quarantine " (with a trailing space) to fill in the path.


Revision History:
Version: 1.14.1 22-DEC-2026
* OTIS table files are now written with no line longer than 130 characters. Version 1.14.0 could write much longer lines of numbers, which OTIS and its ODIE utility cannot read.

Version: 1.14.0 20-DEC-2026
* Saving a file now never damages an existing file if something goes wrong while writing it.
* Editing a cell in the table view now keeps every digit that was typed, and copying from the table view copies values at full precision. Only the display is rounded.
* CSV and OTIS table files are now written at full precision, so that reading a file back in gives exactly the same numbers.
* Fixed the CSV reader to handle tables that have repeated breakpoints.
* Fixed the FDA reader to handle numbers that run together because they fill their columns.
* The POST writer now refuses tables with more than 3 dimensions, and the POST 2 reader now refuses tables with sub-tables that have different breakpoints.
* Fixed the POST and POST 2 readers to handle tables named "e" or "e1", and the POST 2 reader to handle tables with names that start with "c".
* Characters in table and variable names that the FDA, CSV, and POST 2 formats cannot hold are now replaced with "_" when writing.
* Fixed problems with selecting several dimensions at once in the plot dimensions dialog, with plotting tables that have repeated or single breakpoints, and with the plot step buttons.
* Fixed the lookup window so that typed values are used exactly as entered and small or large results are displayed properly.
* Files that cannot be read now give an error message and no longer stop the other files dropped with them from being read.
* Notes from files that are added to a window are now kept.
* The "--dir" command line option now reports a missing or invalid folder.
* Fixed the "-v" command line option, which crashed instead of printing the version.
* The macOS version now uses the Java version that is bundled with it in preference to any other installed version when opened from the Finder.
* Removed the obsolete NASA 2, 3, or 4 argument table format reader.
* Changed the license to the GNU General Public License version 3 or later.

Version: 1.13.7c 26-NOV-2026
* Fixed an issue with running on macOS 27.2. Other OS versions are unchanged.

Version: 1.13.7b 05-FEB-2025
* Fixed an issue with running on macOS 15.1. Other OS versions are unchanged.

Version: 1.13.7 15-JAN-2024
* Removed the seriously out-of-date MRJAdapter and Bare Bones Browser Launcher libraries and replaced them with the now standard java.awt.Desktop class.
* Modified macOS application bundle to work better on modern versions of macOS.
* The macOS version has a Java 11 compatible JRE bundled with the application (you do not need to have Java installed to run this version).
* Removed obsolete Dynetics table format reader.

Version: 1.13.6 09-OCT-2020
* Fixed a bug with an underlying library (MRJAdapter) that wasn't compatible with recent versions of Java (Java 15 in particular).

Version: 1.13.5 23-OCT-2018
* Fixed the POST2 table reader to always reserve the first column of the output file for comment characters.  All data is indented by at least one space/column.

Version: 1.13.4 15-MAR-2017
* Fixed OTISTableReader to ignore anything after the 30th column in most of the table header lines.  Some users were putting comments out there.
* Modified CSVReader to not write out blank lines in the header but instead to write out a single comma.  Recent versions of Excel simply skip the blank lines, messing up the format completely.
* Fixed a long-standing bug with the Windows menu getting out of sync with the open windows.
* Improved an error message output from POST2TableReader to better explain what really happened.
* Modernized code to use more features of recent versions of Java.  Cleaned up and reformatted.

Version: 1.13.3 11-JAN-2015
* Changed default OTIS file extension from "dat" to "itd".
* Fixed a bug that prevented the program from running with newer versions of Java on MacOS X.
* Removed some use of deprecated code.
* Cleaned up code formatting and documentation.

Version: 1.13.2 27-APR-2014
* Fixed a threading issue that could cause the program to randomly freeze up on some systems (especially Windows).
* Updated to the latest version of JFreeChart (1.0.17).
* The program now requires Java 1.6 (Java 6) or later.

Version: 1.13.1 27-NOV-2013
* Corrected an error with writing OTIS table files that would result in illegal table or independent variable names in some circumstances.  Also corrected an error with reading multiple tables from a single OTIS table file.

Version: 1.13.0 02-NOV-2013
* Improved OTIS table reader so that it maintains information about the degree of the curve fits in the tables between reading in and writing out an OTIS table file.
* Added information on the number of breakpoints in each dimension to the main window's table list display.
* Added the ability to enter an "undefined value" that, if it occurs in the table, will not be plotted.
* Minor corrections to messages displayed.

Version: 1.12.0 27-OCT-2013
* Modified the POST3D table reader to be more robust.
* Corrected CSV reader to never use commas as decimal separators no matter the user's locale.
* Changed the OTIS table file comment character to "!" and output tables are now always set to be linearly interpolated.
* Added support for using drag-and-drop to open files (just drag the file onto the main window's table list area).

Version: 1.11.2 30-JUN-2012
* Fixed a bug that prevented the reading of POST3D tables that start with "p$tab" rather than just "$tab".
* Dynetics tables are now written out with two spaces for delimiters rather than a tab character.
* The "END" is now omitted when writing out an OTIS file.

Version: 1.11.0 14-APR-2012
* Added support for reading and writing Dynetics Aero Table format files.
* Modified to parse "NaN" as a number from most table formats (not tested on all readers).
* Improved robustness of the CSV file reader.
* Improved OTIS table file parsing to handle tables that have a direct variable multiplier (it is ignored) and have curve fit degree specified (it is ignored).
* Fixed numerous small bugs.

Version: 1.10.0 07-NOV-2010
* Added the ability to run TableReader from a UNIX/DOS command line environment.
* Fixed a bug where removing tables from the table list would not actually remove them, causing much confusion.
* Modified plot renderer to always show plot symbols.
* Added the ability to display an optional cubic spline on mono-variant tables.
* OTIS tables that use "!" as a comment delimiter can now be read.

Version: 1.9.2	11-SEP-2009
Fixed numerous bugs with reading POST and POST II table files.

Version: 1.9.0	7-SEP-2009
Added the ability to read and write POST II table files.  There are some known limitations: table interpolation/extrapolation methods are ignored; all "multisub" tables that are part of a "multi" multivariate table must have the same set of breakpoints.

Version: 1.8.0	9-MAY-2009
Completely rewrote the table manipulation library from scratch.  This was done to support another project, but the results of that effort are being published here.  The new library uses JScience (http://jscience.org/) and, other than the FTableReader instances, is real-time safe.  Other changes: Tables can now be written out in OTIS table format, and a simple ability to read the output from S/HABP has been added, but it is extremely limited in what it can handle.

Version: 1.7.0	4-JAN-2009
Added support for saving plotted tables as Scaled Vector Graphics (SVG) files using the Apache Batik library (http://xmlgraphics.apache.org/batik/).  Corrected a bug with reading POST tables with zero dimensions (zero dimension tables--constants--are now ignored).  Added support for reading and writing POST tables with 3 independent variables.

Version: 1.6.0	14-DEC-2008
Added support for reading and writing POST table files.

Version: 1.5.0	17-FEB-2008
Added a completely new plotting package that allows interactive axis scaling (by dragging the mouse in the plot area), printing of plots, and saving plots to a PNG file. Also added the ability to cross-plot data on tables with more than one independent variable. The project build process is now Apache Ant (http://ant.apache.org/) based.

Version: 1.4.1	3-MAY-2005
Increased the number of fraction digits in FDA output files from 4 to 5.
Fixed a problem with the frameless menu bar on MacOS X.

Version: 1.4.0	18-JUN-2004
Installer will now work with Windows XP.
New pluggable architecture makes adding new table readers/writers easy.
Started using a new library that improves MacOS X integration.  As a side-effect, the application on any platform has a "Windows" menu that can be used to navigate between all open windows.
Dropped support for the "tblz" file format.  If you have any files in this format, they will need to be converted to an ASCII format such as FDA before upgrading to this version.


Version: 1.3.1	16-NOV-2002
Added the ability to read C81 airfoil aero table files. I do not plan on adding the ability to write C81 format files unless someone requests it.

Version: 1.3.0	25-OCT-2002
Added ability to view tables in tabular form and copy table contents to the clipboard for pasting into a spreadsheet like Excel.
Fixed a bug with writing out CSV files where a comma was added, incorrectly, to numbers greater than 1000.
Made the program more MacOS X friendly (about box, better menu integration, etc.).
Program first came under the GPL license.

Version 1.2.4	08-SEP-2002
Fixed a bug in reading FlightLab Airfoil SAV files that was introduced in version 1.2.2.

Version 1.2.3	12-AUG-2002
Fixed a serious bug introduced in Version 1.2.2 that caused the program to ignore the name of the file to save tables to provided by the user (it would just overwrite the file last opened).

Version 1.2.2	10-AUG-2002
Learned that FlightLab Fuselage 2D uniform tables can come in any order in the SAV file. Modified the SAV file reader to reflect this reality.
Removed the Swing file chooser that was being used and replaced it with the old AWT file chooser. It works for this application and looks better and is better behaved on most platforms -- especially MacOS X.

Version 1.2.1	27-MAY-2002
Added support for ART FlightLab SAV files. Picked up new version of plotting library that fixes a bug with plotting one-dimensional tables.

Version 1.2.0	24-NOV-2001
Added support for MacOS X application bundles.


Legal notice:
Table Reader functional table reading and writing program.
Copyright (C) 2000-2026, Joseph A. Huwaldt <jhuwaldt@mac.com>

This program is free software; you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation; either version 3 of the License, or (at your option) any later version.

This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more details.

You should have received a copy of the GNU General Public License along with this program.  If not, see:
    https://www.gnu.org/licenses/gpl-3.0.html

Some of the code for this program is protected by the GNU Lesser General Public License, version 3 or later.  The JFreeChart and JCommon libraries used by this program are protected by the GNU Lesser General Public License, version 2.1 or later.  You can find copies of these licenses included with the program and with the source code.

Some of the code for this program is protected by the Apache License (http://ant.apache.org/license.html).  You can find a copy of this license included with the program and with the source code.

The source code for this program is available for download here:
https://github.com/JHuwaldt/TableReader

Feel free to contact me if you have any problems or questions about this program.

Ad astra,

Joseph A. Huwaldt
jhuwaldt@mac.com
