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
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.Flushable;
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.mockito.stubbing.Answer;

class CSVPrinterTest {

    /** An appendable that records whether it was flushed or closed. */
    private static final class RecordingAppendable implements Appendable, Flushable, Closeable {
        private final StringBuilder content = new StringBuilder();
        private boolean flushed;
        private boolean closed;

        @Override
        public Appendable append(final CharSequence csq) {
            content.append(csq);
            return this;
        }

        @Override
        public Appendable append(final CharSequence csq, final int start, final int end) {
            content.append(csq, start, end);
            return this;
        }

        @Override
        public Appendable append(final char c) {
            content.append(c);
            return this;
        }

        @Override
        public void flush() {
            flushed = true;
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    /**
     * Builds metadata answering column count and labels without stubbing, so it can be used inside another stubbing call.
     */
    private static ResultSetMetaData metaData(final String... labels) {
        return mock(ResultSetMetaData.class, (Answer<Object>) invocation -> {
            switch (invocation.getMethod().getName()) {
            case "getColumnCount":
                return labels.length;
            case "getColumnLabel":
                return labels[invocation.<Integer>getArgument(0) - 1];
            default:
                return null;
            }
        });
    }

    @Test
    void printRecordWritesValuesAndCountsRecord() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT);
        printer.printRecord("a", "b");
        assertEquals("a,b\r\n", sb.toString());
        assertEquals(1, printer.getRecordCount());
    }

