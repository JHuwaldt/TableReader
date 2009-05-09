/*
*   POSTTableReader -- A class that can read and write POST table (*.dat) multi-table files.
*
*   Copyright (C) 2008-2009 by Joseph A. Huwaldt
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
**/
package jahuwaldt.js.tables;

import java.io.*;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Date;
import java.text.DateFormat;

import javolution.text.Text;
import javolution.text.TypeFormat;
import javolution.text.TextBuilder;
import javolution.util.FastTable;

import org.jscience.mathematics.number.Float64;
import org.jscience.mathematics.number.Integer64;
import org.jscience.mathematics.vector.Float64Vector;

import jahuwaldt.js.util.TextTokenizer;


/**
*  A class that provides methods for reading
*  or writing a POST table (*.dat) formatted multi-table file.
*  These files are used by the POST trajectory simulation system to
*  store aerodynamic and propulsion data among other things.  See
*  POST documentation for more information.
*
*  <p>  Modified by:  Joseph A. Huwaldt    </p>
*
*  @author    Joseph A. Huwaldt    Date:  December 8, 2008
*  @version   March 26, 2008
**/
public class POSTTableReader implements FTableReader {

	//  The preferred file extension for files of this reader's type.
	public static final String kExtension = "dat";

	//  A brief description of the format read by this reader.
	public static final String kDescription = "POST Table";

	//	The characters used to indicate that a line is commented out.
	private static final String COMMENT1 = "c";
	private static final String COMMENT2 = "/";
	
	private static final String DELIMITER = ",";
	private static final Text SPACE = Text.intern(" ");
	private static final Text TABCODE = Text.intern("$tab");
	
	private static final String kParseErrMsg = "Error parsing POST table file on line #";

	/**
	*  Returns a string representation of the object.  This will return a brief
	*  description of the format read by this reader.
	**/
	public String toString() {
		return kDescription;
	}
	
	/**
	*  Returns the preferred file extension (not including the ".") for files of
	*  this reader's type.
	**/
	public String getExtension() {
		return kExtension;
	}
	
	/**
	*  Method that determines if this reader can read data from the specified input stream.
	*  Will return FTableReader.YES if the stream is recognized as an POST table file.
	*
	*  @param  name   The name of the file.
	*  @param  input  An input stream containing the data to be read.  Any methods that
	*                 read from this stream must first set a mark and then reset back to
	*                 that mark before the method returns (even if it returns with an
	*                 exception).
	*  @return FTableReader.NO if the file is not recognized at all or FTableReader.YES if the
	*          file appears to contain POST tables.
	**/
	public int canReadData(String name, BufferedInputStream input) throws IOException {
		
		//	Mark the current position in the input stream so that we can return to it.
		input.mark(10240);	//	10KB buffer
		
		try {
			//	Create a buffer to hold the data read in from the file.
			byte[] buffer = new byte[10238];
			
			//	Read in up to 10k worth of data.
			int byteCount = input.read(buffer, 0, 10238);
			if (byteCount < 0)	return NO;
			
			//	Turn the buffer into a (potentially 10k long) string.
			String str = new String(buffer, 0, byteCount);
			
			//	Convert the string into a line number reader.
			LineNumberReader reader = new LineNumberReader(new StringReader(str));
		
			//	Look for the "[pl ]$tab" sequence.
			String aLine = reader.readLine();
			while(aLine != null) {
				if ( aLine.length() > 4) {
					aLine = aLine.substring(1).trim();
					if (aLine.startsWith("$")) {
						if ( aLine.toLowerCase().equals("$tab") )
							break;
					}
				}
				aLine = reader.readLine();
			}
		
			if (aLine == null)
				return NO;
			
		} finally {
			input.reset();
		}
			
		return YES;
	}
	
	/**
	*  Returns true.  This class can write data to an POST table file.
	**/
	public boolean canWriteData() {
		return true;
	}
	
