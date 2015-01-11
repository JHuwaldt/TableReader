Table Reader Source Code README
11-JAN-2015

Most of the source code for Table Reader is protected either by the General Public License (GPL) or by the Lesser General Public License (LGPL).  Copies of both licenses are provided along with the source code and the header of each source file indicates it's legal status (GPL, LGPL, public domain, or not written by me).

The Table Reader source code is 100% pure Java.  It uses a number of open source libraries all of which are included in the source distribution.

TableReader is set up to use the Apache ant build system (http://ant.apache.org/).  To build Table Reader from the DOS or Unix command line, cd into the Table Reader project directory, edit the "build.xml" file for your platform's needs (possibly to remove the MacOS X specific and/or Windows specific builds if you are not interested in that), and execute the "ant" command.  This will compile the program, place a double-clickable JAR file in the "dist" directory, create a MacOS X application bundle and Windows binary executable in the "dist" directory.

To execute the program, you would execute the following command under Windows (at the DOS prompt) or the Unix command line:

java -jar dist/TableReader.jar

Or double-click on the JAR file found at that location.

On a Mac, you can just double-click on the application found under "dist".

On Windows, you can double-click on the TableReader.exe found under "dist".

That's all I can think of right now.  If you have any other problems with the source code, don't be afraid to contact me.

Ad astra,

Joseph A. Huwaldt
jhuwaldt@mac.com