    @Test
    void printWithoutRecordSeparatorDoesNotCountRecords() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT);
        printer.print("a");
        printer.print("b");
        printer.println();
        assertEquals("a,b\r\n", sb.toString());
        assertEquals(0, printer.getRecordCount());
    }

    @Test
    void printContinuesRecordAfterFirstValue() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT);
        printer.print("a");
        printer.print("b,c");
        assertEquals("a,\"b,c\"", sb.toString());
    }

    @Test
    void printRecordAcceptsIterableArrayAndStream() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT);
        printer.printRecord(Arrays.asList("a", 1));
        printer.printRecord("x", "y");
        printer.printRecord(Stream.of("p", "q"));
        printer.printRecord(Stream.of("m", "n").parallel());
        assertEquals("a,1\r\nx,y\r\np,q\r\nm,n\r\n", sb.toString());
        assertEquals(4, printer.getRecordCount());
    }

    @Test
    void nullValueIsEmptyFieldAndLeadingNullIsQuoted() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT);
        printer.printRecord(Arrays.asList(null, "x"));
        printer.printRecord("a", null);
        assertEquals("\"\",x\r\na,\r\n", sb.toString());
    }

    @Test
    void printRecordsWritesEachElementAsRecord() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT);
        printer.printRecords(Arrays.asList(Arrays.asList("a", "b"), new Object[] { "c" }, "d"));
        assertEquals("a,b\r\nc\r\nd\r\n", sb.toString());
        assertEquals(3, printer.getRecordCount());
    }

    @Test
    void printRecordsWithVarargsAndStream() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT);
        printer.printRecords("x", Arrays.asList(1, 2));
        printer.printRecords(Stream.of(Arrays.asList("p", "q"), "r"));
        assertEquals("x\r\n1,2\r\np,q\r\nr\r\n", sb.toString());
    }

    @Test
    void maxRowsLimitsPrintedRecords() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT.builder().setMaxRows(2).get());
        printer.printRecords(Arrays.asList("1", "2", "3"));
        assertEquals("1\r\n2\r\n", sb.toString());
        assertEquals(2, printer.getRecordCount());
    }

    @Test
    void printCommentWritesMarkedLinesAndSeparator() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT.builder().setCommentMarker('#').get());
        printer.printComment("c");
        printer.printRecord("a");
        assertEquals("# c\r\na\r\n", sb.toString());
    }

    @Test
    void printCommentSplitsLinesAndHandlesCrLf() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT.builder().setCommentMarker('#').get());
        printer.printComment("l1\nl2");
        printer.printComment("a\r\nb");
        assertEquals("# l1\r\n# l2\r\n# a\r\n# b\r\n", sb.toString());
    }

    @Test
    void printCommentAfterValuesStartsNewLine() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT.builder().setCommentMarker('#').get());
        printer.print("x");
        printer.printComment("c");
        assertEquals("x\r\n# c\r\n", sb.toString());
    }

    @Test
    void printCommentIsIgnoredWithoutMarkerOrText() throws IOException {
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, CSVFormat.DEFAULT).printComment("ignored");
        new CSVPrinter(sb, CSVFormat.DEFAULT.builder().setCommentMarker('#').get()).printComment(null);
        assertEquals("", sb.toString());
    }

    @Test
    void headerIsPrintedOnConstruction() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT.withHeader("a", "b"));
        assertEquals("a,b\r\n", sb.toString());
        assertEquals(1, printer.getRecordCount());
    }

    @Test
    void headerIsNotPrintedWhenSkipped() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT.builder().setHeader("a", "b").setSkipHeaderRecord(true).get());
        assertEquals("", sb.toString());
        assertEquals(0, printer.getRecordCount());
    }

    @Test
    void headerCommentsArePrintedBeforeHeader() throws IOException {
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, CSVFormat.DEFAULT.builder().setCommentMarker('#').setHeaderComments("c").setHeader("a", "b").get());
        assertEquals("# c\r\na,b\r\n", sb.toString());
    }

    @Test
    void printHeadersWritesColumnLabelsFromResultSet() throws IOException, SQLException {
        final ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.getMetaData()).thenReturn(metaData("c1", "c2"));
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT);
        printer.printHeaders(resultSet);
        assertEquals("c1,c2\r\n", sb.toString());
    }

    @Test
    void printRecordsWritesResultSetRows() throws IOException, SQLException {
        final ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.getMetaData()).thenReturn(metaData("c1", "c2"));
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getObject(1)).thenReturn("a", 2);
        when(resultSet.getObject(2)).thenReturn("b,c", (Object) null);
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT);
        printer.printRecords(resultSet);
        assertEquals("a,\"b,c\"\r\n2,\r\n", sb.toString());
        assertEquals(2, printer.getRecordCount());
    }

    @Test
    void printRecordsWithHeaderWritesHeaderThenRows() throws IOException, SQLException {
        final ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.getMetaData()).thenReturn(metaData("c1"));
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getObject(1)).thenReturn("v");
        final StringBuilder withHeader = new StringBuilder();
        new CSVPrinter(withHeader, CSVFormat.DEFAULT).printRecords(resultSet, true);
        assertEquals("c1\r\nv\r\n", withHeader.toString());
    }

    @Test
    void printRecordsWithoutHeaderWritesOnlyRows() throws IOException, SQLException {
        final ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.getMetaData()).thenReturn(metaData("c1"));
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getObject(1)).thenReturn("v");
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, CSVFormat.DEFAULT).printRecords(resultSet, false);
        assertEquals("v\r\n", sb.toString());
    }

    @Test
    void maxRowsStopsReadingResultSet() throws IOException, SQLException {
        final ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.getMetaData()).thenReturn(metaData("c1"));
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getObject(1)).thenReturn("v");
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, CSVFormat.DEFAULT.builder().setMaxRows(1).get()).printRecords(resultSet);
        assertEquals("v\r\n", sb.toString());
    }

    @Test
    void clobAndBlobColumnsAreStreamed() throws IOException, SQLException {
        final Clob clob = mock(Clob.class);
        when(clob.getCharacterStream()).thenReturn(new StringReader("x,y"));
        final Blob blob = mock(Blob.class);
        when(blob.getBinaryStream()).thenReturn(new ByteArrayInputStream("hi".getBytes(StandardCharsets.UTF_8)));
        final ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.getMetaData()).thenReturn(metaData("c1", "c2"));
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getObject(1)).thenReturn(clob);
        when(resultSet.getObject(2)).thenReturn(blob);
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, CSVFormat.DEFAULT).printRecords(resultSet);
        assertEquals("\"x,y\",\"aGk=\"\r\n", sb.toString());
    }

    @Test
    void readerValueIsQuotedAsWholeField() throws IOException {
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, CSVFormat.DEFAULT).printRecord(new StringReader("a,b"));
        assertEquals("\"a,b\"\r\n", sb.toString());
    }

    @Test
    void getOutReturnsAppendable() throws IOException {
        final StringBuilder sb = new StringBuilder();
        assertSame(sb, new CSVPrinter(sb, CSVFormat.DEFAULT).getOut());
    }

    @Test
    void constructorRejectsNullArguments() {
        final NullPointerException appendable = assertThrows(NullPointerException.class,
                () -> new CSVPrinter(null, CSVFormat.DEFAULT));
        assertEquals("appendable", appendable.getMessage());
        final NullPointerException format = assertThrows(NullPointerException.class,
                () -> new CSVPrinter(new StringBuilder(), null));
        assertEquals("format", format.getMessage());
    }

    @Test
    void flushDelegatesOnlyToFlushableAppendables() throws IOException {
        final RecordingAppendable out = new RecordingAppendable();
        new CSVPrinter(out, CSVFormat.DEFAULT).flush();
        assertTrue(out.flushed);

        new CSVPrinter(new StringBuilder(), CSVFormat.DEFAULT).flush();
    }

    @Test
    void closeWithoutFlushLeavesAppendableUnflushedButClosed() throws IOException {
        final RecordingAppendable out = new RecordingAppendable();
        new CSVPrinter(out, CSVFormat.DEFAULT).close();
        assertFalse(out.flushed);
        assertTrue(out.closed);
    }

    @Test
    void closeWithFlushFlushesBeforeClosing() throws IOException {
        final RecordingAppendable out = new RecordingAppendable();
        new CSVPrinter(out, CSVFormat.DEFAULT).close(true);
        assertTrue(out.flushed);
        assertTrue(out.closed);
    }

    @Test
    void autoFlushFlushesOnClose() throws IOException {
        final RecordingAppendable out = new RecordingAppendable();
        new CSVPrinter(out, CSVFormat.DEFAULT.withAutoFlush(true)).close();
        assertTrue(out.flushed);
        assertTrue(out.closed);
    }

    @Test
    void closeOfNonCloseableAppendableSucceeds() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT);
        printer.printRecord("ok");
        printer.close();
        assertEquals("ok\r\n", sb.toString());
    }

    @Test
    void streamOfValuesPrintsOneRecordPerElement() throws IOException {
        final List<String> records = Collections.singletonList("single");
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, CSVFormat.DEFAULT).printRecords(records.stream());
        assertEquals("single\r\n", sb.toString());
    }

    /**
     * Fails if the printer's lock was left held after a call: a second thread then cannot finish its own write.
     */
    private static void assertLockReleased(final CSVPrinter printer) throws InterruptedException {
        final Thread probe = new Thread(() -> {
            try {
                printer.print("probe");
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        probe.setDaemon(true);
        probe.start();
        probe.join(TimeUnit.SECONDS.toMillis(10));
        assertFalse(probe.isAlive(), "printer lock was not released");
    }

    @Test
    void publicMethodsReleaseLock() throws Exception {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setCommentMarker('#').get();

        final CSVPrinter print = new CSVPrinter(new StringBuilder(), format);
        print.print("a");
        assertLockReleased(print);

        final CSVPrinter comment = new CSVPrinter(new StringBuilder(), format);
        comment.printComment("c");
        assertLockReleased(comment);

        final CSVPrinter newline = new CSVPrinter(new StringBuilder(), format);
        newline.println();
        assertLockReleased(newline);

        final CSVPrinter headers = new CSVPrinter(new StringBuilder(), format);
        final ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.getMetaData()).thenReturn(metaData("c1"));
        headers.printHeaders(resultSet);
        assertLockReleased(headers);

        final CSVPrinter iterable = new CSVPrinter(new StringBuilder(), format);
        iterable.printRecord(Arrays.asList("a"));
        assertLockReleased(iterable);

        final CSVPrinter stream = new CSVPrinter(new StringBuilder(), format);
        stream.printRecord(Stream.of("a"));
        assertLockReleased(stream);

        final CSVPrinter rows = new CSVPrinter(new StringBuilder(), format);
        final ResultSet row = mock(ResultSet.class);
        when(row.getMetaData()).thenReturn(metaData("c1"));
        when(row.next()).thenReturn(true, false);
        when(row.getObject(1)).thenReturn("v");
        rows.printRecords(row);
        assertLockReleased(rows);
    }

    @Test
    void commentEndingWithCarriageReturnStartsNewCommentLine() throws IOException {
        final StringBuilder sb = new StringBuilder();
        new CSVPrinter(sb, CSVFormat.DEFAULT.builder().setCommentMarker('#').get()).printComment("a\r");
        assertEquals("# a\r\n# \r\n", sb.toString());
    }

    @Test
    void bareCarriageReturnInCommentStartsNewCommentLineWithoutSeparator() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT.builder().setCommentMarker('#').setRecordSeparator((String) null).get());
        printer.printComment("a\rb");
        assertEquals("# a# b", sb.toString());
    }
}