	/**
	* Compares this object with the specified object for order based on the
	* <code>toString().compareTo(o.toString())</code> method. Returns a negative integer,
	* zero, or a positive integer as this object is less than, equal to, or
	* greater than the specified object.
	**/
	public int compareTo(Object o) {
		return this.toString().compareTo(o.toString());
	}
	
	/**
	*  Method that reads in POST table formatted data
	*  from the specified input stream and returns that data as an
	*  {@link FTableList} object.
	*
	*  @param  input  An input stream containing the POST table formatted data.
	*  @return An {@link FTableList} object that contains the data read
	*          in from the specified stream.
	*  @throws IOException If there is a problem reading the specified stream.
	**/
	public FTableList read(InputStream input) throws IOException {
		
		// Create a reader to translate the input stream.
		LineNumberReader reader = new LineNumberReader( new InputStreamReader( input ) );
		
		FTableList db = readStream( reader );
		
		return db;
	}

	/**
	*  Method for writing out all the data stored in the specified
	*  list of {@link Float64Table} objects to the specified output
	*  stream in POST table format.
	*
	*  @param   output  The output stream to which the data is to be written.
	*  @param   tables  The list of <code>Float64Table</code> objects to be written out.
	*  @throws IOException If there is a problem writing to the specified stream.
	**/
	public void write( OutputStream output, FTableList tables ) throws IOException {
		if (tables == null || tables.size() < 1)	return;
		
		// Get a reference to the output stream.
		BufferedWriter writer = new BufferedWriter( new OutputStreamWriter( output ) );
		
		//	Write out the comments.
		writeFileComments(writer, tables);
		
		//	Write out the list of tables.
		for (Float64Table table : tables) {
			List<Text> notes = table.getAllNotes();
			for ( Text note : notes ) {
				writer.write( "c " );
				note.println(writer);
			}
			writer.write(" $");		writer.newLine();
			writer.write("p$tab");	writer.newLine();
			writeTable(writer, table);
		}
		
		//	Flush the output.
		writer.flush();
	}

