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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.Flushable;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;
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

    /** An Appendable that records flush and close calls. */
    private static final class TrackingAppendable implements Appendable, Closeable, Flushable {
        final StringBuilder sb = new StringBuilder();
        int flushCount;
        int closeCount;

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
            flushCount++;
        }

        @Override
        public void close() {
            closeCount++;
        }
    }

    private static String print(final CSVFormat format, final Object... values) throws IOException {
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            printer.printRecord(values);
        }
        return out.toString();
    }

    @Test
    void printsSimpleRecordWithRecordSeparator() throws IOException {
        assertEquals("a,b\r\n", print(CSVFormat.DEFAULT, "a", "b"));
    }

    @Test
    void minimalQuotingOnlyWhenNeeded() throws IOException {
        assertEquals("plain\r\n", print(CSVFormat.DEFAULT, "plain"));
        assertEquals("\"a,b\"\r\n", print(CSVFormat.DEFAULT, "a,b"));
        assertEquals("\"a\"\"b\"\r\n", print(CSVFormat.DEFAULT, "a\"b"));
        assertEquals("\"a\nb\"\r\n", print(CSVFormat.DEFAULT, "a\nb"));
        assertEquals("\"a\rb\"\r\n", print(CSVFormat.DEFAULT, "a\rb"));
    }

    @Test
    void minimalQuotingForLeadingAndTrailingWhitespace() throws IOException {
        assertEquals("\" a\"\r\n", print(CSVFormat.DEFAULT, " a"));
        assertEquals("\"a \"\r\n", print(CSVFormat.DEFAULT, "a "));
        assertEquals("\"\t\"\r\n", print(CSVFormat.DEFAULT, "\t"));
    }

    @Test
    void minimalQuotingForCommentMarkerAtStart() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withCommentMarker('#');
        assertEquals("\"#x\",y\r\n", print(format, "#x", "y"));
        assertEquals("a#b\r\n", print(format, "a#b"));
    }

    @Test
    void minimalQuotingOfEmptyValues() throws IOException {
        assertEquals("\"\",x\r\n", print(CSVFormat.DEFAULT, "", "x"));
        assertEquals("x,\r\n", print(CSVFormat.DEFAULT, "x", ""));
    }

    @Test
    void nullWithoutNullStringPrintsEmpty() throws IOException {
        assertEquals("\"\",x\r\n", print(CSVFormat.DEFAULT, null, "x"));
        assertEquals("x,\r\n", print(CSVFormat.DEFAULT, "x", null));
    }

    @Test
    void nullUsesNullStringWhenConfigured() throws IOException {
        assertEquals("NULL,x\r\n", print(CSVFormat.DEFAULT.withNullString("NULL"), null, "x"));
    }

    @Test
    void nullWithoutQuotingPrintsEmpty() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuote((Character) null).get();
        assertEquals(",x\r\n", print(format, null, "x"));
    }

    @Test
    void quoteModeAllQuotesEveryValue() throws IOException {
        assertEquals("\"a\",\"1\"\r\n", print(CSVFormat.DEFAULT.withQuoteMode(QuoteMode.ALL), "a", 1));
    }

    @Test
    void quoteModeAllNonNullQuotesNonNullValues() throws IOException {
        assertEquals("\"a\",\r\n", print(CSVFormat.DEFAULT.withQuoteMode(QuoteMode.ALL_NON_NULL), "a", null));
    }

    @Test
    void quoteModeNonNumericQuotesOnlyNonNumbers() throws IOException {
        assertEquals("\"a\",1,2.5\r\n", print(CSVFormat.DEFAULT.withQuoteMode(QuoteMode.NON_NUMERIC), "a", 1, 2.5));
    }

    @Test
    void quoteModeNullFallsBackToMinimal() throws IOException {
        assertEquals("\"a,b\"\r\n", print(CSVFormat.DEFAULT.withQuoteMode(null), "a,b"));
    }

    @Test
    void quoteModeNoneEscapesSpecialCharacters() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NONE).setEscape('\\').get();
        assertEquals("a\\,b,c\\nd\\re\\\\\r\n", print(format, "a,b", "c\nd\re\\"));
    }

    @Test
    void escapeCharacterWithoutQuotesEscapesOnlyDelimiterAndSpecialCharacters() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').get();
        assertEquals("a\\,b\"c\r\n", print(format, "a,b\"c"));
    }

    @Test
    void escapesMultiCharacterDelimiter() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("::").setQuote((Character) null).setEscape('\\').get();
        assertEquals("a\\:\\:b::c\r\n", print(format, "a::b", "c"));
    }

    @Test
    void escapesCommentMarkerAtStartOfValue() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setCommentMarker('#').setQuote((Character) null).setEscape('\\').get();
        assertEquals("\\#x\r\n", print(format, "#x"));
        assertEquals("a#b\r\n", print(format, "a#b"));
    }

    @Test
    void escapesReaderValueContent() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').get();
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            printer.print(new StringReader("a,b\n"));
        }
        assertEquals("a\\,b\\n", out.toString());
    }

    @Test
    void quotesReaderValueContent() throws IOException {
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT)) {
            printer.print(new StringReader("x\"y"));
        }
        assertEquals("\"x\"\"y\"", out.toString());
    }

    @Test
    void readerValueWithoutQuoteOrEscapeIsCopiedRaw() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuote((Character) null).get();
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            printer.print(new StringReader("x,y"));
        }
        assertEquals("x,y", out.toString());
    }

    @Test
    void readerValueInQuoteModeNoneUsesEscapes() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NONE).setEscape('\\').get();
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            printer.print(new StringReader("a,b"));
        }
        assertEquals("a\\,b", out.toString());
    }

    @Test
    void readerValueAfterDelimiterGetsDelimiterFirst() throws IOException {
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT)) {
            printer.print("x");
            printer.print(new StringReader("y"));
        }
        assertEquals("x,\"y\"", out.toString());
    }

    @Test
    void inputStreamValueIsBase64Encoded() throws IOException {
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT)) {
            printer.print("x");
            printer.print(new ByteArrayInputStream("hi".getBytes(StandardCharsets.US_ASCII)));
        }
        assertEquals("x,\"aGk=\"", out.toString());
    }

    @Test
    void inputStreamValueWithoutQuoteIsUnwrapped() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuote((Character) null).get();
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            printer.print(new ByteArrayInputStream("hi".getBytes(StandardCharsets.US_ASCII)));
        }
        assertEquals("aGk=", out.toString());
    }

    @Test
    void printRecordFromIterableAndStream() throws IOException {
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT)) {
            printer.printRecord(Arrays.asList("a", "b"));
            printer.printRecord(Stream.of("c", "d"));
            printer.printRecord(Stream.of("e", "f").parallel());
        }
        assertEquals("a,b\r\nc,d\r\ne,f\r\n", out.toString());
    }

    @Test
    void printRecordsWithMixedNestedValues() throws IOException {
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT)) {
            printer.printRecords("a", new Object[] { "b", "c" }, Arrays.asList("d"));
        }
        assertEquals("a\r\nb,c\r\nd\r\n", out.toString());
    }

    @Test
    void printRecordsFromIterableAndStream() throws IOException {
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT)) {
            printer.printRecords(Collections.singletonList(Arrays.asList("x", "y")));
            printer.printRecords(Stream.of(Arrays.asList("p", "q")));
        }
        assertEquals("x,y\r\np,q\r\n", out.toString());
    }

    @Test
    void printRecordsHonoursMaxRows() throws IOException {
        final StringWriter out = new StringWriter();
        final CSVFormat format = CSVFormat.DEFAULT.builder().setMaxRows(2).get();
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            printer.printRecords(Arrays.asList("a", "b", "c"));
            assertEquals(2, printer.getRecordCount());
        }
        assertEquals("a\r\nb\r\n", out.toString());
    }

    @Test
    void recordCountCountsPrintedRecordsNotValues() throws IOException {
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT)) {
            assertEquals(0, printer.getRecordCount());
            printer.print("a");
            printer.print("b");
            assertEquals(0, printer.getRecordCount());
            printer.printRecord("c");
            assertEquals(1, printer.getRecordCount());
        }
        assertEquals("a,b,c\r\n", out.toString());
    }

    @Test
    void publicPrintlnEndsLineWithoutCountingRecord() throws IOException {
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT)) {
            printer.print("a");
            printer.println();
            assertEquals(0, printer.getRecordCount());
        }
        assertEquals("a\r\n", out.toString());
    }

    @Test
    void printlnAddsTrailingDelimiterWhenConfigured() throws IOException {
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT.withTrailingDelimiter())) {
            printer.printRecord("a", "b");
        }
        assertEquals("a,b,\r\n", out.toString());
    }

    @Test
    void printlnWithoutRecordSeparatorWritesNothingExtra() throws IOException {
        final StringBuilder out = new StringBuilder();
        final CSVFormat format = CSVFormat.DEFAULT.builder().setRecordSeparator((String) null).get();
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            printer.printRecord("a", "b");
        }
        assertEquals("a,b", out.toString());
    }

    @Test
    void customRecordSeparatorIsUsed() throws IOException {
        assertEquals("a,b\n", print(CSVFormat.DEFAULT.withRecordSeparator('\n'), "a", "b"));
        assertEquals("a;b|", print(CSVFormat.DEFAULT.withDelimiter(';').withRecordSeparator("|"), "a", "b"));
    }

    @Test
    void printCommentWritesCommentLines() throws IOException {
        final StringWriter out = new StringWriter();
        final CSVFormat format = CSVFormat.DEFAULT.withCommentMarker('#');
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            printer.printComment("hello");
            printer.printComment("a\nb");
            printer.printComment("c\r\nd");
            printer.printComment("e\rf");
        }
        assertEquals("# hello\r\n# a\r\n# b\r\n# c\r\n# d\r\n# e\r\n# f\r\n", out.toString());
    }

    @Test
    void printCommentAfterValueStartsNewLine() throws IOException {
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT.withCommentMarker('#'))) {
            printer.print("x");
            printer.printComment("c");
        }
        assertEquals("x\r\n# c\r\n", out.toString());
    }

    @Test
    void printCommentIgnoredWithoutMarkerOrText() throws IOException {
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT)) {
            printer.printComment("ignored");
        }
        assertEquals("", out.toString());
        final StringWriter out2 = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out2, CSVFormat.DEFAULT.withCommentMarker('#'))) {
            printer.printComment(null);
        }
        assertEquals("", out2.toString());
    }

    @Test
    void headerIsWrittenOnConstruction() throws IOException {
        final StringWriter out = new StringWriter();
        final CSVFormat format = CSVFormat.DEFAULT.withHeader("h1", "h2");
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            printer.printRecord("a", "b");
            assertEquals(2, printer.getRecordCount());
        }
        assertEquals("h1,h2\r\na,b\r\n", out.toString());
    }

    @Test
    void headerIsSkippedWhenSkipHeaderRecordSet() throws IOException {
        final StringWriter out = new StringWriter();
        final CSVFormat format = CSVFormat.DEFAULT.withHeader("h1", "h2").withSkipHeaderRecord();
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            printer.printRecord("a", "b");
        }
        assertEquals("a,b\r\n", out.toString());
    }

    @Test
    void headerCommentsAreWrittenBeforeHeader() throws IOException {
        final StringWriter out = new StringWriter();
        final CSVFormat format = CSVFormat.DEFAULT.withCommentMarker('#').withHeaderComments("hc", "second").withHeader("h");
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            printer.printRecord("v");
        }
        assertEquals("# hc\r\n# second\r\nh\r\nv\r\n", out.toString());
    }

    @Test
    void printHeadersAndRecordsFromResultSet() throws SQLException, IOException {
        final ResultSet resultSet = mockResultSet(true);
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT)) {
            printer.printRecords(resultSet, true);
        }
        assertEquals("c1,c2\r\nx,y\r\n", out.toString());
    }

    @Test
    void printRecordsFromResultSetWithoutHeader() throws SQLException, IOException {
        final ResultSet resultSet = mockResultSet(true);
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT)) {
            printer.printRecords(resultSet, false);
            assertEquals(1, printer.getRecordCount());
        }
        assertEquals("x,y\r\n", out.toString());
    }

    @Test
    void printRecordsFromResultSetWritesClobAndBlob() throws SQLException, IOException {
        final Clob clob = mock(Clob.class);
        when(clob.getCharacterStream()).thenReturn(new StringReader("hi"));
        final Blob blob = mock(Blob.class);
        when(blob.getBinaryStream()).thenReturn(new ByteArrayInputStream("ab".getBytes(StandardCharsets.US_ASCII)));
        final ResultSet resultSet = mock(ResultSet.class);
        final ResultSetMetaData metaData = mock(ResultSetMetaData.class);
        when(resultSet.getMetaData()).thenReturn(metaData);
        when(metaData.getColumnCount()).thenReturn(3);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getObject(1)).thenReturn("x");
        when(resultSet.getObject(2)).thenReturn(clob);
        when(resultSet.getObject(3)).thenReturn(blob);
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT)) {
            printer.printRecords(resultSet);
        }
        assertEquals("x,\"hi\",\"YWI=\"\r\n", out.toString());
    }

    @Test
    void printRecordsFromResultSetStopsAtMaxRows() throws SQLException, IOException {
        final ResultSet resultSet = mockResultSet(true, true);
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT.builder().setMaxRows(1).get())) {
            printer.printRecords(resultSet);
        }
        assertEquals("x,y\r\n", out.toString());
    }

    @Test
    void printHeadersWritesOnlyHeaderRow() throws SQLException, IOException {
        final ResultSet resultSet = mockResultSet(false);
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT)) {
            printer.printHeaders(resultSet);
        }
        assertEquals("c1,c2\r\n", out.toString());
    }

    @Test
    void closeClosesAppendableAndFlushesWhenAutoFlush() throws IOException {
        final TrackingAppendable appendable = new TrackingAppendable();
        final CSVFormat format = CSVFormat.DEFAULT.withAutoFlush(true);
        try (CSVPrinter printer = new CSVPrinter(appendable, format)) {
            printer.print("a");
        }
        assertEquals(1, appendable.flushCount);
        assertEquals(1, appendable.closeCount);
    }

    @Test
    void closeWithoutAutoFlushDoesNotFlush() throws IOException {
        final TrackingAppendable appendable = new TrackingAppendable();
        final CSVPrinter printer = new CSVPrinter(appendable, CSVFormat.DEFAULT);
        printer.close();
        assertEquals(0, appendable.flushCount);
        assertEquals(1, appendable.closeCount);
    }

    @Test
    void closeWithFlushFlushesEvenWithoutAutoFlush() throws IOException {
        final TrackingAppendable appendable = new TrackingAppendable();
        final CSVPrinter printer = new CSVPrinter(appendable, CSVFormat.DEFAULT);
        printer.close(true);
        assertEquals(1, appendable.flushCount);
        assertEquals(1, appendable.closeCount);
    }

    @Test
    void closeOfNonCloseableAppendableIsNoOp() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT);
        printer.print("a");
        printer.close(true);
        assertEquals("a", sb.toString());
    }

    @Test
    void flushDelegatesOnlyToFlushableAppendable() throws IOException {
        final TrackingAppendable appendable = new TrackingAppendable();
        final CSVPrinter printer = new CSVPrinter(appendable, CSVFormat.DEFAULT);
        printer.flush();
        assertEquals(1, appendable.flushCount);
        new CSVPrinter(new StringBuilder(), CSVFormat.DEFAULT).flush();
    }

    @Test
    void getOutReturnsUnderlyingAppendable() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter printer = new CSVPrinter(sb, CSVFormat.DEFAULT);
        assertSame(sb, printer.getOut());
    }

    @Test
    void constructorRejectsNullArguments() {
        assertEquals("appendable", assertThrows(NullPointerException.class, () -> new CSVPrinter(null, CSVFormat.DEFAULT)).getMessage());
        assertEquals("format", assertThrows(NullPointerException.class, () -> new CSVPrinter(new StringBuilder(), null)).getMessage());
    }

    @Test
    void printRecordPropagatesAppendableFailure() {
        final Appendable failing = new Appendable() {
            @Override
            public Appendable append(final CharSequence csq) throws IOException {
                throw new IOException("write failed");
            }

            @Override
            public Appendable append(final CharSequence csq, final int start, final int end) throws IOException {
                throw new IOException("write failed");
            }

            @Override
            public Appendable append(final char c) throws IOException {
                throw new IOException("write failed");
            }
        };
        final IOException e = assertThrows(IOException.class, () -> {
            try (CSVPrinter printer = new CSVPrinter(failing, CSVFormat.DEFAULT)) {
                printer.printRecord("a");
            }
        });
        assertEquals("write failed", e.getMessage());
    }

    /**
     * Builds a ResultSet mock with two columns named c1 and c2. Each boolean in {@code nextResults} is returned by
     * successive calls to next(); a final false is always appended. Every row holds ("x", "y").
     */
    private static ResultSet mockResultSet(final boolean... nextResults) throws SQLException {
        final ResultSet resultSet = mock(ResultSet.class);
        final ResultSetMetaData metaData = mock(ResultSetMetaData.class);
        when(resultSet.getMetaData()).thenReturn(metaData);
        when(metaData.getColumnCount()).thenReturn(2);
        when(metaData.getColumnLabel(1)).thenReturn("c1");
        when(metaData.getColumnLabel(2)).thenReturn("c2");
        final Boolean[] results = new Boolean[nextResults.length + 1];
        for (int i = 0; i < nextResults.length; i++) {
            results[i] = nextResults[i];
        }
        results[nextResults.length] = false;
        when(resultSet.next()).thenReturn(results[0], Arrays.copyOfRange(results, 1, results.length));
        when(resultSet.getObject(1)).thenReturn("x");
        when(resultSet.getObject(2)).thenReturn("y");
        return resultSet;
    }

    @Test
    void printCommentEndingInCarriageReturnStartsAnotherCommentLine() throws IOException {
        final StringWriter out = new StringWriter();
        try (CSVPrinter printer = new CSVPrinter(out, CSVFormat.DEFAULT.withCommentMarker('#'))) {
            printer.printComment("x\r");
        }
        assertEquals("# x\r\n# \r\n", out.toString());
    }

    @Test
    void printCommentOmitsSeparatorsWhenRecordSeparatorIsNull() throws IOException {
        final StringBuilder out = new StringBuilder();
        final CSVFormat format = CSVFormat.DEFAULT.builder().setCommentMarker('#').setRecordSeparator((String) null).get();
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            printer.printComment("x\ny");
        }
        assertEquals("# x# y", out.toString());
    }

    private static boolean lockHeld(final CSVPrinter printer) throws Exception {
        final java.lang.reflect.Field field = CSVPrinter.class.getDeclaredField("lock");
        field.setAccessible(true);
        return ((java.util.concurrent.locks.ReentrantLock) field.get(printer)).isLocked();
    }

    @Test
    void publicMethodsReleaseTheLock() throws Exception {
        final CSVPrinter printer = new CSVPrinter(new StringBuilder(), CSVFormat.DEFAULT);
        printer.print("a");
        assertFalse(lockHeld(printer));
        printer.println();
        assertFalse(lockHeld(printer));
        printer.printComment("c");
        assertFalse(lockHeld(printer));
        printer.printRecord("x", "y");
        assertFalse(lockHeld(printer));
        printer.printRecords(Arrays.asList(Arrays.asList("p", "q")));
        assertFalse(lockHeld(printer));
        printer.flush();
        assertFalse(lockHeld(printer));
    }
}
