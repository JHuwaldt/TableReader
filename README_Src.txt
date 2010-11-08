Table Reader Source Code README
7-NOV-2010

Most of the source code for Table Reader is protected either by the General Public License (GPL) or by the Lesser General Public License (LGPL).  Copies of both licenses are provided along with the source code and the header of each source file indicates it's legal status (GPL, LGPL, public domain, or not written by me).

The Table Reader source code is 100% pure Java.  It uses a number of open source libraries.  Notes on each of those is provided here:

MRJAdapter, Version 1.1, License: Artistic License
The MRJAdapter library (https://mrjadapter.dev.java.net/) is used to provide MacOS X specific behavior.  This library will do something appropriate on non-Mac platforms, but adds specific behavior that Mac users expect (Mac users are very particular you know). When compiling, make sure that MRJAdapter.jar is on your class path.

OstermillerUtils, Version 1.03.00, License: LGPL
Ostermiller's Browser Opener package (http://www.ostermiller.org/utils/Browser.html) to handle the user clicking on hyperlinks in the about box.  I have included the 1.03.00 version as it was the last LGPL version of this library (current versions are full GPL).  When compiling, make sure that ostermillerutils_1_03_00.jar is on your class path.

JScience, Version 4.3.1, License: JScience License
The JScience package (http://jscience.org) provides support for realtime programming and very fast implementations of collections.  In addition, there is a nice units package and some math/science packages.  The core table manipulation classes in Table Reader have been made realtime safe for another application by using this package.  When compiling, make sure that jscience.jar is on your class path.

JFreeChart, Version 1.0.7, License: LGPL
JCommon, Version 1.0.12, License: LGPL
JFreeChart (and JCommon) are used to provide high quality plotting capabilities to Table Reader. When compiling, make sure that jcommon-1.0.12.jar and jfreechart-1.0.7.jar files are on your class path.

Apache Batik, Version 1.7, License: Apache License
Table Reader uses Batik to allow saving plots in SVG format.  The following files must be on your classpath when compiling:  batik-awt-util.jar, batik-css.jar, batik-dom.jar, batik-ext.jar, batik-svg-dom.jar, batik-svggen.jar, batik-util.jar, batik-xml.jar.


TableReader is set up to use the Apache ant build system (http://ant.apache.org/).  To build TableReader from the DOS or Unix command line, cd into the TableReaderSrc directory, edit the "build.xml" file for your platform's needs (possibly to remove the MacOS X specific and/or Windows specific builds if you are not interested in that), and execute the "ant" command.  This will compile the program, place a double-clickable JAR file in the "dist" directory, create a MacOS X application bundle in the "dist" directory, and use Launch4J (http://launch4j.sourceforge.net/) to create a Windows executable file in the "dist" directory.

To execute the program, you would execute the following command under Windows (at the DOS prompt):

java -jar dist/TableReader.jar

Or double-click on the JAR file found at that location.

On a Mac, you can just double-click on the application found under "dist".

On Windows, you can double-click on the TableReader.exe file found in the "dist" directory.

That's all I can think of right now.  If you have any other problems with the source code, don't be afraid to contact me.

Ad astra,

Joseph A. Huwaldt
jhuwaldt@me.com