	/**
	*  Read in a POST table formatted multi-table stream and create
	*  a new table database with the data.
	*
	*  @param  in  A file reader that reads in the characters from the file.
	*  @return A table database containing the tables read in from the file.
	**/
	private static FTableList readStream( LineNumberReader in ) throws IOException {
		
		// Create an empty table database.
		FTableList db = FTableList.newInstance();
		
		try {
			//	Look for the "[pl ]$tab" sequence.
			Text text = null;
			String aLine = in.readLine();
			while(aLine != null) {
				text = Text.valueOf(aLine);
				if ( text.length() > 4 && text.subtext(1).trim().equals(TABCODE) )
					break;
				aLine = in.readLine();
			}
			if (aLine == null)
				throw new IOException("Could not find a \"$tab\" namelist.");
			
			TextTokenizer tokenizer = TextTokenizer.newInstance();
			
			while (aLine != null) {
				//	Read in any comments.
				FastTable<Text> noteList = FastTable.newInstance();
				aLine = readComments(in, noteList);
				if (aLine == null)
					throw new IOException( kEOFErrMsg + in.getLineNumber() + ".");
				if (noteList.size() > 0)
					db.addAllNotes(noteList);
				FastTable.recycle(noteList);
				
				//	Parse the table definition line.
				tokenizer.setText(Text.valueOf(aLine).trim());
				tokenizer.setDelimiters(DELIMITER);
				
				//	Get the table name.
				Text token = tokenizer.nextToken().trim();
				if (!token.startsWith("table") || token.indexOf("=") < 0)
					throw new IOException("Could not find the table name on line #" + in.getLineNumber() + ".");
				Text tblName = parseQuotedText(token, "\'");
				if (tblName == null || tblName.length() == 0)
					throw new IOException("Could not parse the table name on line #" + in.getLineNumber() + ".");
				
				//	Get the number of dimensions.
				token = tokenizer.nextToken().trim();
				int numDim = TypeFormat.parseInt(token);
				
				if (numDim < 0 || numDim > 3)
					throw new IOException("Number of breakpoints on line #" + in.getLineNumber() + " must be 1, 2 or 3.");
				
				if (numDim > 0) {
					//	Get the independent variable names.
					FastTable<Text> indepNames = FastTable.newInstance();
					for (int i=0; i < numDim; ++i) {
						token = tokenizer.nextToken();
						Text varName = parseQuotedText(token, "\'");
						if (varName == null || varName.length() == 0)
							throw new IOException("Could not parse a table independent variable name on line #" + in.getLineNumber() + ".");
						indepNames.add(varName);
					}
					
					//	Get the number of breakpoints in each dimension.
					int[] numBP = new int[numDim];
					for (int i=0; i < numDim; ++i) {
						token = tokenizer.nextToken().trim();
						int num = TypeFormat.parseInt(token);
						if (num < 1)	throw new IOException("Invalid number of breakpoints found on line #" + in.getLineNumber() + ".");
						numBP[i] = num;
					}
					
					//	Dump the rest of this string.
					tokenizer.restOfText();
					
					//	Read in the table based on the number of dimensions.
					switch (numDim) {
						case 1:	db.add(read1DTable(in, tokenizer, tblName, indepNames.get(0), numBP[0]));	break;
						case 2: db.add(read2DTable(in, tokenizer, tblName, indepNames, numBP));		break;
						case 3: db.add(read3DTable(in, tokenizer, tblName, indepNames, numBP));		break;
					}
				
					FastTable.recycle(indepNames);
					
				} else
					System.out.println("Warning: table \"" + tblName + "\" has dimension = 0.");
				
				//	Look for the next table (if there is one).
				aLine = in.readLine();
				while(aLine != null) {
					text = Text.valueOf(aLine);
					if ( text.length() >= 5 && text.subtext(1).trim().equals(TABCODE) )
						break;
					aLine = in.readLine();
				}
				
			}	//	end while (aLine != null)
			
			TextTokenizer.recycle(tokenizer);
			
		} catch( NoSuchElementException e) {
			e.printStackTrace();
			throw new IOException( kParseErrMsg + in.getLineNumber() + "." );
		} catch( NumberFormatException e ) {
			e.printStackTrace();
			throw new IOException( kParseErrMsg + in.getLineNumber() + "." );
		}
		
        return db;
	}
	
	
	/**
	*  Method that reads in and returns a 1D table from the input stream.
	*
	*  @param  reader  A file reader that reads in the characters from the file.
	*  @return A table containing the 1D table data read in from the file.
	**/
	private static Float64Table read1DTable(LineNumberReader reader, TextTokenizer tokenizer, Text tblName, Text indepName, int numBP)
												throws IOException, NumberFormatException, NoSuchElementException {
		
		//	Create an independent and dependent variable array.
		FastTable<Float64> indepArr = FastTable.newInstance();
		FastTable<Float64> depArray = FastTable.newInstance();
		
		//	Begin reading in data by looping over the breakpoints.
		for (int i=0; i < numBP; ++i) {
			//	Get a tokenizer that has some data.
			tokenizer = getTokenizer(reader, tokenizer);
			
			//	Get the independent variable value.
			Text token = tokenizer.nextToken().trim();
			Float64 value = Float64.valueOf(TypeFormat.parseDouble( token ));
			indepArr.add(value);
			
			//	Get a tokenizer that has some data.
			tokenizer = getTokenizer(reader, tokenizer);
			
			//	Get the dependent value.
			token = tokenizer.nextToken().trim();
			value = Float64.valueOf(TypeFormat.parseDouble( token ));
			depArray.add(value);
		}
		
		Float64Table table = Float64Table.valueOf(tblName, indepName,
					Float64Vector.valueOf(indepArr), Float64Vector.valueOf(depArray));
		
		//	Clean up before leaving.
		FastTable.recycle(indepArr);
		FastTable.recycle(depArray);
		
		return table;
	}
	
	
	/**
	*  Method that reads in and returns a 2D table from the input stream.
	*
	*  @param  reader  A file reader that reads in the characters from the file.
	*  @return A table containing the 2D table data read in from the file.
	**/
	private static Float64Table read2DTable(LineNumberReader reader, TextTokenizer tokenizer, Text tblName, List<Text> indepNames, int[] numBP)
												throws IOException, NumberFormatException, NoSuchElementException {
		
		//	Reverse the independent variables.
		int tmp = numBP[0];
		numBP[0] = numBP[1];
		numBP[1] = tmp;
		Text tmpStr = indepNames.get(0);
		indepNames.set(0, indepNames.get(1));
		indepNames.set(1,tmpStr);
		
		//	Create a dependent variable array.
		FastTable<Float64Vector> depArray = FastTable.newInstance();
		
		//	Create the independent variable arrays.
		FastTable<Float64> indepArr1 = FastTable.newInstance();
		FastTable<Float64> indepArr2 = FastTable.newInstance();
		
		//	Begin reading in data by looping over the breakpoints.
		for (int i=0; i < numBP[0]; ++i) {
		
			//	Get a tokenizer that has some data.
			tokenizer = getTokenizer(reader, tokenizer);
			
			//	Get the independent value.
			Text token = tokenizer.nextToken().trim();
			Float64 value = Float64.valueOf(TypeFormat.parseDouble( token ));
			indepArr1.add(value);
			
			FastTable<Float64> row = FastTable.newInstance();
			for (int j=0; j < numBP[1]; ++j) {
			
				//	Get a tokenizer that has some data.
				tokenizer = getTokenizer(reader, tokenizer);
				
				//	Get the independent variable value.
				token = tokenizer.nextToken().trim();
				value = Float64.valueOf(TypeFormat.parseDouble( token ));
				if (i == 0)
					indepArr2.add(value);
				else
					if (!indepArr2.get(j).equals(value))
						throw new IOException("Inconnsistant independent variable values on line #" + reader.getLineNumber() + ".");
				
				//	Get a tokenizer that has some data.
				tokenizer = getTokenizer(reader, tokenizer);
				
				//	Get the dependent value.
				token = tokenizer.nextToken().trim();
				value = Float64.valueOf(TypeFormat.parseDouble( token ));
				row.add(value);
			}
			depArray.add(Float64Vector.valueOf(row));
			FastTable.recycle(row);
		}
		
		//	Create the table.
		Float64Table table = Float64Table.valueOf(tblName, indepNames,
					Float64Vector.valueOf(indepArr1), Float64Vector.valueOf(indepArr2), depArray);
		
		//	Clean up before leaving.
		FastTable.recycle(indepArr1);
		FastTable.recycle(indepArr2);
		FastTable.recycle(depArray);
		
		return table;
	}
	
