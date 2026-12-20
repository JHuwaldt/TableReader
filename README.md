<img src="art/TableReader_Icon_512x512.png" alt="Table Reader icon" width="160">

# Table Reader

Table Reader is a Java desktop application for viewing, plotting, looking up values in, and converting n-dimensional function tables, such as aerodynamic coefficient tables used by trajectory and flight simulation programs.

- **Convert** tables between the file formats listed below.
- **View and edit** table values and breakpoints in a grid, and copy them to the clipboard.
- **Plot** tables, including cross-plots of tables with many dimensions, and save plots as PNG or SVG files.
- **Look up** values interactively, with linear interpolation between breakpoints.

![Table Reader's main, lookup, table view and plot windows showing a drag coefficient table](art/Screen_Shots/ScreenShot1.png)

See [README.txt](README.txt) for the full revision history. The program's home page is [github.com/JHuwaldt/TableReader](https://github.com/JHuwaldt/TableReader).

## Supported formats

| Format | Extension | Read | Write | Notes |
| --- | --- | :---: | :---: | --- |
| CSV (specially organized) | `.csv` | ✓ | ✓ | All tables in a file share the same breakpoints |
| FDA (Function Data Handling System ASCII) | `.fda` | ✓ | ✓ | Any number of tables and dimensions; values are rounded to fit fixed-width fields |
| ART FlightLab SAV | `.sav` | ✓ | ✓ | Airfoil and uniform fuselage aerodynamics tables only |
| POST | `.dat` | ✓ | ✓ | Up to 3 dimensions |
| POST 2 | `.dat` | ✓ | ✓ | Sub-tables must share the same breakpoints |
| OTIS | `.itd` | ✓ | ✓ | |
| C81 airfoil aerodynamics | `.c81` | ✓ | | |
| S/HABP Mark V print file | `.out` | ✓ | | |

The [Sample Data](Sample%20Data) folder has example files for every format except S/HABP.

## Running

The macOS application has its own Java runtime, so nothing else needs to be installed. On other systems, install Java 11 or later and double-click `TableReader.jar`, or run it from the command line:

```bash
java -jar TableReader.jar [--dir <folder>] [file ...]
```

| Option | Action |
| --- | --- |
| `file ...` | Open these table files |
| `--dir <folder>` | Ask for a file to open, starting in this folder |
| `-v` | Print the version |
| `-h`, `--help` | Print the command line help |

### First run on macOS

macOS will block Table Reader the first time you open it, because it was downloaded from the internet and does not have an Apple Developer ID signature. Drag the application from the disk image to your Applications folder, try to open it once and dismiss the warning, and then:

1. Open **System Settings**.
2. Open **Privacy & Security**.
3. Scroll down to **Security**.
4. Find the message saying that Table Reader was prevented from running and click **Open Anyway**.

You should be able to run Table Reader normally from then on.

Alternatively, remove the quarantine flag that macOS puts on downloaded files by running this command in Terminal (adjust the path if you put the application somewhere else):

```bash
xattr -dr com.apple.quarantine "/Applications/Table Reader.app"
```

## Building

You need a Java 11 or later JDK and [Apache Ant](https://ant.apache.org/). The required libraries are in `lib/`.

```bash
ant jar      # build jars/TableReader.jar
ant run-jar  # build and run the program
ant test     # run the JUnit 5 tests
```

Running `ant` with no target also builds the macOS application in `dist/`. That works only on macOS, and it needs a Java runtime in `../MyJavaLib/universal_jre-main`, which is not part of this repository.

## Project layout

| Folder | Contents |
| --- | --- |
| `src/` | The application (default package) |
| `src/jahuwaldt/` | Table, file format and Swing code, kept in step with the author's separate `jahuwaldt-java-lib` library |
| `resources/` | User interface text, icon and the list of file formats |
| `test/`, `lib-test/` | Tests and the JUnit launcher |
| `Sample Data/` | Example table files |

To add a file format, write a class that implements [`FTableReader`](src/jahuwaldt/js/tables/FTableReader.java) and list it in [`FTableReader.properties`](resources/FTableReader.properties).

## License

Copyright © 2000-2026 Joseph A. Huwaldt

Table Reader is free software, licensed under the [GNU General Public License](Licenses/GPL_license_3.0.txt), version 3 or (at your option) any later version. It comes with no warranty.

Some source files are instead under the [GNU Lesser General Public License](Licenses/LesserGPL_license_3.0.txt), version 3 or later, or are in the public domain, as noted at the top of each file. The bundled third-party libraries have their own licenses; see the [Licenses](Licenses) folder.
