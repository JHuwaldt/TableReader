/*
 *   DynTableReader -- A class that can read and write OTIS table (*.itd or *.dat) multi-table files.
 *
 *   Copyright (C) 2011-2016, by Joseph A. Huwaldt.
 *   All rights reserved.
 *   
 *   This library is free software; you can redistribute it and/or
 *   modify it under the terms of the GNU Lesser General Public
 *   License as published by the Free Software Foundation; either
 *   version 2 of the License, or (at your option) any later version.
 *   
 *   This library is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *   Library General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public License
 *  along with this program; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 *  Or visit:  http://www.gnu.org/licenses/lgpl.html
 */
package jahuwaldt.js.tables;

import static jahuwaldt.js.tables.FTableReader.RESOURCES;
import jahuwaldt.js.util.TextTokenizer;
import java.io.*;
import java.text.DateFormat;
import static java.text.MessageFormat.format;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import static java.util.Objects.requireNonNull;
import javolution.text.Text;
import javolution.text.TypeFormat;
import javolution.util.FastTable;
import org.jscience.mathematics.number.Float64;
import org.jscience.mathematics.number.Integer64;
import org.jscience.mathematics.vector.Float64Vector;

/**
 * A class that provides methods for reading or writing a Dynetics table (*.dat) formatted
 * multi-table file.
 * 
 * <p> Modified by: Joseph A. Huwaldt </p>
 * 
 * @author Joseph A. Huwaldt, Date: August 22, 2011
 * @version August 30, 2016
 */
public class DynTableReader implements FTableReader {

    //  The preferred file extension for files of this reader's type.
    private static final String EXTENSION = "dat";
    
    //  The delimiters used when parsing the file.
    private static final String DELIMITERS = "\t ";
    private static final String TAB = "  ";  //  Use two spaces as the output delimiter

    /**
     * Returns a string representation of the object. This will return a brief description
     * of the format read by this reader.
     */
    @Override
    public String toString() {
        return RESOURCES.getString("dynDescription");
    }

    /**
     * Returns the preferred file extension (not including the ".") for files of this
     * reader's type.
     *
     * @return The file extension "dat".
     */
    @Override
    public String getExtension() {
        return EXTENSION;
    }

    /**
     * Method that determines if this reader can read data from the specified input
     * stream. Will return FTableReader.YES if the stream is recognized as an OTIS table
     * file.
     *
     * @param name  The name of the file.
     * @param input An input stream containing the data to be read. Any methods that read
     *              from this stream must first set a mark and then reset back to that
     *              mark before the method returns (even if it returns with an exception).
     * @return FTableReader.NO if the file is not recognized at all or FTableReader.MAYBE
     *         if the file might be a Dynetics Table file.
     */
    @Override
    public int canReadData(String name, BufferedInputStream input) throws IOException {
        requireNonNull(input);
        BufferedReader in = new BufferedReader(new InputStreamReader(input));

        //  Dynetics Table files are required to be in ASCII with U.S. style number formatting.
        //  Get the default locale and save it.  Then change the default locale to US.
        Locale defLocale = Locale.getDefault();
        Locale.setDefault(Locale.US);

        TextTokenizer tokenizer = null;
        try {
            //  Read in the 1st 11 lines to see if there is any data.
            in.mark(10240);
            String aLine = null;
            for (int i = 0; i < 11; ++i) {
                aLine = in.readLine();
                if (aLine == null)
                    return NO;
            }

            //  The 11th line should start with text.
            tokenizer = TextTokenizer.newInstance();
            tokenizer.setDelimiters(DELIMITERS);
            tokenizer.setText(aLine);
            try {
                for (Text token : tokenizer) {
                    token = token.trim();
                    Float64.valueOf(token);
                }
                //  This is bad.  We got all numbers.
                return NO;
            } catch (NumberFormatException e) {
                //  This is good, we did not get a number.
            }

            //  The 12th line should start with a number.
            aLine = in.readLine();
            if (aLine == null)
                return NO;
            tokenizer.setText(aLine);
            try {
                for (Text token : tokenizer) {
                    token = token.trim();
                    Float64.valueOf(token);
                }
                //  This is good.  We got all numbers.
                return MAYBE;
            } catch (NumberFormatException e) {
                //  This is bad, we did not get a number.
                return NO;
            }

        } finally {
            in.reset();
            input.reset();
            if (tokenizer != null)
                TextTokenizer.recycle(tokenizer);
            
            //  Restore the default locale.
            Locale.setDefault(defLocale);
        }
    }