	/**
	*  Method that reads in and returns a 3D table from the input stream.
	*
	*  @param  reader  A file reader that reads in the characters from the file.
	*  @return A table containing the 3D table data read in from the file.
	**/
	private static Float64Table read3DTable(LineNumberReader reader, TextTokenizer tokenizer, Text tblName, List<Text> indepNames, int[] numBP)
												throws IOException, NumberFormatException, NoSuchElementException {
		
		//	Reverse the independent variables.
		int tmp = numBP[0];
		numBP[0] = numBP[2];
		numBP[2] = tmp;
		Text tmpStr = indepNames.get(0);
		indepNames.set(0, indepNames.get(2));
		indepNames.set(2, tmpStr);
		
		//	Create a dependent variable array.
		FastTable<List<Float64Vector>> depArray = FastTable.newInstance();
		for (int i=0; i < numBP[0]; ++i) {
			FastTable<Float64Vector> col = FastTable.newInstance();
			depArray.add(col);
		}		
		//	Create the independent variable arrays.
		FastTable<Float64> indepArr1 = FastTable.newInstance();
		FastTable<Float64> indepArr2 = FastTable.newInstance();
		FastTable<Float64> indepArr3 = FastTable.newInstance();
		
		//	Begin reading in data by looping over the breakpoints.
		for (int i=0; i < numBP[0]; ++i) {
		
			//	Get a tokenizer that has some data.
			tokenizer = getTokenizer(reader, tokenizer);
			
			//	Get the independent value.
			Text token = tokenizer.nextToken().trim();
			Float64 value = Float64.valueOf(TypeFormat.parseDouble( token ));
			indepArr1.add(value);
			
			for (int j=0; j < numBP[1]; ++j) {
			
				//	Get a tokenizer that has some data.
				tokenizer = getTokenizer(reader, tokenizer);
				
				//	Get the independent variable value.
				token = tokenizer.nextToken().trim();
				value = Float64.valueOf(TypeFormat.parseDouble( token ));
				if (i == 0)
					indepArr2.add(value);
				else
					if (!indepArr2.get(j).equals(value))
						throw new IOException("Inconnsistant independent variable values on line #" + reader.getLineNumber() + ".");
				
				FastTable<Float64> rank = FastTable.newInstance();
				for (int k=0; k < numBP[1]; ++k) {
				
					//	Get a tokenizer that has some data.
					tokenizer = getTokenizer(reader, tokenizer);
					
					//	Get the independent variable value.
					token = tokenizer.nextToken().trim();
					value = Float64.valueOf(TypeFormat.parseDouble( token ));
					if (j == 0)
						indepArr3.add(value);
					else
						if (!indepArr3.get(k).equals(value))
							throw new IOException("Inconnsistant independent variable values on line #" + reader.getLineNumber() + ".");
					
					//	Get a tokenizer that has some data.
					tokenizer = getTokenizer(reader, tokenizer);
					
					//	Get the dependent value.
					token = tokenizer.nextToken().trim();
					value = Float64.valueOf(TypeFormat.parseDouble( token ));
					rank.add(value);
				}
				depArray.get(j).add(Float64Vector.valueOf(rank));
				FastTable.recycle(rank);
			}
		}
		
		//	Create the table.
		Float64Table table = Float64Table.valueOf(tblName, indepNames, Float64Vector.valueOf(indepArr1),
					Float64Vector.valueOf(indepArr2), Float64Vector.valueOf(indepArr3), depArray);
		
		//	Clean up before leaving.
		FastTable.recycle(indepArr1);
		FastTable.recycle(indepArr2);
		FastTable.recycle(indepArr3);
		FastTable.recycle(depArray);
		
		return table;
	}
	
	
	/**
	*  Return a reference to a tokenizer that has at least one token in it.
	*  This is used when data may stretch across many lines or all be on one.
	**/
	private static TextTokenizer getTokenizer(LineNumberReader reader, TextTokenizer existing)
					throws IOException {
		
		while (existing == null || !existing.hasMoreTokens()) {
			Text aLine = readLineNoComments(reader);
			if (aLine == null)	throw new IOException( kEOFErrMsg + reader.getLineNumber() + ".");
			existing.setText(aLine);
		}
		
		return existing;
	}
	
	
	/**
	*  Method that reads in any table comments and places them in the specified list.
	*  Returns the 1st non-comment line read.
	**/
	private static String readComments(LineNumberReader reader, List<Text> noteList) throws IOException {
		
		String aLine = reader.readLine();
		while (aLine != null && (aLine.startsWith(COMMENT1) || aLine.startsWith(COMMENT2)) ) {
			Text note = Text.valueOf(aLine).subtext(1).trim();
			noteList.add(note);
			aLine = reader.readLine();
		}
		
		return aLine;
	}
	

