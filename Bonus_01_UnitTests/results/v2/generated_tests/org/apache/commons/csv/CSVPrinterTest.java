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
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CSVPrinterTest {

    private static String print(final CSVFormat f, final Object... values) throws IOException {
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, f)) {
            p.printRecord(values);
        }
        return w.toString();
    }

    private static final CSVFormat LF = CSVFormat.DEFAULT.builder().setRecordSeparator("\n").get();

    @Test
    void constructorRequiresArguments() {
        assertEquals("appendable", assertThrows(NullPointerException.class, () -> new CSVPrinter(null, CSVFormat.DEFAULT)).getMessage());
        assertEquals("format", assertThrows(NullPointerException.class, () -> new CSVPrinter(new StringWriter(), null)).getMessage());
    }

    @Test
    void headerIsPrinted() throws IOException {
        assertEquals("a,b\n1,2\n", print(LF.builder().setHeader("a", "b").get(), 1, 2));
        assertEquals("1,2\n", print(LF.builder().setHeader("a", "b").setSkipHeaderRecord(true).get(), 1, 2));
    }

    @Test
    void headerCommentsPrinted() throws IOException {
        final CSVFormat f = LF.builder().setCommentMarker('#').setHeaderComments("line1", "line2").setHeader("h").get();
        assertEquals("# line1\n# line2\nh\nv\n", print(f, "v"));
    }

    @Test
    void headerCommentsIgnoredWithoutMarker() throws IOException {
        assertEquals("v\n", print(LF.builder().setHeaderComments("x").get(), "v"));
    }

    @Test
    void recordCountAndAccessors() throws IOException {
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, LF)) {
            assertSame(w, p.getOut());
            assertEquals(0, p.getRecordCount());
            p.printRecord("a");
            assertEquals(1, p.getRecordCount());
            p.printRecord(Arrays.asList("b", "c"));
            p.printRecord(Stream.of("d"));
            assertEquals(3, p.getRecordCount());
            p.print("x");
            p.println();
            assertEquals(3, p.getRecordCount());
        }
        assertEquals("a\nb,c\nd\nx\n", w.toString());
    }

    @Test
    void printValueTypes() throws IOException {
        assertEquals("1,2.5,true,,x\n", print(LF, 1, 2.5, true, null, "x"));
    }

    @Test
    void parallelStreamUsesRaw() throws IOException {
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, LF)) {
            p.printRecord(Stream.of("a", "b", "c").parallel());
        }
        assertEquals("a,b,c\n", w.toString());
    }

    @Test
    void printRecordsVariants() throws IOException {
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, LF)) {
            p.printRecords(new Object[] {"a", "b"}, Arrays.asList("c", "d"), "e");
            p.printRecords(Arrays.asList(new Object[] {"f"}, Collections.singletonList("g")));
            p.printRecords(Stream.of("h", Arrays.asList("i", "j")));
        }
        assertEquals("a,b\nc,d\ne\nf\ng\nh\ni,j\n", w.toString());
    }

    @Test
    void printRecordsRespectsMaxRows() throws IOException {
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, LF.builder().setMaxRows(2).get())) {
            p.printRecords("a", "b", "c");
        }
        assertEquals("a\nb\n", w.toString());
    }

    @Test
    void printCommentVariants() throws IOException {
        final CSVFormat f = LF.builder().setCommentMarker('#').get();
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, f)) {
            p.printComment("hello");
            p.printComment(null);
            p.printComment("a\nb\r\nc\rd");
            p.print("x");
            p.printComment("after");
            p.printRecord("y");
        }
        assertEquals("# hello\n# a\n# b\n# c\n# d\nx\n# after\ny\n", w.toString());
    }

    @Test
    void printCommentWithoutMarkerDoesNothing() throws IOException {
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, LF)) {
            p.printComment("hello");
        }
        assertEquals("", w.toString());
    }

    @Test
    void printCommentWithoutRecordSeparator() throws IOException {
        final CSVFormat f = LF.builder().setCommentMarker('#').setRecordSeparator((String) null).get();
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, f)) {
            p.printComment("a\nb");
        }
        assertEquals("# a# b", w.toString());
    }

    @Test
    void printCommentLoneCrAtEnd() throws IOException {
        final CSVFormat f = LF.builder().setCommentMarker('#').get();
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, f)) {
            p.printComment("a\r");
        }
        assertEquals("# a\n# \n", w.toString());
    }

    @Test
    void flushAndCloseBehaviour() throws IOException {
        final int[] flushes = {0};
        final int[] closes = {0};
        final class W implements Appendable, Flushable, Closeable {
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
            public void flush() {
                flushes[0]++;
            }

            @Override
            public void close() {
                closes[0]++;
            }
        }
        CSVPrinter p = new CSVPrinter(new W(), LF);
        p.close();
        assertEquals(0, flushes[0]);
        assertEquals(1, closes[0]);
        p = new CSVPrinter(new W(), LF);
        p.close(true);
        assertEquals(1, flushes[0]);
        assertEquals(2, closes[0]);
        p = new CSVPrinter(new W(), LF.builder().setAutoFlush(true).get());
        p.close();
        assertEquals(2, flushes[0]);
        p.flush();
        assertEquals(3, flushes[0]);
    }

    @Test
    void flushNonFlushableAndCloseNonCloseable() throws IOException {
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, LF);
        p.flush();
        p.printRecord("a");
        p.close(true);
        assertEquals("a\n", sb.toString());
    }

    @Test
    void trailingDelimiter() throws IOException {
        assertEquals("a,b,\n", print(LF.builder().setTrailingDelimiter(true).get(), "a", "b"));
    }

    @Test
    void noRecordSeparator() throws IOException {
        assertEquals("a,b", print(LF.builder().setRecordSeparator((String) null).get(), "a", "b"));
    }

    @Test
    void quoteModes() throws IOException {
        assertEquals("\"a\",\"1\",\n", print(LF.builder().setQuoteMode(QuoteMode.ALL).get(), "a", 1, null));
        assertEquals("\"a\",\"1\",\n", print(LF.builder().setQuoteMode(QuoteMode.ALL_NON_NULL).get(), "a", 1, null));
        assertEquals("\"a\",1,\n", print(LF.builder().setQuoteMode(QuoteMode.NON_NUMERIC).get(), "a", 1, null));
        assertEquals("a,1,\n", print(LF.builder().setQuoteMode(QuoteMode.MINIMAL).get(), "a", 1, null));
    }

    @Test
    void quoteModeAllWithNullString() throws IOException {
        assertEquals("\"N\",\"a\"\n", print(LF.builder().setQuoteMode(QuoteMode.ALL).setNullString("N").get(), null, "a"));
        assertEquals("N,a\n", print(LF.builder().setNullString("N").get(), null, "a"));
    }

    @Test
    void quoteModeNone() throws IOException {
        final CSVFormat f = LF.builder().setQuoteMode(QuoteMode.NONE).setEscape('\\').get();
        assertEquals("a\\,b,c\\\\d,e\\\"f,g\\nh\n", print(f, "a,b", "c\\d", "e\"f", "g\nh"));
    }

    @Test
    void minimalQuoting() throws IOException {
        assertEquals("a,\"b,c\",\"d\"\"e\",\"f\ng\",\"h\ri\"\n", print(LF, "a", "b,c", "d\"e", "f\ng", "h\ri"));
        assertEquals("\"\",x\n", print(LF, "", "x"));
        assertEquals("x,\n", print(LF, "x", ""));
        assertEquals("\" a\",\"a \",\"\ta\",a b\n", print(LF, " a", "a ", "\ta", "a b"));
        assertEquals("\"#a\",\"!a\",\"\u0001a\",a#\n", print(LF, "#a", "!a", "\u0001a", "a#"));
        assertEquals("\"\u0001\",\"a\u0001\"\n", print(LF, "\u0001", "a\u0001"));
    }

    @Test
    void minimalQuotingBoundaries() throws IOException {
        // '#' is the limit of "c <= COMMENT"; '$' is just above it.
        assertEquals("\"#\",$,\"\"\"\"\n", print(LF, "#", "$", "\""));
        assertEquals("a$,\"a \"\n", print(LF, "a$", "a "));
    }

    @Test
    void minimalQuotingWithCommentMarker() throws IOException {
        final CSVFormat f = LF.builder().setCommentMarker('%').get();
        assertEquals("\"%a\",a%\n", print(f, "%a", "a%"));
    }

    @Test
    void minimalQuotingEscapeChar() throws IOException {
        final CSVFormat f = LF.builder().setEscape('\\').get();
        assertEquals("\"a\\\\b\",\"c\\\"d\"\n", print(f, "a\\b", "c\"d"));
    }

    @Test
    void multiCharDelimiterQuoting() throws IOException {
        final CSVFormat f = LF.builder().setDelimiter("||").get();
        assertEquals("a||\"b||c\"||d|e||\"f|\"\n", print(f, "a", "b||c", "d|e", "f|"));
    }

    @Test
    void escapeWithoutQuote() throws IOException {
        final CSVFormat f = LF.builder().setQuote(null).setEscape('\\').get();
        assertEquals("a\\,b,c\\\\d,e\\nf,g\\rh\n", print(f, "a,b", "c\\d", "e\nf", "g\rh"));
    }

    @Test
    void escapeCommentMarkerOnlyAtStart() throws IOException {
        final CSVFormat f = LF.builder().setQuote(null).setEscape('\\').setCommentMarker('#').get();
        assertEquals("\\#a,a#b\n", print(f, "#a", "a#b"));
    }

    @Test
    void escapeQuoteCharWhenQuoteSetViaNone() throws IOException {
        final CSVFormat f = LF.builder().setQuoteMode(QuoteMode.NONE).setEscape('\\').get();
        assertEquals("a\\\"b\n", print(f, "a\"b"));
    }

    @Test
    void escapeMultiCharDelimiter() throws IOException {
        final CSVFormat f = LF.builder().setQuote(null).setEscape('\\').setDelimiter("::").get();
        assertEquals("a\\:\\:b::c\n", print(f, "a::b", "c"));
    }

    @Test
    void escapeDelimiterPrefixAtEnd() throws IOException {
        final CSVFormat f = LF.builder().setQuote(null).setEscape('\\').setDelimiter("::").get();
        assertEquals("a\\:::b\n", print(f, "a:", "b"));
    }

    @Test
    void noQuoteNoEscape() throws IOException {
        final CSVFormat f = LF.builder().setQuote(null).get();
        assertEquals("a,b\"c,d\n", print(f, "a", "b\"c", "d"));
    }

    @Test
    void nullWithQuoteMinimalFirstFieldIsQuoted() throws IOException {
        assertEquals("\"\",a\n", print(LF, null, "a"));
        assertEquals("a,\n", print(LF, "a", null));
        assertEquals("a,\n", print(LF.builder().setQuoteMode(QuoteMode.MINIMAL).get(), "a", null));
        assertEquals(",a\n", print(LF.builder().setQuote(null).get(), null, "a"));
        assertEquals(",\"a\"\n", print(LF.builder().setQuoteMode(QuoteMode.ALL_NON_NULL).get(), null, "a"));
    }

    @Test
    void trimOnPrint() throws IOException {
        assertEquals("a,b\n", print(LF.builder().setTrim(true).get(), "  a ", "\tb\n"));
        assertEquals("\" a \"\n", print(LF, " a "));
    }

    @Test
    void printReader() throws IOException {
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, LF)) {
            p.printRecord("a", new StringReader("b\"c,d"), "e");
        }
        assertEquals("a,\"b\"\"c,d\",e\n", w.toString());
    }

    @Test
    void printReaderVariants() throws IOException {
        assertEquals("x,b\\,c\\n\n", print(LF.builder().setQuote(null).setEscape('\\').get(), "x", new StringReader("b,c\n")));
        assertEquals("x,b,c\n", print(LF.builder().setQuote(null).get(), "x", new StringReader("b,c")));
        final StringBuilder sb = new StringBuilder();
        final CSVPrinter p = new CSVPrinter(sb, LF.builder().setQuote(null).get());
        p.printRecord("x", new StringReader("b,c"));
        assertEquals("x,b,c\n", sb.toString());
        assertEquals("\\,a\n", print(LF.builder().setQuote(null).setEscape('\\').get(), new StringReader(",a")));
        assertEquals("a\\\\b\n", print(LF.builder().setQuote(null).setEscape('\\').get(), new StringReader("a\\b")));
    }

    @Test
    void printReaderQuoteModeNoneAndEscape() throws IOException {
        final CSVFormat f = LF.builder().setQuoteMode(QuoteMode.NONE).setEscape('\\').get();
        assertEquals("a\\\"b\\,c\n", print(f, new StringReader("a\"b,c")));
        final CSVFormat g = LF.builder().setEscape('\\').get();
        assertEquals("\"a\\\\b\"\"\"\n", print(g, new StringReader("a\\b\"")));
    }

    @Test
    void printInputStreamBase64() throws IOException {
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, LF)) {
            p.printRecord("a", new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));
        }
        assertEquals("a,\"aGVsbG8=\"\n", w.toString());
        assertEquals("aGVsbG8=\n", print(LF.builder().setQuote(null).get(), new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8))));
    }

    @Test
    void printToFileAndPath(@TempDir final Path dir) throws IOException {
        final Path path = dir.resolve("o.csv");
        try (CSVPrinter p = LF.print(path, StandardCharsets.UTF_8)) {
            p.printRecord("a", "b");
        }
        assertEquals("a,b\n", new String(Files.readAllBytes(path), StandardCharsets.UTF_8));
        final Path path2 = dir.resolve("o2.csv");
        try (CSVPrinter p = LF.print(path2.toFile(), StandardCharsets.UTF_8)) {
            p.printRecord("c");
        }
        assertEquals("c\n", new String(Files.readAllBytes(path2), StandardCharsets.UTF_8));
    }


    @Test
    void formatMethod() {
        assertEquals("a,\"b,c\",1", LF.format("a", "b,c", 1));
        assertEquals("a,b", LF.builder().setRecordSeparator((String) null).get().format("a", "b"));
        assertEquals("a,b", CSVFormat.DEFAULT.format("a", "b"));
    }

    @Test
    void resultSetPrinting() throws SQLException, IOException {
        final ResultSet rs = mock(ResultSet.class);
        final ResultSetMetaData md = mock(ResultSetMetaData.class);
        when(rs.getMetaData()).thenReturn(md);
        when(md.getColumnCount()).thenReturn(2);
        when(md.getColumnLabel(1)).thenReturn("c1");
        when(md.getColumnLabel(2)).thenReturn("c2");
        when(rs.next()).thenReturn(true, true, false);
        when(rs.getObject(1)).thenReturn("a", "c");
        when(rs.getObject(2)).thenReturn(1, 2);
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, LF)) {
            p.printRecords(rs, true);
        }
        assertEquals("c1,c2\na,1\nc,2\n", w.toString());
    }

    @Test
    void resultSetNoHeaderAndMaxRows() throws SQLException, IOException {
        final ResultSet rs = mock(ResultSet.class);
        final ResultSetMetaData md = mock(ResultSetMetaData.class);
        when(rs.getMetaData()).thenReturn(md);
        when(md.getColumnCount()).thenReturn(1);
        when(rs.next()).thenReturn(true, true, true, false);
        when(rs.getObject(1)).thenReturn("a", "b", "c");
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, LF.builder().setMaxRows(2).get())) {
            p.printRecords(rs, false);
        }
        assertEquals("a\nb\n", w.toString());
    }

    @Test
    void resultSetClobAndBlob() throws SQLException, IOException {
        final ResultSet rs = mock(ResultSet.class);
        final ResultSetMetaData md = mock(ResultSetMetaData.class);
        final Clob clob = mock(Clob.class);
        final Blob blob = mock(Blob.class);
        when(clob.getCharacterStream()).thenReturn(new StringReader("clob,text"));
        when(blob.getBinaryStream()).thenReturn(new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));
        when(rs.getMetaData()).thenReturn(md);
        when(md.getColumnCount()).thenReturn(2);
        when(rs.next()).thenReturn(true, false);
        when(rs.getObject(1)).thenReturn(clob);
        when(rs.getObject(2)).thenReturn(blob);
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, LF)) {
            p.printRecords(rs);
        }
        assertEquals("\"clob,text\",\"aGVsbG8=\"\n", w.toString());
    }

    @Test
    void printHeadersFromResultSet() throws SQLException, IOException {
        final ResultSet rs = mock(ResultSet.class);
        final ResultSetMetaData md = mock(ResultSetMetaData.class);
        when(rs.getMetaData()).thenReturn(md);
        when(md.getColumnCount()).thenReturn(2);
        when(md.getColumnLabel(1)).thenReturn("x");
        when(md.getColumnLabel(2)).thenReturn("y");
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, LF)) {
            p.printHeaders(rs);
            assertEquals(0, p.getRecordCount());
        }
        assertEquals("x,y\n", w.toString());
    }

    @Test
    void roundTrip() throws IOException {
        final Object[] values = {"a", "b,c", "d\"e", "f\ng", "", " h ", "#i"};
        final String text = print(CSVFormat.DEFAULT, values);
        try (CSVParser parser = CSVParser.parse(text, CSVFormat.DEFAULT)) {
            assertEquals(Arrays.asList("a", "b,c", "d\"e", "f\ng", "", " h ", "#i"), parser.nextRecord().toList());
        }
    }

    @Test
    void roundTripEscaped() throws IOException {
        final CSVFormat f = CSVFormat.MYSQL;
        final String text = print(f, "a\tb", "c\\d", null, "e\nf");
        try (CSVParser parser = CSVParser.parse(text, f)) {
            assertEquals(Arrays.asList("a\tb", "c\\d", null, "e\nf"), parser.nextRecord().toList());
        }
    }

    @Test
    void printerIsNotNewRecordAfterPrint() throws IOException {
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = new CSVPrinter(w, LF)) {
            p.print(null);
            p.print(null);
            p.println();
        }
        assertEquals("\"\",\n", w.toString());
        assertFalse(w.toString().isEmpty());
    }
}