    /**
     * Returns false. This class can write data to an Dynetics table file.
     */
    @Override
    public boolean canWriteData() {
        return true;
    }

    /**
     * Compares this object with the specified object for order based on the
     * <code>toString().compareTo(o.toString())</code> method. Returns a negative integer,
     * zero, or a positive integer as this object is less than, equal to, or greater than
     * the specified object.
     */
    @Override
    public int compareTo(FTableReader o) {
        return this.toString().compareTo(o.toString());
    }

    /**
     * Method that reads in Dynetics table formatted data from the specified input stream
     * and returns that data as an {@link FTableList} object.
     *
     * @param input An input stream containing the Dynetics table formatted data.
     * @return An {@link FTableList} object that contains the data read in from the
     *         specified stream.
     * @throws IOException If there is a problem reading the specified stream.
     */
    @Override
    public FTableList read(InputStream input) throws IOException {
        requireNonNull(input);
        
        //  Dynetics Table files are required to be in ASCII with U.S. style number formatting.
        //  Get the default locale and save it.  Then change the default locale to US.
        Locale defLocale = Locale.getDefault();
        Locale.setDefault(Locale.US);

        // Create a reader to translate the input stream.
        try {
            LineNumberReader reader = new LineNumberReader(new InputStreamReader(input));

            FTableList db = readStream(reader);

            return db;

        } finally {
            //  Restore the default locale.
            Locale.setDefault(defLocale);
        }
    }