	/**
	*  Reads a line of text from the supplied file reader stripping out any
	*  lines that are commented out.
	**/
	private static Text readLineNoComments(LineNumberReader reader) throws IOException {
	
		String aLine = reader.readLine();
		while (aLine != null && (aLine.startsWith(COMMENT1) || aLine.startsWith(COMMENT2)) )
			aLine = reader.readLine();
		
		//	Strip off anything after the "/" comment character.
		Text text = Text.valueOf(aLine);
		int indx = text.indexOf("/");
		if (indx >= 0)
			text = text.subtext(0,indx);
		
		return text;
	}
	
	
	/**
	*  Method that parses out quoted text from a string of text and returns whatever is between the quotes.
	*
	*  @param input     The text containing a quote.
	*  @param quoteChar The character that delimits the quote.
	*  @return All the text between the 1st and last occurance of quoteChar in the input Text.
	**/
	private static Text parseQuotedText(Text input, CharSequence quoteChar) {
		int idx1 = input.indexOf(quoteChar,0) + 1;
		int idx2 = input.lastIndexOf(quoteChar);
		return input.subtext(idx1,idx2);
	}
	
	
	/**
	*  Write out the file level comments to the specified writer.
	**/
	private static void writeFileComments(BufferedWriter output, FTableList tables) throws IOException {
		List<Text> notes = tables.getAllNotes();
		for ( Text note : notes ) {
			output.write( "c " );
			note.println(output);
		}

		//	Write out some generic table comments.
		output.write("c Date and time written: ");
		output.write(  DateFormat.getDateTimeInstance().format( new Date() ) );
		output.newLine();
		output.write("c");
		output.newLine();
	}
	
