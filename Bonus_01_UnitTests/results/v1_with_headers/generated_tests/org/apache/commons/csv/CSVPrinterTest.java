/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.commons.csv;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.Flushable;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class CSVPrinterTest {

    private static final String RS = "\r\n";

    private static String print(final CSVFormat f, final Object... record) throws IOException {
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, f)) {
            p.printRecord(record);
        }
        return w.toString();
    }

    @Test
    void constructorRequiresArguments() {
        assertThrows(NullPointerException.class, () -> new CSVPrinter(null, CSVFormat.DEFAULT));
        assertThrows(NullPointerException.class, () -> new CSVPrinter(new StringWriter(), null));
    }

    @Test
    void headerIsPrintedUnlessSkipped() throws IOException {
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, CSVFormat.DEFAULT.builder().setHeader("a", "b").get())) {
            assertEquals(1, p.getRecordCount());
            p.printRecord(1, 2);
        }
        assertEquals("a,b" + RS + "1,2" + RS, w.toString());
        final StringWriter w2 = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w2, CSVFormat.DEFAULT.builder().setHeader("a", "b").setSkipHeaderRecord(true).get())) {
            assertEquals(0, p.getRecordCount());
        }
        assertEquals("", w2.toString());
    }

    @Test
    void headerCommentsArePrinted() throws IOException {
        final StringWriter w = new StringWriter();
        final CSVFormat f = CSVFormat.DEFAULT.builder().setCommentMarker('#').setHeaderComments("one", "two").setHeader("h").get();
        try (CSVPrinter p = new CSVPrinter(w, f)) {
            p.printRecord("v");
        }
        assertEquals("# one" + RS + "# two" + RS + "h" + RS + "v" + RS, w.toString());
    }

    @Test
    void headerCommentsIgnoredWithoutMarker() throws IOException {
        final StringWriter w = new StringWriter();
        new CSVPrinter(w, CSVFormat.DEFAULT.builder().setHeaderComments("one").get()).close();
        assertEquals("", w.toString());
    }

    @Test
    void printCommentVariants() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setCommentMarker('#').get();
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, f)) {
            p.printComment("a\nb\r\nc\rd");
            p.printComment(null);
            p.print("x");
            p.printComment("after");
        }
        assertEquals("# a" + RS + "# b" + RS + "# c" + RS + "# d" + RS + "x" + RS + "# after" + RS, w.toString());
    }

    @Test
    void printCommentWithoutMarkerDoesNothing() throws IOException {
        final StringWriter w = new StringWriter();
        final CSVPrinter p = new CSVPrinter(w, CSVFormat.DEFAULT);
        p.printComment("x");
        assertEquals("", w.toString());
    }

    @Test
    void printCommentWithNullRecordSeparator() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setCommentMarker('#').setRecordSeparator((String) null).get();
        final StringWriter w = new StringWriter();
        new CSVPrinter(w, f).printComment("a\nb");
        assertEquals("# a# b", w.toString());
    }

    @Test
    void printCommentAfterFieldStartsNewLine() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setCommentMarker('#').get();
        final StringWriter w = new StringWriter();
        final CSVPrinter p = new CSVPrinter(w, f);
        p.print("a");
        p.printComment("c");
        assertEquals("a" + RS + "# c" + RS, w.toString());
    }

    @Test
    void printAndPrintln() throws IOException {
        final StringWriter w = new StringWriter();
        final CSVPrinter p = new CSVPrinter(w, CSVFormat.DEFAULT);
        p.print("a");
        p.print(null);
        p.print(3);
        p.println();
        p.print("b");
        assertEquals("a,,3" + RS + "b", w.toString());
        assertEquals(0, p.getRecordCount());
        assertSame(w, p.getOut());
    }

    @Test
    void recordCountCountsRecords() throws IOException {
        final CSVPrinter p = new CSVPrinter(new StringWriter(), CSVFormat.DEFAULT);
        p.printRecord("a");
        p.printRecord(Arrays.asList("a", "b"));
        p.printRecord(Stream.of("a", "b"));
        assertEquals(3, p.getRecordCount());
    }

    @Test
    void printRecordOverloads() throws IOException {
        final StringWriter w = new StringWriter();
        final CSVPrinter p = new CSVPrinter(w, CSVFormat.DEFAULT);
        p.printRecord("a", "b");
        p.printRecord(Arrays.asList(1, null, "c"));
        p.printRecord(Stream.of("x", "y,z"));
        p.printRecord(Stream.of("p", "q").parallel());
        assertEquals("a,b" + RS + "1,,c" + RS + "x,\"y,z\"" + RS + "p,q" + RS, w.toString());
    }

    @Test
    void printRecordsOverloads() throws IOException {
        final StringWriter w = new StringWriter();
        final CSVPrinter p = new CSVPrinter(w, CSVFormat.DEFAULT);
        p.printRecords(Arrays.asList(new Object[] {"a", "b"}, Arrays.asList("c", "d"), "e"));
        p.printRecords(new Object[] {"f", "g"}, Collections.singletonList("h"));
        p.printRecords(Stream.of("i", "j"));
        assertEquals("a,b" + RS + "c,d" + RS + "e" + RS + "f,g" + RS + "h" + RS + "i" + RS + "j" + RS, w.toString());
        assertEquals(7, p.getRecordCount());
    }

    @Test
    void printRecordsHonoursMaxRows() throws IOException {
        final StringWriter w = new StringWriter();
        final CSVPrinter p = new CSVPrinter(w, CSVFormat.DEFAULT.builder().setMaxRows(2).get());
        p.printRecords(Arrays.asList("a", "b", "c"));
        assertEquals("a" + RS + "b" + RS, w.toString());
    }

    @Test
    void closeClosesAppendableAndFlushes() throws IOException {
        final Appendable a = mock(CloseFlush.class);
        final CSVPrinter p = new CSVPrinter(a, CSVFormat.DEFAULT);
        p.close();
        verify((Closeable) a).close();
        verify((Flushable) a, never()).flush();
    }

    @Test
    void closeWithFlush() throws IOException {
        final Appendable a = mock(CloseFlush.class);
        new CSVPrinter(a, CSVFormat.DEFAULT).close(true);
        verify((Flushable) a).flush();
        verify((Closeable) a).close();
    }

    @Test
    void autoFlushFlushesOnClose() throws IOException {
        final Appendable a = mock(CloseFlush.class);
        new CSVPrinter(a, CSVFormat.DEFAULT.builder().setAutoFlush(true).get()).close();
        verify((Flushable) a).flush();
    }

    @Test
    void flushDelegates() throws IOException {
        final Appendable a = mock(CloseFlush.class);
        new CSVPrinter(a, CSVFormat.DEFAULT).flush();
        verify((Flushable) a).flush();
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, CSVFormat.DEFAULT).flush();
        new CSVPrinter(sb, CSVFormat.DEFAULT).close();
    }

    interface CloseFlush extends Appendable, Closeable, Flushable {
    }

    private static ResultSet rs(final Object[][] rows, final String... labels) throws SQLException {
        final ResultSet rs = mock(ResultSet.class);
        final ResultSetMetaData md = mock(ResultSetMetaData.class);
        when(rs.getMetaData()).thenReturn(md);
        when(md.getColumnCount()).thenReturn(labels.length);
        for (int i = 0; i < labels.length; i++) {
            when(md.getColumnLabel(i + 1)).thenReturn(labels[i]);
        }
        final int[] cur = {-1};
        when(rs.next()).thenAnswer(inv -> ++cur[0] < rows.length);
        when(rs.getObject(org.mockito.ArgumentMatchers.anyInt())).thenAnswer(inv -> rows[cur[0]][(Integer) inv.getArguments()[0] - 1]);
        return rs;
    }

    @Test
    void printRecordsFromResultSet() throws IOException, SQLException {
        final StringWriter w = new StringWriter();
        final CSVPrinter p = new CSVPrinter(w, CSVFormat.DEFAULT);
        p.printRecords(rs(new Object[][] {{1, "a"}, {2, null}}, "id", "name"));
        assertEquals("1,a" + RS + "2," + RS, w.toString());
        assertEquals(2, p.getRecordCount());
    }

    @Test
    void printRecordsFromResultSetWithHeader() throws IOException, SQLException {
        final StringWriter w = new StringWriter();
        final CSVPrinter p = new CSVPrinter(w, CSVFormat.DEFAULT);
        p.printRecords(rs(new Object[][] {{1, "a"}}, "id", "name"), true);
        assertEquals("id,name" + RS + "1,a" + RS, w.toString());
        final StringWriter w2 = new StringWriter();
        new CSVPrinter(w2, CSVFormat.DEFAULT).printRecords(rs(new Object[][] {{1, "a"}}, "id", "name"), false);
        assertEquals("1,a" + RS, w2.toString());
    }

    @Test
    void printHeadersFromResultSet() throws IOException, SQLException {
        final StringWriter w = new StringWriter();
        new CSVPrinter(w, CSVFormat.DEFAULT).printHeaders(rs(new Object[0][], "x", "y"));
        assertEquals("x,y" + RS, w.toString());
    }

    @Test
    void printRecordsFromResultSetHonoursMaxRows() throws IOException, SQLException {
        final StringWriter w = new StringWriter();
        final CSVPrinter p = new CSVPrinter(w, CSVFormat.DEFAULT.builder().setMaxRows(2).get());
        p.printRecords(rs(new Object[][] {{1}, {2}, {3}}, "c"));
        assertEquals("1" + RS + "2" + RS, w.toString());
    }

    @Test
    void printRecordsFromResultSetClobAndBlob() throws IOException, SQLException {
        final Clob clob = mock(Clob.class);
        when(clob.getCharacterStream()).thenReturn(new StringReader("clob,text"));
        final Blob blob = mock(Blob.class);
        when(blob.getBinaryStream()).thenReturn(new ByteArrayInputStream("hi".getBytes()));
        final StringWriter w = new StringWriter();
        new CSVPrinter(w, CSVFormat.DEFAULT).printRecords(rs(new Object[][] {{clob, blob}}, "a", "b"));
        assertEquals("\"clob,text\",\"aGk=\"" + RS, w.toString());
    }

    @Test
    void printReaderValues() throws IOException {
        assertEquals("\"a\"\"b\"" + RS, print(CSVFormat.DEFAULT, new StringReader("a\"b")));
        assertEquals("x,\"y\"" + RS, print(CSVFormat.DEFAULT, "x", new StringReader("y")));
        final CSVFormat esc = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').get();
        assertEquals("a\\,b\\\\" + RS, print(esc, new StringReader("a,b\\")));
        final CSVFormat none = CSVFormat.DEFAULT.builder().setQuote((Character) null).get();
        assertEquals("a,b" + RS, print(none, new StringReader("a,b")));
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, none).printRecord(new StringReader("a,b"));
        assertEquals("a,b" + RS, sb.toString());
    }

    @Test
    void printInputStreamValue() throws IOException {
        final InputStream in = new ByteArrayInputStream(new byte[] {1, 2, 3});
        assertEquals("x,\"AQID\"" + RS, print(CSVFormat.DEFAULT, "x", in));
        final CSVFormat none = CSVFormat.DEFAULT.builder().setQuote((Character) null).get();
        assertEquals("AQID" + RS, print(none, new ByteArrayInputStream(new byte[] {1, 2, 3})));
    }

    @Test
    void closeAppendableFailureIsPropagated() {
        final Appendable a = new FailingClose();
        final CSVPrinter p;
        try {
            p = new CSVPrinter(a, CSVFormat.DEFAULT);
        } catch (final IOException e) {
            throw new AssertionError(e);
        }
        assertThrows(IOException.class, p::close);
    }

    private static final class FailingClose implements Appendable, Closeable {
        @Override
        public Appendable append(final CharSequence csq) {
            return this;
        }

        @Override
        public Appendable append(final CharSequence csq, final int start, final int end) {
            return this;
        }

        @Override
        public Appendable append(final char c) {
            return this;
        }

        @Override
        public void close() throws IOException {
            throw new IOException("close");
        }
    }

    @Test
    void roundTripThroughParser() throws IOException {
        final String[] values = {"plain", "with,comma", "with\"quote", "multi\nline", " lead", "trail ", ""};
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, CSVFormat.DEFAULT)) {
            p.printRecord((Object[]) values);
        }
        try (CSVParser parser = CSVParser.parse(w.toString(), CSVFormat.DEFAULT)) {
            assertEquals(Arrays.asList(values), parser.getRecords().get(0).toList());
        }
    }

    @Test
    void noRecordSeparatorMeansNothingAppended() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setRecordSeparator((String) null).get();
        assertEquals("a,b", print(f, "a", "b"));
    }

    @Test
    void trailingDelimiterIsPrinted() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setTrailingDelimiter(true).get();
        assertEquals("a,b," + RS, print(f, "a", "b"));
    }

    @Test
    void commentEndingWithCarriageReturn() throws IOException {
        final StringWriter w = new StringWriter();
        new CSVPrinter(w, CSVFormat.DEFAULT.builder().setCommentMarker('#').get()).printComment("a\r");
        assertEquals("# a" + RS + "# " + RS, w.toString());
    }
}
