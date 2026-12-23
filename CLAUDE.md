# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Table Reader is a Java 11 Swing desktop app that reads, views, plots, does interpolated lookups into, and converts between n-dimensional function-table file formats (CSV, FDA, FlightLab SAV, POST, POST 2, OTIS; C81 and S/HABP are read-only). Version history and format descriptions are in `README.txt`. The source is in the default package under `src/` (GUI) plus `src/jahuwaldt/**` (library code).

## Build and run

Ant is the build system (`build.xml`; the `nbproject/` and `nbbuild.xml` files are only for NetBeans). Needs Java 11.

```bash
ant compile        # javac into bin/
ant jar            # jars/TableReader.jar (all lib/*.jar are merged into it)
ant run-jar        # build and run the jar
ant                # default target "install": jar + macOS app in dist/ + copy of the jar to dist/
ant clean install  # full rebuild
```

- The default `install` target builds `dist/Table Reader.app` with jarbundler, copies in a JRE from `../MyJavaLib/universal_jre-main`, and ad hoc signs it with `codesign`. It only works on macOS with that sibling folder present. For a plain jar use `ant jar`.
- Run from the command line: `java -jar dist/TableReader.jar [files...] [--dir <folder>] [-v] [-h]`.
- `scripts/buildDistributions.sh` assembles the Windows/Linux/Mac/source release archives. Its source archive comes from `git archive HEAD`, so only committed files are included. For the Mac disk image it uses `scripts/makeDmg.sh`, which sets the 100x100 icon layout through Finder and so needs a login session. The Windows zip gets its DOS line endings from `zip -l`, so everything copied into it, including `Sample Data/`, must have LF line endings.
- `bin/`, `build/`, `jars/`, `dist/` and `nbproject/` are build output or IDE files and are git-ignored. `resources_macosx/localizations/` must exist (`build.xml` copies it), which is why it holds a `.gitkeep`.
- `ant test` compiles and runs the JUnit 5 tests in `test/` against `bin/` and the `.properties` files. The JUnit console launcher jar is in `lib-test/` and is not merged into `TableReader.jar`. `ReaderRoundTripTest` reads every file in `Sample Data/` and round-trips tables through each writable format; `AppFixesTest` covers saving, cell editing, the plot dimension dialog, plots, the lookup window and window cleanup, and is skipped when there is no display. To run one class use `ant test` and look at the tree output, or run the launcher directly with `--select-class`. There is no linter. Always check that sample files still read after touching a reader. `Float64Table`, `Float64NDimArray` and `FTableList` also have `main()` self-tests.
- Releases: the version string lives in three places that must be changed together: `version` in `build.xml`, `appVersion` in `resources/appStrings.properties`, and the header and revision history of `README.txt`.

## Architecture

**Two layers.** The GUI in the default package sits on top of a table library in `jahuwaldt.js.tables`. The library has no GUI dependencies.

- **Table model (`Float64Table`, `Float64NDimArray`, `FTableList`):** `Float64Table` is an n-dimensional table (name, independent names, one breakpoint vector per dimension, flat dependent data, notes, free-form metadata). `lookupValue(...)` does recursive linear interpolation and extrapolates linearly outside the breakpoints. `FTableList` is the list of tables in one file plus file-level notes. These classes are built on JScience and Javolution (`Float64Vector`, `Integer64`, `Text`, `FastTable`, `ObjectFactory`), so instances come from `valueOf(...)`/`newInstance()` and are recycled, and lookups are `synchronized` because they share scratch state.
- **Format readers (`FTableReader` implementations):** each format is a class with `canReadData`, `read` and `write`. They are discovered at runtime from `resources/FTableReader.properties` by `FTReaderFactory`, so **adding a format means writing the class and adding one line to that properties file**. The factory asks each reader about the file: `YES` wins immediately, `MAYBE` readers are collected and the user is asked to choose if there is more than one. Readers may only look ahead within a mark limit on the stream. The "Save As" menu is built from the readers whose `canWriteData()` is true, and the open dialog filter from their extensions.
- **GUI (`TableReader`, `AppGUI`, `MainWindow` and the window classes):** `TableReader` is the entry point and parses the command line. `AppGUI` extends `MDIApplication` (menus, macOS open/quit handlers). `MainWindow` holds a table list and opens `TablePlotWindow` (JFreeChart plot, cross-plots of higher dimensions through `SelectPlotDimsDialog`), `LookupWindow` (sliders) and `TableViewWindow` (grid, copy to clipboard). All UI strings come from `resources/appStrings.properties`; library messages come from `src/jahuwaldt/js/tables/Float64Table.properties`. These are `MessageFormat` strings, so a literal apostrophe must be doubled (`''`).
- **Dependencies:** everything in `lib/` (JScience with the modified JSR-275 jar, JFreeChart/JCommon, JFreeSVG) is merged into the jar. SVG and PNG plot export live in `AbstractPlotWindow`.

## `src/jahuwaldt/**` is a synchronized copy of the shared library

Everything under `src/jahuwaldt/` is a subset of the author's separate library at `/Users/jhuwaldt/Programming/Java/jahuwaldt-java-lib` (a git repository; its `CLAUDE.md` has the details). The project and library copies are meant to be identical. Fix bugs in the library and copy the file here (the `synch-java-lib` skill does this; it assumes a `java/src` layout, so use `src/jahuwaldt` instead), never edit only one side. The library's `NASAReader` was deliberately removed from this project as obsolete (1.14.0), so don't copy it back; its messages stay in `Float64Table.properties` to keep that file identical to the library's. This project's own code is the default-package files in `src/`.

Version control: this project is a git repository (`main`, GitHub `JHuwaldt/TableReader`, private), converted from Subversion with its full history. Each converted commit's message ends with `SVN-Revision: N`, so an old revision such as "r171" can be found with `git log --grep='SVN-Revision: 171'`, and the release tags (`1.10.0` to `1.13.7c`) mark the old SVN tags. The old SVN repository (`/Users/jhuwaldt/Programming/Repositories/TableReader`) and its working-copy metadata (`../TableReader_svn_archive`) are archived; don't commit there. Don't commit or push unless asked. The shared library (`../jahuwaldt-java-lib`) is a separate git repository.

## Gotchas

- Several readers temporarily call `Locale.setDefault(Locale.US)` while reading and writing, so number formatting is not thread-safe.
- FDA files use fixed-width fields, so FDA round trips are lossy by design. CSV, POST, POST 2 and OTIS round trips are exact.
- Names that a format can't hold are changed when writing: spaces, commas and `=` become `_` in FDA and POST 2, and commas become `_` in CSV. POST refuses tables with more than 3 dimensions. POST 2 refuses sub-tables whose breakpoints differ (a `Float64Table` has one set per dimension).
- OTIS and POST both claim `.dat` files: POST and POST 2 answer `YES` from the file contents, while OTIS answers `MAYBE` from the extension.
- `build.xml` excludes `*/.java` when it probably means `**/*.java`, so source files are included in the jar. This is harmless.