	/**
	* Write out a single table to a POST formatted output stream.
	* This method assumes that the "p$tab" line has already been output.
	*
	*  @param  output  Reference to a BufferedWriter to write the specified table to.
	*  @param  table   The table to be written out.
	**/
	private static void writeTable(BufferedWriter output, Float64Table table) throws IOException {
		
		//	Write out the table description.
		output.write(" table = '");
		Text.valueOf(table.getName()).print(output);
		output.write("', ");
		
		int numDim = table.getDimensions();
		TypeFormat.format(numDim, output);
		output.write(", ");
		for (int i=numDim-1; i >= 0; --i) {
			Text varName = table.getIndepName(i);
			output.write("'");
			varName.print(output);
			output.write("', ");
		}
		
		for (int i=numDim-1; i >= 0; --i) {
			int numBP = table.getNumBreakpoints(i);
			TypeFormat.format(numBP, output);
			output.write(", ");
		}
		
		output.write("8*1,");
		output.newLine();
		
		//	Write out the table based on the number of dimensions.
		switch (numDim) {
			case 1:	write1DTable(output, table);	break;
			case 2: write2DTable(output, table);	break;
			case 3: write3DTable(output, table);	break;
		}
		
	}
	
	/**
	*  Write a 1D table to a POST table formatted output stream.
	*
	*  @param  output  Reference to a BufferedWriter to write the specified table to.
	*  @param  table   The table to be written out.
	**/
	private static void write1DTable(BufferedWriter output, Float64Table table) throws IOException {
		
		//	Get the breakpoints.
		Float64Vector indepArr = table.getBreakpoints(0);
		
		//	Loop over all the data and write them out.
		int numIndep = indepArr.getDimension();
		for (int i=0; i < numIndep; ++i) {
			output.write("          ");
			formatNumber(8, indepArr.getValue(i)).print(output);
			output.write(",  ");
			formatNumber(16, table.getValue(i)).print(output);
			output.write(",");
			output.newLine();
		}
		
	}
	
