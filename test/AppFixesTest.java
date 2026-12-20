import jahuwaldt.js.tables.FTableList;
import jahuwaldt.js.tables.FTableReader;
import jahuwaldt.js.tables.Float64Table;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.Arrays;
import javax.swing.JTable;
import javax.swing.JTextField;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/**
 * Tests of the GUI classes' data handling (saving, cell editing, the plot dimension dialog).
 * The windows need a display, so these are skipped when there is none.
 */
class AppFixesTest {

    @BeforeAll
    static void startApp() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "needs a display");
        new AppGUI(TableReader.RESBUNDLE);
    }

    private static Object field(Object o, String name) throws Exception {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(o);
            } catch (NoSuchFieldException e) {
                //  Try the super class.
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object call(Object o, String name, Object... args) throws Exception {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == args.length) {
                    m.setAccessible(true);
                    return m.invoke(o, args);
                }
            }
        }
        throw new NoSuchMethodException(name);
    }

    // ---- Item 1: saving must never damage an existing file. ----

    private static FTableReader failingWriter(boolean unchecked) {
        return new FTableReader() {
            @Override public int compareTo(FTableReader o) { return 0; }
            @Override public String getExtension() { return "x"; }
            @Override public int canReadData(String name, java.io.BufferedInputStream input) { return NO; }
            @Override public boolean canWriteData() { return true; }
            @Override public FTableList read(java.io.InputStream input) { return null; }
            @Override public void write(OutputStream out, FTableList tables) throws IOException {
                out.write("partial".getBytes());
                if (unchecked)
                    throw new ArrayIndexOutOfBoundsException(5);
                throw new IOException("disk full");
            }
        };
    }

    @Test
    void failedSaveLeavesExistingFile(@TempDir File dir) throws Exception {
        File f = new File(dir, "keep.x");
        Files.write(f.toPath(), "precious".getBytes());
        FTableList tables = FTableList.valueOf(Float64Table.valueOf("CD", "M", new double[]{1, 2}, new double[]{3, 4}));

        assertThrows(IOException.class, () -> MainWindow.writeFileSafely(failingWriter(false), tables, f));
        assertThrows(IOException.class, () -> MainWindow.writeFileSafely(failingWriter(true), tables, f));

        assertEquals("precious", new String(Files.readAllBytes(f.toPath())));
        assertArrayEquals(new String[]{"keep.x"}, dir.list(), "no temporary file should be left behind");
    }

    @Test
    void successfulSaveReplacesFile(@TempDir File dir) throws Exception {
        File f = new File(dir, "out.csv");
        Files.write(f.toPath(), "old".getBytes());
        FTableList tables = FTableList.valueOf(Float64Table.valueOf("CD", "M", new double[]{1, 2}, new double[]{3, 4}));
        MainWindow.writeFileSafely(ReaderTestSupport.reader("CSVReader"), tables, f);
        assertTrue(new String(Files.readAllBytes(f.toPath())).contains("CD"));
        assertArrayEquals(new String[]{"out.csv"}, dir.list());
    }

    // ---- Item 2: cell editing keeps full precision. ----

    private static JTable viewTable(Float64Table t) throws Exception {
        TableViewWindow w = new TableViewWindow(t);
        return ((jahuwaldt.swing.TableClipboardAdapter)field(w, "clipboard")).getJTable();
    }

    @Test
    void editingWithoutChangeKeepsValue() throws Exception {
        Float64Table t = Float64Table.valueOf("CD", "M", new double[]{1, 2}, new double[]{1.23456789, 2});
        JTable jt = viewTable(t);
        jt.editCellAt(0, 1);
        jt.getCellEditor().stopCellEditing();
        assertEquals(1.23456789, t.getValue(0), 0.0);
    }

    @Test
    void typedValueKeepsAllDigits() throws Exception {
        Float64Table t = Float64Table.valueOf("CD", "M", new double[]{1, 2}, new double[]{1.5, 2});
        JTable jt = viewTable(t);
        jt.editCellAt(1, 1);
        ((JTextField)jt.getEditorComponent()).setText("9.87654321");
        jt.getCellEditor().stopCellEditing();
        assertEquals(9.87654321, t.getValue(1), 0.0);
    }

    @Test
    void tinyValueIsEditableAndCopyable() throws Exception {
        Float64Table t = Float64Table.valueOf("CD", "M", new double[]{1, 2}, new double[]{1e-7, 2});
        JTable jt = viewTable(t);
        jt.editCellAt(0, 1);
        jt.getCellEditor().stopCellEditing();
        assertEquals(1e-7, t.getValue(0), 0.0);
        //  What a copy to the clipboard would take from the model.
        assertEquals(1e-7, Double.parseDouble((String)jt.getValueAt(0, 1)), 0.0);
    }

    // ---- Item 8: the plot dimension dialog. ----

    private SelectPlotDimsDialog dialog() {
        Float64Table q = Float64Table.valueOf("CD", new String[]{"a", "b", "c"}, new double[][]{{1, 2}, {1, 2}, {1, 2}}, null);
        return new SelectPlotDimsDialog(null, "t", "m", q, new int[]{0, 1, 2});
    }

    @Test
    void removeUsesTheSelectedRow() throws Exception {
        SelectPlotDimsDialog d = dialog();
        call(d, "doAddAll");
        ((JTable)field(d, "selectedTable")).setRowSelectionInterval(1, 1);
        call(d, "doRemove");
        assertEquals(Arrays.asList("c", "a"), names(d, "selectedTable"));
        assertEquals(Arrays.asList("b"), names(d, "availTable"));
    }

    private static java.util.List<Object> names(Object dialog, String tableField) throws Exception {
        JTable t = (JTable)field(dialog, tableField);
        java.util.List<Object> list = new java.util.ArrayList<>();
        for (int i = 0; i < t.getRowCount(); ++i)
            list.add(t.getValueAt(i, 0));
        return list;
    }

    @Test
    void addingTheLastRowTwiceDoesNotFail() throws Exception {
        SelectPlotDimsDialog d = dialog();
        ((JTable)field(d, "availTable")).setRowSelectionInterval(2, 2);
        call(d, "doAdd");
        assertDoesNotThrow(() -> call(d, "doAdd"));
    }

    @Test
    void addSeveralRowsKeepsTheRightOnes() throws Exception {
        SelectPlotDimsDialog d = dialog();
        //  The dialog only allows one row at a time, but the code should cope with more.
        JTable avail = (JTable)field(d, "availTable");
        avail.setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        avail.setRowSelectionInterval(0, 1);
        call(d, "doAdd");
        assertEquals(Arrays.asList("c", "b"), names(d, "selectedTable"));
        assertEquals(Arrays.asList("a"), names(d, "availTable"));
    }

    // ---- Items 9 and 10: plots with repeated or single breakpoints. ----

    @Test
    void plotWithNearlyEqualBreakpointsHasUniqueSeriesNames() {
        Float64Table t = Float64Table.valueOf("CD", new String[]{"a", "b"}, new double[]{0.0001, 0.0002}, new double[]{1, 2},
                new double[][]{{1, 2}, {3, 4}});
        assertDoesNotThrow(() -> new TablePlotWindow("x", t));
    }

    @Test
    void splineOnSingleBreakpointDoesNotFail() throws Exception {
        TablePlotWindow p = new TablePlotWindow("x", Float64Table.valueOf("CD", "M", new double[]{1}, new double[]{3}));
        ((javax.swing.JCheckBox)field(p, "_showCubicSplineCB")).setSelected(true);
        assertDoesNotThrow(() -> call(p, "regeneratePlot"));
    }

    @Test
    void stepButtonsAreOffWhenThereIsNowhereToStep() throws Exception {
        Float64Table t = Float64Table.valueOf("CD", new String[]{"a", "b", "c"}, new double[][]{{1}, {1, 2}, {1, 2}}, null);
        TablePlotWindow p = new TablePlotWindow("x", t);
        assertFalse(((javax.swing.JButton)field(p, "_rightButton")).isEnabled());
        assertFalse(((javax.swing.JButton)field(p, "_leftButton")).isEnabled());
        assertDoesNotThrow(() -> call(p, "doRightButton"));
    }

    @Test
    void stepButtonsWorkWhenThereIsSomewhereToStep() throws Exception {
        Float64Table t = Float64Table.valueOf("CD", new String[]{"a", "b", "c"}, new double[][]{{1, 2}, {1, 2}, {1, 2}}, null);
        TablePlotWindow p = new TablePlotWindow("x", t);
        javax.swing.JButton right = (javax.swing.JButton)field(p, "_rightButton");
        javax.swing.JButton left = (javax.swing.JButton)field(p, "_leftButton");
        assertTrue(right.isEnabled());
        assertFalse(left.isEnabled());
        call(p, "doRightButton");
        assertFalse(right.isEnabled());
        assertTrue(left.isEnabled());
    }

    // ---- Item 11: the lookup window. ----

    @Test
    void lookupResultShowsTinyValues() throws Exception {
        Float64Table t = Float64Table.valueOf("CD", "M", new double[]{0, 1}, new double[]{1e-7, 2e-7});
        LookupWindow w = new LookupWindow(t);
        jahuwaldt.swing.DecimalField result = (jahuwaldt.swing.DecimalField)field(w, "result");
        assertEquals(1e-7, result.getValue(), 1e-12);
    }

    @Test
    void lookupShowsTheLimitedValue() throws Exception {
        Float64Table t = Float64Table.valueOf("CD", "M", new double[]{0, 10}, new double[]{0, 100});
        LookupWindow w = new LookupWindow(t);
        jahuwaldt.swing.DecimalField in = ((jahuwaldt.swing.DecimalField[])field(w, "textFields"))[0];
        in.setText("999");
        call(w, "doTextFieldChange", in);
        assertEquals(10.0, in.getValue(), 0.0);
        assertEquals(100.0, ((jahuwaldt.swing.DecimalField)field(w, "result")).getValue(), 1e-6);
    }

    @Test
    void tabbingAwayDoesNotRoundTheValue() throws Exception {
        Float64Table t = Float64Table.valueOf("CD", "M", new double[]{0, 1}, new double[]{0, 1});
        LookupWindow w = new LookupWindow(t);
        jahuwaldt.swing.DecimalField in = ((jahuwaldt.swing.DecimalField[])field(w, "textFields"))[0];
        javax.swing.JSlider slider = ((javax.swing.JSlider[])field(w, "sliders"))[0];
        slider.setValue(356);       //  The text field now shows the (rounded) slider position.
        double before = ((jahuwaldt.swing.DecimalField)field(w, "result")).getValue();
        call(w, "doTextFieldChange", in);       //  What losing focus does.
        assertEquals(before, ((jahuwaldt.swing.DecimalField)field(w, "result")).getValue(), 0.0);
    }

    // ---- Item 16: closed windows must not stay registered. ----

    private static int size(String staticField) throws Exception {
        Field f = jahuwaldt.swing.MDIApplication.class.getDeclaredField(staticField);
        f.setAccessible(true);
        return ((java.util.Collection<?>)f.get(null)).size();
    }

    @Test
    void closedWindowsAreForgotten() throws Exception {
        int quit0 = size("quitList");
        int menus0 = size("windowsMenus");
        for (int i = 0; i < 3; ++i) {
            MainWindow w = new MainWindow();
            jahuwaldt.swing.MDIApplication.addWindow(w);
            w.setVisible(true);
            javax.swing.SwingUtilities.invokeAndWait(() -> { });
            w.dispose();
            javax.swing.SwingUtilities.invokeAndWait(() -> { });
        }
        javax.swing.SwingUtilities.invokeAndWait(() -> { });
        assertEquals(quit0, size("quitList"), "quit listeners of closed windows");
        assertEquals(menus0, size("windowsMenus"), "Windows menus of closed windows");
    }

    // ---- Item 17: notes from later files are kept. ----

    @Test
    void notesFromLaterFilesAreMerged() throws Exception {
        MainWindow w = new MainWindow();
        FTableList a = FTableList.valueOf(Float64Table.valueOf("A", "M", new double[]{1, 2}, new double[]{3, 4}));
        a.addNote("first file");
        FTableList b = FTableList.valueOf(Float64Table.valueOf("B", "M", new double[]{1, 2}, new double[]{3, 4}));
        b.addNote("second file");
        b.addNote("first file");
        w.addNewTables(a);
        w.addNewTables(b);
        FTableList all = (FTableList)field(w, "allTables");
        assertEquals(2, all.size());
        assertEquals(2, all.numberOfNotes());
        assertTrue(all.getAllNotes().contains(javolution.text.Text.valueOf("second file")));
    }

    // ---- The -v option crashed on a missing string, then hung. ----

    @Test
    void versionOptionPrintsTheVersionAndExits(@TempDir File dir) throws Exception {
        File out = new File(dir, "out.txt");
        Process p = new ProcessBuilder(System.getProperty("java.home") + "/bin/java", "-Dapple.awt.UIElement=true",
                "-cp", System.getProperty("java.class.path"), "TableReader", "-v")
                .redirectErrorStream(true).redirectOutput(out).start();
        try {
            assertTrue(p.waitFor(30, java.util.concurrent.TimeUnit.SECONDS), "the program did not exit");
        } finally {
            p.destroyForcibly();
        }
        String text = new String(Files.readAllBytes(out.toPath()));
        assertEquals(0, p.exitValue(), text);
        assertEquals("Table Reader Version: " + TableReader.RESBUNDLE.getString("appVersion"), text.trim());
    }
}
