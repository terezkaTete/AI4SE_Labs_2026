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

import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.Flushable;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class CSVPrinterTest {

    private static final CSVFormat F = CSVFormat.DEFAULT.builder().setRecordSeparator("\n").get();

    /** Appendable that records flush and close calls. */
    private static final class Sink implements Appendable, Flushable, Closeable {
        final StringBuilder sb = new StringBuilder();
        int flushes;
        int closes;

        @Override
        public Appendable append(final CharSequence csq) {
            sb.append(csq);
            return this;
        }

        @Override
        public Appendable append(final CharSequence csq, final int start, final int end) {
            sb.append(csq, start, end);
            return this;
        }

        @Override
        public Appendable append(final char c) {
            sb.append(c);
            return this;
        }

        @Override
        public void flush() {
            flushes++;
        }

        @Override
        public void close() {
            closes++;
        }
    }

    @Test
    void constructorRejectsNulls() {
        assertThrows(NullPointerException.class, () -> new CSVPrinter(null, F));
        assertThrows(NullPointerException.class, () -> new CSVPrinter(new StringBuilder(), null));
    }

    @Test
    void printRecordVarargsAndIterable() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F);
        assertSame(sb, p.getOut());
        assertEquals(0, p.getRecordCount());
        p.printRecord("a", 1, null);
        assertEquals(1, p.getRecordCount());
        p.printRecord(Arrays.asList("b", "c,d"));
        assertEquals(2, p.getRecordCount());
        p.printRecord(Stream.of("e", "f"));
        assertEquals(3, p.getRecordCount());
        assertEquals("a,1,\nb,\"c,d\"\ne,f\n", sb.toString());
    }

    @Test
    void printRecordParallelStream() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F);
        p.printRecord(Stream.of("a").parallel());
        assertEquals("a\n", sb.toString());
        assertEquals(1, p.getRecordCount());
    }

    @Test
    void printAndPrintln() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F);
        p.print("a");
        p.print("b c");
        p.println();
        p.print("d");
        assertEquals("a,b c\nd", sb.toString());
        assertEquals(0, p.getRecordCount());
    }

    @Test
    void printlnStartsNewRecord() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F);
        p.print("");
        p.println();
        p.print("");
        assertEquals("\"\"\n\"\"", sb.toString());
    }

    @Test
    void headerIsPrinted() throws IOException {
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, F.builder().setHeader("x", "y").get());
        assertEquals("x,y\n", sb.toString());
    }

    @Test
    void headerSkipped() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F.builder().setHeader("x", "y").setSkipHeaderRecord(true).get());
        assertEquals("", sb.toString());
        assertEquals(0, p.getRecordCount());
    }

    @Test
    void headerCountsAsRecord() throws IOException {
        final CSVPrinter p = new CSVPrinter(new StringBuilder(), F.builder().setHeader("x").get());
        assertEquals(1, p.getRecordCount());
    }

    @Test
    void headerComments() throws IOException {
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, F.builder().setCommentMarker('#').setHeaderComments("one", "two").setHeader("h").get());
        assertEquals("# one\n# two\nh\n", sb.toString());
    }

    @Test
    void headerCommentsIgnoredWithoutMarker() throws IOException {
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, F.builder().setHeaderComments("one").get());
        assertEquals("", sb.toString());
    }

    @Test
    void printCommentVariants() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F.builder().setCommentMarker('#').get());
        p.printComment("a");
        assertEquals("# a\n", sb.toString());
        sb.setLength(0);
        p.printComment("a\nb\r\nc\rd");
        assertEquals("# a\n# b\n# c\n# d\n", sb.toString());
        sb.setLength(0);
        p.printComment("a\r");
        assertEquals("# a\n# \n", sb.toString());
        sb.setLength(0);
        p.printComment("");
        assertEquals("# \n", sb.toString());
        sb.setLength(0);
        p.printComment(null);
        assertEquals("", sb.toString());
    }

    @Test
    void printCommentAfterValueStartsNewLine() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F.builder().setCommentMarker('#').get());
        p.print("v");
        p.printComment("c");
        p.print("w");
        assertEquals("v\n# c\nw", sb.toString());
    }

    @Test
    void printCommentWithoutMarkerIsIgnored() throws IOException {
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, F).printComment("c");
        assertEquals("", sb.toString());
    }

    @Test
    void printCommentWithoutRecordSeparator() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F.builder().setCommentMarker('#').setRecordSeparator(null).get());
        p.printComment("a\nb");
        assertEquals("# a# b", sb.toString());
    }

    @Test
    void printRecordsVariants() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F);
        p.printRecords(new Object[] {"a", "b"}, Arrays.asList("c", "d"), "e");
        assertEquals("a,b\nc,d\ne\n", sb.toString());
        sb.setLength(0);
        p.printRecords(Arrays.asList(new String[] {"x", "y"}, Collections.singletonList("z")));
        assertEquals("x,y\nz\n", sb.toString());
        sb.setLength(0);
        p.printRecords(Stream.of(Arrays.asList(1, 2), 3));
        assertEquals("1,2\n3\n", sb.toString());
    }

    @Test
    void printRecordsRespectsMaxRows() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F.builder().setMaxRows(2).get());
        p.printRecords("a", "b", "c");
        assertEquals("a\nb\n", sb.toString());
        assertEquals(2, p.getRecordCount());
    }

    @Test
    void flushAndClose() throws IOException {
        final Sink s = new Sink();
        final CSVPrinter p = new CSVPrinter(s, F);
        p.flush();
        assertEquals(1, s.flushes);
        p.close();
        assertEquals(0, s.flushes - 1);
        assertEquals(1, s.closes);
        p.close(true);
        assertEquals(2, s.flushes);
        assertEquals(2, s.closes);
    }

    @Test
    void closeFlushesWhenAutoFlush() throws IOException {
        final Sink s = new Sink();
        new CSVPrinter(s, F.builder().setAutoFlush(true).get()).close();
        assertEquals(1, s.flushes);
        assertEquals(1, s.closes);
    }

    @Test
    void closeWithNonCloseableAppendable() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F.builder().setAutoFlush(true).get());
        p.printRecord("a");
        p.close();
        p.flush();
        assertEquals("a\n", sb.toString());
    }

    @Test
    void flushIgnoresNonFlushable() throws IOException {
        new CSVPrinter(new StringBuilder(), F).flush();
    }

    @Test
    void closeOfFlushFailureStillCloses() {
        final int[] closes = {0};
        final class Failing implements Appendable, Flushable, Closeable {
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
            public void flush() throws IOException {
                throw new IOException("flush");
            }

            @Override
            public void close() {
                closes[0]++;
            }
        }
        final IOException e = assertThrows(IOException.class, () -> new CSVPrinter(new Failing(), F).close(true));
        assertEquals("flush", e.getMessage());
        assertEquals(1, closes[0]);
    }

    @Test
    void printsReaderAndStreamValues() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F);
        p.printRecord(new StringReader("a,b"), new ByteArrayInputStream(new byte[] {1, 2, 3}), 4);
        assertEquals("\"a,b\",\"AQID\",4\n", sb.toString());
    }

    // ---- ResultSet support ----

    private static ResultSet resultSet(final List<Object[]> rows, final String... labels) {
        final ResultSetMetaData md = (ResultSetMetaData) Proxy.newProxyInstance(CSVPrinterTest.class.getClassLoader(),
                new Class<?>[] {ResultSetMetaData.class}, (proxy, m, args) -> {
                    switch (m.getName()) {
                    case "getColumnCount":
                        return labels.length;
                    case "getColumnLabel":
                        return labels[(Integer) args[0] - 1];
                    default:
                        throw new UnsupportedOperationException(m.getName());
                    }
                });
        final int[] cursor = {-1};
        final InvocationHandler h = (proxy, m, args) -> {
            switch (m.getName()) {
            case "getMetaData":
                return md;
            case "next":
                cursor[0]++;
                return cursor[0] < rows.size();
            case "getObject":
                return rows.get(cursor[0])[(Integer) args[0] - 1];
            default:
                throw new UnsupportedOperationException(m.getName());
            }
        };
        return (ResultSet) Proxy.newProxyInstance(CSVPrinterTest.class.getClassLoader(), new Class<?>[] {ResultSet.class}, h);
    }

    private static List<Object[]> rows(final Object[]... r) {
        return new ArrayList<>(Arrays.asList(r));
    }

    @Test
    void printRecordsResultSet() throws IOException, SQLException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F);
        p.printRecords(resultSet(rows(new Object[] {"a", 1}, new Object[] {"b", null}), "c1", "c2"));
        assertEquals("a,1\nb,\n", sb.toString());
        assertEquals(2, p.getRecordCount());
    }

    @Test
    void printRecordsResultSetWithHeader() throws IOException, SQLException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F);
        p.printRecords(resultSet(rows(new Object[] {"a", 1}), "c1", "c2"), true);
        assertEquals("c1,c2\na,1\n", sb.toString());
        final StringBuilder sb2 = new StringBuilder();
        new CSVPrinter(sb2, F).printRecords(resultSet(rows(new Object[] {"a", 1}), "c1", "c2"), false);
        assertEquals("a,1\n", sb2.toString());
    }

    @Test
    void printHeadersFromResultSet() throws IOException, SQLException {
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, F).printHeaders(resultSet(rows(), "x", "y z"));
        assertEquals("x,y z\n", sb.toString());
    }

    @Test
    void printRecordsResultSetMaxRows() throws IOException, SQLException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, F.builder().setMaxRows(2).get());
        p.printRecords(resultSet(rows(new Object[] {1}, new Object[] {2}, new Object[] {3}), "c"));
        assertEquals("1\n2\n", sb.toString());
    }

    @Test
    void printRecordsResultSetClobAndBlob() throws IOException, SQLException {
        final Clob clob = (Clob) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Clob.class}, (proxy, m, args) -> {
            if (m.getName().equals("getCharacterStream")) {
                return new StringReader("x,y");
            }
            throw new UnsupportedOperationException(m.getName());
        });
        final Blob blob = (Blob) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Blob.class}, (proxy, m, args) -> {
            if (m.getName().equals("getBinaryStream")) {
                return (InputStream) new ByteArrayInputStream(new byte[] {1, 2, 3});
            }
            throw new UnsupportedOperationException(m.getName());
        });
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, F).printRecords(resultSet(rows(new Object[] {clob, blob, "z"}), "a", "b", "c"));
        assertEquals("\"x,y\",\"AQID\",z\n", sb.toString());
    }

    @Test
    void printRecordsEmptyResultSet() throws IOException, SQLException {
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, F).printRecords(resultSet(rows(), "a"));
        assertEquals("", sb.toString());
    }

    @Test
    void roundTripWithParser() throws IOException {
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, CSVFormat.DEFAULT)) {
            p.printRecord("a b", "c,d", "e\"f", "", "g\nh");
            p.printRecord(" lead", "trail ", "#x", "plain");
        }
        try (CSVParser parser = CSVParser.parse(w.toString(), CSVFormat.DEFAULT)) {
            final List<CSVRecord> records = parser.getRecords();
            assertEquals(Arrays.asList("a b", "c,d", "e\"f", "", "g\nh"), records.get(0).toList());
            assertEquals(Arrays.asList(" lead", "trail ", "#x", "plain"), records.get(1).toList());
        }
        assertTrue(w.toString().startsWith("a b,\"c,d\","));
        assertFalse(w.toString().isEmpty());
    }

    @FunctionalInterface
    private interface PrinterAction {
        void run(CSVPrinter printer) throws Exception;
    }

    private static void assertLockReleased(final PrinterAction first) throws Exception {
        final CSVPrinter p = new CSVPrinter(new StringBuilder(), F.builder().setCommentMarker('#').get());
        first.run(p);
        final Throwable[] failure = {null};
        final Thread t = new Thread(() -> {
            try {
                p.print("x");
            } catch (final Throwable e) {
                failure[0] = e;
            }
        });
        t.setDaemon(true);
        t.start();
        t.join(5000);
        assertFalse(t.isAlive(), "lock was not released");
        assertEquals(null, failure[0]);
    }

    @Test
    void lockIsReleasedAfterEveryOperation() throws Exception {
        assertLockReleased(p -> p.print("a"));
        assertLockReleased(p -> p.printComment("c"));
        assertLockReleased(p -> p.println());
        assertLockReleased(p -> p.printRecord("a", "b"));
        assertLockReleased(p -> p.printRecord(Arrays.asList("a", "b")));
        assertLockReleased(p -> p.printRecord(Stream.of("a", "b")));
        assertLockReleased(p -> p.printHeaders(resultSet(rows(), "x")));
        assertLockReleased(p -> p.printRecords(resultSet(rows(new Object[] {1}), "x")));
    }
}