	/**
	*  Write a 2D table to a POST table formatted output stream.
	*
	*  @param  output  Reference to a BufferedWriter to write the specified table to.
	*  @param  table   The table to be written out.
	**/
	private static void write2DTable(BufferedWriter output, Float64Table table) throws IOException {
		
		//	Get the breakpoints.
		Float64Vector indepArr1 = table.getBreakpoints(0);
		Float64Vector indepArr2 = table.getBreakpoints(1);
		
		//	Loop over all the 1st independent variable.
		FastTable<Integer64> pos = FastTable.newInstance();
		pos.add(Integer64.ZERO);	pos.add(Integer64.ZERO);
		int numIndep1 = indepArr1.getDimension();
		int numIndep2 = indepArr2.getDimension();
		for (int i=0; i < numIndep1; ++i) {
			pos.set(0, Integer64.valueOf(i));		//	pos[0] = i;
			
			//	Output this independent
			output.write("      ");
			formatNumber(8, indepArr1.getValue(i)).print(output);
			output.write(",");
			output.newLine();
			
			//	Loop over the 2nd independent variable.
			for (int j=0; j < numIndep2; ++j) {
				pos.set(1, Integer64.valueOf(j));	//	pos[1] = j;
				
				output.write("          ");
				formatNumber(8, indepArr2.getValue(j)).print(output);
				output.write(",  ");
				formatNumber(16, table.getValue(pos)).print(output);
				output.write(",");
				output.newLine();
			}
		}
		FastTable.recycle(pos);
	}
	
	/**
	*  Write a 3D table to a POST table formatted output stream.
	*
	*  @param  output  Reference to a BufferedWriter to write the specified table to.
	*  @param  table   The table to be written out.
	**/
	private static void write3DTable(BufferedWriter output, Float64Table table) throws IOException {
		
		//	Get the breakpoints.
		Float64Vector indepArr1 = table.getBreakpoints(0);
		Float64Vector indepArr2 = table.getBreakpoints(1);
		Float64Vector indepArr3 = table.getBreakpoints(2);
		
		//	Loop over all the 1st independent variable.
		FastTable<Integer64> pos = FastTable.newInstance();
		for (int i=0; i < 3; ++i)	pos.add(Integer64.ZERO);
		int numIndep1 = indepArr1.getDimension();
		int numIndep2 = indepArr2.getDimension();
		int numIndep3 = indepArr3.getDimension();
		for (int i=0; i < numIndep1; ++i) {
			pos.set(0, Integer64.valueOf(i));		//	pos[0] = i;
			
			//	Output this independent
			output.write("      ");
			formatNumber(8, indepArr1.getValue(i)).print(output);
			output.write(",");
			output.newLine();
			
			//	Loop over the 2nd independent variable.
			for (int j=0; j < numIndep2; ++j) {
				pos.set(1, Integer64.valueOf(j));	//	pos[1] = j;
				
				//	Output this independent
				output.write("      ");
				formatNumber(8, indepArr2.getValue(j)).print(output);
				output.write(",");
				output.newLine();
				
				//	Loop over the 3rd independent variable.
				for (int k=0; k < numIndep3; ++k) {
					pos.set(2, Integer64.valueOf(k));	//	pos[2] = k;
					
					output.write("          ");
					formatNumber(8, indepArr3.getValue(k)).print(output);
					output.write(",  ");
					formatNumber(16, table.getValue(pos)).print(output);
					output.write(",");
					output.newLine();
				}
			}
		}
		FastTable.recycle(pos);
	}
	
	
	/**
	*  Format a number for output to a table file.
	*  This method formats the given number using the a TextBuilder
	*  It then adds spaces to the start of the formatted number
	*  until the string reaches the specified length.
	*
	*  @param  size   The overall length of the formatted number including
	*                 the decimal point, minus sign, "E" notation, etc.
	*  @param  number The number to be formatted.
	**/
	private static Text formatNumber( int size, double number ) throws IOException {
	
		TextBuilder buffer = TextBuilder.newInstance();
		TypeFormat.format(number, size, false, false, buffer);
		int length = buffer.length();
		while (length < size) {
			buffer.insert(0, SPACE);
			++length;
		}
		Text text = buffer.toText();
		TextBuilder.recycle(buffer);
		
		return text;
	}

}