    /**
     * Method for writing out all the data stored in the specified list of
     * {@link Float64Table} objects to the specified output stream in Dynetics table
     * format.
     *
     * @param output The output stream to which the data is to be written.
     * @param tables The list of Float64Table objects to be written out.
     * @throws IOException Always thrown as writing of this format is not yet supported.
     */
    @Override
    public void write(OutputStream output, FTableList tables) throws IOException {
        requireNonNull(output);
        if (tables.isEmpty())
            return;

        //  Dynetics Table files are required to be in ASCII with U.S. style number formatting.
        //  Get the default locale and save it.  Then change the default locale to US.
        Locale defLocale = Locale.getDefault();
        Locale.setDefault(Locale.US);

        // Get a reference to the output stream.
        try {
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(output));
 
            //  Write out the comments.
            writeFileComments(writer, tables);

            //  Write out the list of tables.
            for (Float64Table table : tables)
                writeTable(writer, table);

            //  Flush the output.
            writer.flush();

        } finally {
            //  Restore the default locale.
            Locale.setDefault(defLocale);
        }
    }

    /**
     * Read in a Dynetics table formatted multi-table stream and create a new table
     * database with the new files.
     *
     * @param in A reader that reads in the characters from the input stream.
     * @return A table database containing the tables read in from the stream.
     */
    private static FTableList readStream(LineNumberReader in) throws IOException {

        // Create an empty table database.
        FTableList db = FTableList.newInstance();

        //  Read in the 1st 10 lines to get to the 1st table keeping any comments.
        FastTable<Text> comments = FastTable.newInstance();
        String aLine;
        for (int i = 0; i < 10; ++i) {
            aLine = in.readLine();
            if (aLine == null)
                throw new IOException(format(RESOURCES.getString("EOFErrMsg"), in.getLineNumber()));
            aLine = aLine.trim();
            if (!aLine.equals(""))
                comments.add(Text.valueOf(aLine));
        }

        //  Create and setup the tokenizer.
        TextTokenizer tokenizer = TextTokenizer.newInstance();
        tokenizer.setDelimiters(DELIMITERS);

        try {
            //  Read in the 1st table.
            Text tLine = readLine(in);
            while (tLine != null) {
                //  The 1st line contains the table descriptor name.
                Text tblName = tLine.trim();

                //  Read in the number of breakpoints in each dimension.
                tLine = readLine(in);
                if (tLine == null)
                    throw new IOException(format(RESOURCES.getString("EOFErrMsg"), in.getLineNumber()));
                tokenizer.setText(tLine);
                FastTable<Integer64> elemPerDim = FastTable.newInstance();
                for (Text token : tokenizer) {
                    int numBP = TypeFormat.parseInt(token.trim());
                    elemPerDim.add(Integer64.valueOf(numBP));
                }

                //  Now we know the number of dimensions.
                int numDims = elemPerDim.size();
                if (numDims < 1)
                    throw new IOException(format(RESOURCES.getString("dynAtLeast1IndepMsg"), tblName));

                //  Loop over each dimension and read in the variable name and breakpoints.
                FastTable<Text> indepNames = FastTable.newInstance();
                FastTable<Float64Vector> breakpoints = FastTable.newInstance();
                for (int dim = 0; dim < numDims; ++dim) {
                    //  Read in the table name.
                    tLine = readLine(in);
                    if (tLine == null)
                        throw new IOException(format(RESOURCES.getString("EOFErrMsg"), in.getLineNumber()));
                    indepNames.add(tLine.trim());

                    //  Read in the breakpoints.
                    tLine = readLine(in);
                    if (tLine == null)
                        throw new IOException(format(RESOURCES.getString("EOFErrMsg"), in.getLineNumber()));
                    tokenizer.setText(tLine);
                    FastTable<Float64> dimBreakpoints = FastTable.newInstance();
                    int numElem = elemPerDim.get(dim).intValue();
                    int count = 0;
                    for (Text token : tokenizer) {
                        token = token.trim();
                        Float64 value = Float64.valueOf(token);
                        dimBreakpoints.add(value);
                        ++count;
                        if (count == numElem)
                            break;
                    }

                    breakpoints.add(Float64Vector.valueOf(dimBreakpoints));
                    FastTable.recycle(dimBreakpoints);
                }

                //  Read in the table variable name.
                tLine = readLine(in);
                tblName = tLine.trim();

                //  Reverse the independents.
                elemPerDim = (FastTable<Integer64>)reverse(elemPerDim);
                indepNames = (FastTable<Text>)reverse(indepNames);
                breakpoints = (FastTable<Float64Vector>)reverse(breakpoints);

                //  Create an n-dimensional array to hold the dependent data.
                Float64NDimArray depData = Float64NDimArray.newInstance(elemPerDim);
                FastTable.recycle(elemPerDim);

                //  Recursively read in the dependent data.
                FastTable<Integer64> indep = FastTable.newInstance();
                for (int i = 0; i < numDims; ++i)
                    indep.add(Integer64.ZERO);
                rReadData(numDims - 1, in, indep, depData, breakpoints);

                // Create a new floatTable object using this information.
                Float64Table theTable = Float64Table.valueOf(tblName, indepNames, breakpoints, depData);

                //  Recycle the tables.
                FastTable.recycle(indepNames);
                FastTable.recycle(breakpoints);
                FastTable.recycle(indep);
                Float64NDimArray.recycle(depData);

                //  Add this table to the table database.
                db.add(theTable);

                //  Is there more data?
                tLine = readLine(in);
            }

            //  Add any file level notes to the list of tables.
            db.addAllNotes(comments);
            FastTable.recycle(comments);

        } catch (NumberFormatException e) {
            throw new IOException(format(RESOURCES.getString("dynParseErrMsg"), in.getLineNumber()), e);

        } finally {
            TextTokenizer.recycle(tokenizer);
        }

        return db;
    }

    /**
     * Reverse the input list. This recycles the input list, so do not refer to it after
     * calling this. Best just to replace it with the output of this method.
     */
    private static FastTable<?> reverse(FastTable list) {
        FastTable tmp = FastTable.newInstance();
        int size = list.size();
        for (int i = size - 1; i >= 0; --i) {
            Object item = list.get(i);
            tmp.add(item);
        }
        FastTable.recycle(list);
        return tmp;
    }

    /**
     * Recursively read in arrays of dependent data from an Dynetics table formatted
     * stream into the parameter depData.
     *
     * @param dim         The dimension (independent) we are currently looping through.
     *                    Should initially be set to the number of independent variables -
     *                    1.
     * @param in          A file reader that reads in the characters from the file.
     * @param indep       A list of indexes into the data table (independents).
     * @param depData     The dependent data array we are reading into.
     * @param breakpoints The array of breakpoint arrays.
     */
    private static void rReadData(int dim, LineNumberReader in, FastTable<Integer64> indep, Float64NDimArray depData,
            FastTable<Float64Vector> breakpoints)
            throws IOException, NumberFormatException, NoSuchElementException {
        if (dim == 0) {
            // Reached the lowest dimension, indep[] is now ready.
            // Read in an array.
            //for (int i=1; i < indep.size(); ++i)
            //  System.out.println("indep(" + i + ") = " + indep.get(i));
            readDataArray(in, indep, depData, breakpoints.get(dim).getDimension());

        } else {

            // Loop over all the breakpoints in this dimension.
            for (int i = 0; i < breakpoints.get(dim).getDimension(); ++i) {

                // Fill in the required value for indep[] at this dimension.
                indep.set(dim, Integer64.valueOf(i));

                // Go on to the next lower dimension.
                rReadData(dim - 1, in, indep, depData, breakpoints);
            }
        }
    }

    /**
     * Read a single array of dependent values from a Dynetics table file stream. The data
     * read in is stored in the parameter depData.
     *
     * @param in      A file reader that reads in the characters from the file.
     * @param indep   A list of indexes into the data table (independents).
     * @param depData The array of dependent values we are reading into.
     * @param length  The length of most rapidly varying breakpoint array (
     *                breakpoints.get(numDims-1).getDimension() ).
     */
    private static void readDataArray(LineNumberReader in, FastTable<Integer64> indep,
            Float64NDimArray depData, int length)
            throws IOException, NumberFormatException, NoSuchElementException {

        TextTokenizer tokenizer = TextTokenizer.newInstance();
        tokenizer.setDelimiters(DELIMITERS);

        try {
            // Loop over all the breakpoints in the last independent (the array) and read in the array.
            int count = 0;
            while (count < length - 1) {
                Text aLine = readLine(in);
                if (aLine == null)
                    throw new IOException(format(RESOURCES.getString("EOFErrMsg"), in.getLineNumber()));

                tokenizer.setText(aLine);
                for (Text token : tokenizer) {
                    token = token.trim();
                    double value = TypeFormat.parseDouble(token);
                    indep.set(0, Integer64.valueOf(count));     //  indep[0] = count;
                    depData.set(indep, value);
                    ++count;
                    if (count == length)
                        break;
                }
            }

        } catch (ArrayIndexOutOfBoundsException e) {
            throw new IOException(format(RESOURCES.getString("dynUnexpNumElementsMsg"), in.getLineNumber()), e);

        } finally {
            TextTokenizer.recycle(tokenizer);
        }
    }

    /**
     * Reads a line of text from the supplied file reader, skipping any blank lines, and
     * converting it to a Text object.
     */
    private static Text readLine(LineNumberReader reader) throws IOException {

        String aLine = reader.readLine();
        while (aLine != null && aLine.trim().equals(""))
            aLine = reader.readLine();

        return (aLine != null ? Text.valueOf(aLine) : null);
    }

    /**
     * Write out the file level comments to the specified writer.
     */
    private static void writeFileComments(BufferedWriter output, FTableList tables) throws IOException {
        List<Text> notes = tables.getAllNotes();
        int size = notes.size();
        if (size > 10)
            size = 10;
        for (int i = 0; i < size; ++i) {
            Text note = notes.get(i);
            note.println(output);
        }

        if (size == 0) {
            //  Write out some generic table comments.
            output.write("Title line #1");
            output.newLine();
            output.write("Insert title line #2 here.");
            output.newLine();
            output.write("Insert title line #3 here.");
            output.newLine();
            output.newLine();
            output.write("Date and time written: ");
            output.write(DateFormat.getDateTimeInstance().format(new Date()));
            output.newLine();
            output.newLine();
            output.newLine();
            output.newLine();
            output.newLine();
            output.newLine();
            size = 10;
        }

        //  Fill out the rest with blank lines.
        for (int i = size; i < 10; ++i)
            output.newLine();
    }

    /**
     * Write out a single table to a Dynetics table formatted output stream.
     *
     * @param output Reference to a BufferedWriter to write the specified table to.
     * @param table  The table to be written out.
     */
    private static void writeTable(BufferedWriter output, Float64Table table) throws IOException {

        //  Write out the table name.
        Text.valueOf(table.getName()).print(output);
        output.write("_table");
        output.newLine();

        //  Write out the number of break points in each dimension.
        int numDims = table.getDimensions();
        for (int i = numDims - 1; i >= 0; --i) {
            int numBP = table.getNumBreakpoints(i);
            TypeFormat.format(numBP, output);
            output.write(TAB);
        }
        output.newLine();

        //  Write out the independent variables and breakpoints.
        for (int dim = numDims - 1; dim >= 0; --dim) {
            Text varName = table.getIndepName(dim);
            varName.println(output);

            Float64Vector indepArr = table.getBreakpoints(dim);
            int numBP = indepArr.getDimension();
            for (int i = 0; i < numBP; ++i) {
                TypeFormat.format(indepArr.getValue(i), 10, false, false, output);
                output.write(TAB);
            }
            output.newLine();
        }

        //  Write out the table name again.
        Text.valueOf(table.getName()).print(output);
        output.newLine();

        //  Recursively write out the dependent data.
        FastTable<Integer64> indep = FastTable.newInstance();
        for (int i = 0; i < numDims; ++i)
            indep.add(Integer64.ZERO);
        rWriteData(numDims - 1, output, table, indep);

        //  Write out two blank lines.
        output.newLine();
        output.newLine();
    }

    /**
     * Recursively write out arrays of dependent data to a Dynetics table formatted
     * stream.
     *
     * @param dim    The dimension (independent) we are currently looping through. Should
     *               initially be set to the number of independent variables - 1.
     * @param output Reference to a BufferedWriter to write the specified table to.
     * @param table  The table to be written out.
     * @param indep  A list of indexes into the data table (independents).
     */
    private static void rWriteData(int dim, BufferedWriter output, Float64Table table,
            FastTable<Integer64> indep) throws IOException {

        if (dim == 0) {
            // Reached the lowest dimension, indep[] is now ready.
            // Write out an array.
            //for (int i=1; i < indep.size(); ++i)
            //  System.out.println("indep(" + i + ") = " + indep.get(i));
            writeDataArray(output, table, indep);

        } else {

            // Loop over all the breakpoints in this dimension.
            for (int i = 0; i < table.getNumBreakpoints(dim); ++i) {

                // Fill in the required value for indep[] at this dimension.
                indep.set(dim, Integer64.valueOf(i));

                // Go on to the next lower dimension.
                rWriteData(dim - 1, output, table, indep);
            }
        }

    }

    /**
     * Write out a single array of dependent values to a Dynetics table file stream.
     *
     * @param output Reference to a BufferedWriter to write the specified table to.
     * @param table  The table to be written out.
     * @param indep  A list of indexes into the data table (independents).
     */
    private static void writeDataArray(BufferedWriter output, Float64Table table,
            FastTable<Integer64> indep) throws IOException {
        int length = table.getNumBreakpoints(0);
        for (int i = 0; i < length; ++i) {
            indep.set(0, Integer64.valueOf(i));
            TypeFormat.format(table.getValue(indep), 10, false, false, output);
            output.write(TAB);
        }
        output.newLine();
    }

}
