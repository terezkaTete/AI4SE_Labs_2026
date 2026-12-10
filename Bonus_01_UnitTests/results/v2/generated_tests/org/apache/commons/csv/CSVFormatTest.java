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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;

@SuppressWarnings("deprecation")
class CSVFormatTest {

    enum Hdr {
        FIRST, SECOND
    }

    @Test
    void defaultValues() {
        final CSVFormat f = CSVFormat.DEFAULT;
        assertEquals(',', f.getDelimiter());
        assertEquals(",", f.getDelimiterString());
        assertArrayEquals(new char[] {','}, f.getDelimiterCharArray());
        assertEquals(Character.valueOf('"'), f.getQuoteCharacter());
        assertTrue(f.isQuoteCharacterSet());
        assertNull(f.getEscapeCharacter());
        assertFalse(f.isEscapeCharacterSet());
        assertEquals(0, f.getEscapeChar());
        assertNull(f.getCommentMarker());
        assertFalse(f.isCommentMarkerSet());
        assertEquals("\r\n", f.getRecordSeparator());
        assertTrue(f.getIgnoreEmptyLines());
        assertFalse(f.getIgnoreHeaderCase());
        assertFalse(f.getIgnoreSurroundingSpaces());
        assertFalse(f.getAllowMissingColumnNames());
        assertFalse(f.getAutoFlush());
        assertFalse(f.getLenientEof());
        assertFalse(f.getTrailingData());
        assertFalse(f.getTrailingDelimiter());
        assertFalse(f.getTrim());
        assertFalse(f.getSkipHeaderRecord());
        assertNull(f.getHeader());
        assertNull(f.getHeaderComments());
        assertNull(f.getNullString());
        assertFalse(f.isNullStringSet());
        assertNull(f.getQuoteMode());
        assertEquals(0, f.getMaxRows());
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, f.getDuplicateHeaderMode());
        assertTrue(f.getAllowDuplicateHeaderNames());
    }

    @Test
    void predefinedFormats() {
        assertEquals("Delimiter=<,> QuoteChar=<\"> RecordSeparator=<\r\n> EmptyLines:ignored SkipHeaderRecord:false", CSVFormat.DEFAULT.toString());
        assertFalse(CSVFormat.EXCEL.getIgnoreEmptyLines());
        assertTrue(CSVFormat.EXCEL.getAllowMissingColumnNames());
        assertTrue(CSVFormat.EXCEL.getTrailingData());
        assertTrue(CSVFormat.EXCEL.getLenientEof());
        assertEquals('|', CSVFormat.INFORMIX_UNLOAD.getDelimiter());
        assertEquals(Character.valueOf('\\'), CSVFormat.INFORMIX_UNLOAD.getEscapeCharacter());
        assertEquals("\n", CSVFormat.INFORMIX_UNLOAD.getRecordSeparator());
        assertEquals("\n", CSVFormat.INFORMIX_UNLOAD_CSV.getRecordSeparator());
        assertEquals(QuoteMode.MINIMAL, CSVFormat.MONGODB_CSV.getQuoteMode());
        assertEquals('\t', CSVFormat.MONGODB_TSV.getDelimiter());
        assertEquals('\t', CSVFormat.MYSQL.getDelimiter());
        assertNull(CSVFormat.MYSQL.getQuoteCharacter());
        assertEquals("\\N", CSVFormat.MYSQL.getNullString());
        assertEquals(QuoteMode.ALL_NON_NULL, CSVFormat.MYSQL.getQuoteMode());
        assertTrue(CSVFormat.ORACLE.getTrim());
        assertEquals(System.lineSeparator(), CSVFormat.ORACLE.getRecordSeparator());
        assertEquals("", CSVFormat.POSTGRESQL_CSV.getNullString());
        assertNull(CSVFormat.POSTGRESQL_CSV.getEscapeCharacter());
        assertEquals('\t', CSVFormat.POSTGRESQL_TEXT.getDelimiter());
        assertNull(CSVFormat.POSTGRESQL_TEXT.getQuoteCharacter());
        assertFalse(CSVFormat.RFC4180.getIgnoreEmptyLines());
        assertEquals('\t', CSVFormat.TDF.getDelimiter());
        assertTrue(CSVFormat.TDF.getIgnoreSurroundingSpaces());
    }

    @Test
    void predefinedEnum() {
        assertEquals(12, CSVFormat.Predefined.values().length);
        assertSame(CSVFormat.DEFAULT, CSVFormat.Predefined.Default.getFormat());
        assertSame(CSVFormat.EXCEL, CSVFormat.Predefined.Excel.getFormat());
        assertSame(CSVFormat.INFORMIX_UNLOAD, CSVFormat.Predefined.InformixUnload.getFormat());
        assertSame(CSVFormat.INFORMIX_UNLOAD_CSV, CSVFormat.Predefined.InformixUnloadCsv.getFormat());
        assertSame(CSVFormat.MONGODB_CSV, CSVFormat.Predefined.MongoDBCsv.getFormat());
        assertSame(CSVFormat.MONGODB_TSV, CSVFormat.Predefined.MongoDBTsv.getFormat());
        assertSame(CSVFormat.MYSQL, CSVFormat.Predefined.MySQL.getFormat());
        assertSame(CSVFormat.ORACLE, CSVFormat.Predefined.Oracle.getFormat());
        assertSame(CSVFormat.POSTGRESQL_CSV, CSVFormat.Predefined.PostgreSQLCsv.getFormat());
        assertSame(CSVFormat.POSTGRESQL_TEXT, CSVFormat.Predefined.PostgreSQLText.getFormat());
        assertSame(CSVFormat.RFC4180, CSVFormat.Predefined.RFC4180.getFormat());
        assertSame(CSVFormat.TDF, CSVFormat.Predefined.TDF.getFormat());
        assertSame(CSVFormat.TDF, CSVFormat.valueOf("TDF"));
        assertThrows(IllegalArgumentException.class, () -> CSVFormat.valueOf("nope"));
    }

    @Test
    void newFormat() {
        final CSVFormat f = CSVFormat.newFormat(';');
        assertEquals(';', f.getDelimiter());
        assertNull(f.getQuoteCharacter());
        assertNull(f.getRecordSeparator());
        assertFalse(f.getIgnoreEmptyLines());
        assertNull(f.getDuplicateHeaderMode());
    }

    @Test
    void builderSettersAndGetters() {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setAllowMissingColumnNames(true).setAutoFlush(true).setCommentMarker('#')
                .setDelimiter(";").setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).setEscape('\\').setHeader("a", "b")
                .setHeaderComments("c1", "c2").setIgnoreEmptyLines(false).setIgnoreHeaderCase(true).setIgnoreSurroundingSpaces(true)
                .setLenientEof(true).setMaxRows(5).setNullString("NIL").setQuote('\'').setQuoteMode(QuoteMode.ALL).setRecordSeparator('\n')
                .setSkipHeaderRecord(true).setTrailingData(true).setTrailingDelimiter(true).setTrim(true).get();
        assertTrue(f.getAllowMissingColumnNames());
        assertTrue(f.getAutoFlush());
        assertEquals(Character.valueOf('#'), f.getCommentMarker());
        assertTrue(f.isCommentMarkerSet());
        assertEquals(";", f.getDelimiterString());
        assertEquals(DuplicateHeaderMode.DISALLOW, f.getDuplicateHeaderMode());
        assertFalse(f.getAllowDuplicateHeaderNames());
        assertEquals(Character.valueOf('\\'), f.getEscapeCharacter());
        assertEquals('\\', f.getEscapeChar());
        assertArrayEquals(new String[] {"a", "b"}, f.getHeader());
        assertArrayEquals(new String[] {"c1", "c2"}, f.getHeaderComments());
        assertFalse(f.getIgnoreEmptyLines());
        assertTrue(f.getIgnoreHeaderCase());
        assertTrue(f.getIgnoreSurroundingSpaces());
        assertTrue(f.getLenientEof());
        assertEquals(5, f.getMaxRows());
        assertEquals("NIL", f.getNullString());
        assertTrue(f.isNullStringSet());
        assertEquals(Character.valueOf('\''), f.getQuoteCharacter());
        assertEquals(QuoteMode.ALL, f.getQuoteMode());
        assertEquals("\n", f.getRecordSeparator());
        assertTrue(f.getSkipHeaderRecord());
        assertTrue(f.getTrailingData());
        assertTrue(f.getTrailingDelimiter());
        assertTrue(f.getTrim());
    }

    @Test
    void builderCopyKeepsAllValues() {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setAllowMissingColumnNames(true).setAutoFlush(true).setCommentMarker('#')
                .setDelimiter(";").setEscape('\\').setHeader("a").setHeaderComments("c").setIgnoreEmptyLines(false).setIgnoreHeaderCase(true)
                .setIgnoreSurroundingSpaces(true).setLenientEof(true).setMaxRows(5).setNullString("N").setQuoteMode(QuoteMode.ALL)
                .setSkipHeaderRecord(true).setTrailingData(true).setTrailingDelimiter(true).setTrim(true)
                .setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).get();
        assertEquals(f, f.builder().get());
        assertEquals(f, CSVFormat.Builder.create(f).get());
        assertEquals(f, f.builder().build());
        assertEquals(f.hashCode(), f.builder().get().hashCode());
        assertNotEquals(CSVFormat.DEFAULT, CSVFormat.Builder.create().setDelimiter(';').get());
        assertEquals(CSVFormat.DEFAULT, CSVFormat.Builder.create().get());
    }

    @Test
    void delimiterValidation() {
        assertEquals("The delimiter cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setDelimiter("a\nb")).getMessage());
        assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setDelimiter("a\rb"));
        assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setDelimiter('\n'));
        assertEquals("The delimiter cannot be empty",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setDelimiter("")).getMessage());
        assertThrows(NullPointerException.class, () -> CSVFormat.DEFAULT.builder().setDelimiter((String) null));
    }

    @Test
    void lineBreakCharsRejected() {
        assertEquals("The comment start marker character cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setCommentMarker('\n')).getMessage());
        assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setCommentMarker('\r'));
        assertEquals("The escape character cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setEscape('\n')).getMessage());
        assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setEscape('\r'));
        assertEquals("The quoteCharacter cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setQuote('\n')).getMessage());
        assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setQuote('\r'));
        assertNull(CSVFormat.DEFAULT.builder().setCommentMarker((Character) null).get().getCommentMarker());
        assertNull(CSVFormat.DEFAULT.builder().setEscape((Character) null).get().getEscapeCharacter());
        assertNull(CSVFormat.DEFAULT.builder().setQuote((Character) null).get().getQuoteCharacter());
    }

    @Test
    void duplicateHeaderModeRequired() {
        assertEquals("duplicateHeaderMode",
                assertThrows(NullPointerException.class, () -> CSVFormat.DEFAULT.builder().setDuplicateHeaderMode(null)).getMessage());
    }

    @Test
    void validationConflicts() {
        assertEquals("The quoteChar character and the delimiter cannot be the same ('\"')",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setDelimiter('"').get()).getMessage());
        assertEquals("The escape character and the delimiter cannot be the same ('\\')",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setEscape('\\').setDelimiter('\\').get()).getMessage());
        assertEquals("The comment start character and the delimiter cannot be the same ('#')",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setCommentMarker('#').setDelimiter('#').get()).getMessage());
        assertEquals("The comment start character and the quoteChar cannot be the same ('\"')",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setCommentMarker('"').get()).getMessage());
        assertEquals("The comment start and the escape character cannot be the same ('#')",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setEscape('#').setCommentMarker('#').get()).getMessage());
        assertEquals("Quote mode set to NONE but no escape character is set",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NONE).get()).getMessage());
    }

    @Test
    void delimiterContainingMetaCharRejected() {
        assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setDelimiter("a\"b").get());
    }

    @Test
    void duplicateHeaderValidation() {
        final CSVFormat.Builder b = CSVFormat.DEFAULT.builder().setHeader("a", "a").setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW);
        assertEquals("The header contains a duplicate name: \"a\" in [a, a]. If this is valid then use CSVFormat.Builder.setDuplicateHeaderMode().",
                assertThrows(IllegalArgumentException.class, b::get).getMessage());
        CSVFormat.DEFAULT.builder().setHeader("a", "a").get();
        CSVFormat.DEFAULT.builder().setHeader("a", "b").setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        CSVFormat.DEFAULT.builder().setHeader("a", "", " ", null).setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).get();
        assertThrows(IllegalArgumentException.class,
                () -> CSVFormat.DEFAULT.builder().setHeader("a", "", " ", null).setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get());
        assertThrows(IllegalArgumentException.class,
                () -> CSVFormat.DEFAULT.builder().setHeader("a", "a").setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).get());
    }

    @Test
    void deprecatedAllowDuplicateHeaderNames() {
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, CSVFormat.DEFAULT.builder().setAllowDuplicateHeaderNames(true).get().getDuplicateHeaderMode());
        assertEquals(DuplicateHeaderMode.ALLOW_EMPTY, CSVFormat.DEFAULT.builder().setAllowDuplicateHeaderNames(false).get().getDuplicateHeaderMode());
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, CSVFormat.DEFAULT.withAllowDuplicateHeaderNames().getDuplicateHeaderMode());
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, CSVFormat.DEFAULT.withAllowDuplicateHeaderNames(true).getDuplicateHeaderMode());
        assertEquals(DuplicateHeaderMode.ALLOW_EMPTY, CSVFormat.DEFAULT.withAllowDuplicateHeaderNames(false).getDuplicateHeaderMode());
    }

    @Test
    void headerSetters() throws SQLException {
        assertArrayEquals(new String[] {"FIRST", "SECOND"}, CSVFormat.DEFAULT.builder().setHeader(Hdr.class).get().getHeader());
        assertNull(CSVFormat.DEFAULT.builder().setHeader((Class<? extends Enum<?>>) null).get().getHeader());
        assertNull(CSVFormat.DEFAULT.builder().setHeader((ResultSet) null).get().getHeader());
        assertNull(CSVFormat.DEFAULT.builder().setHeader((ResultSetMetaData) null).get().getHeader());
        assertArrayEquals(new String[0], CSVFormat.DEFAULT.builder().setHeader().get().getHeader());
        final ResultSetMetaData md = mock(ResultSetMetaData.class);
        when(md.getColumnCount()).thenReturn(2);
        when(md.getColumnLabel(1)).thenReturn("x");
        when(md.getColumnLabel(2)).thenReturn("y");
        assertArrayEquals(new String[] {"x", "y"}, CSVFormat.DEFAULT.builder().setHeader(md).get().getHeader());
        final ResultSet rs = mock(ResultSet.class);
        when(rs.getMetaData()).thenReturn(md);
        assertArrayEquals(new String[] {"x", "y"}, CSVFormat.DEFAULT.builder().setHeader(rs).get().getHeader());
        assertArrayEquals(new String[] {"x", "y"}, CSVFormat.DEFAULT.withHeader(md).getHeader());
        assertArrayEquals(new String[] {"x", "y"}, CSVFormat.DEFAULT.withHeader(rs).getHeader());
    }

    @Test
    void headerArraysAreDefensivelyCopied() {
        final String[] header = {"a", "b"};
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader(header).get();
        header[0] = "z";
        assertArrayEquals(new String[] {"a", "b"}, f.getHeader());
        f.getHeader()[0] = "y";
        assertArrayEquals(new String[] {"a", "b"}, f.getHeader());
        final String[] comments = {"c"};
        final CSVFormat g = CSVFormat.DEFAULT.builder().setHeaderComments(comments).get();
        comments[0] = "z";
        assertArrayEquals(new String[] {"c"}, g.getHeaderComments());
        g.getHeaderComments()[0] = "q";
        assertArrayEquals(new String[] {"c"}, g.getHeaderComments());
    }

    @Test
    void headerCommentsObjects() {
        assertArrayEquals(new String[] {"1", null, "x"}, CSVFormat.DEFAULT.builder().setHeaderComments(1, null, "x").get().getHeaderComments());
        assertNull(CSVFormat.DEFAULT.builder().setHeaderComments((Object[]) null).get().getHeaderComments());
        assertNull(CSVFormat.DEFAULT.builder().setHeaderComments((String[]) null).get().getHeaderComments());
        assertArrayEquals(new String[] {"1", "x"}, CSVFormat.DEFAULT.withHeaderComments(1, "x").getHeaderComments());
        assertNull(CSVFormat.toStringArray(null));
        assertNull(CSVFormat.clone((String[]) null));
    }

    @Test
    void nullStringAndQuoteInteract() {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setNullString("N").setQuoteMode(QuoteMode.ALL).get();
        assertEquals("\"N\",\"x\"", f.format(null, "x"));
        final CSVFormat g = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.ALL).setQuote('\'').setNullString("N").get();
        assertEquals("'N'", g.format((Object) null));
        final CSVFormat h = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.ALL).setNullString("N").setQuote('\'').get();
        assertEquals("'N'", h.format((Object) null));
        final CSVFormat i = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.ALL).setNullString("N").setQuote((Character) null).setEscape('\\').get();
        assertEquals("\"N\"", i.format((Object) null));
    }

    @Test
    void withMethods() throws SQLException {
        final CSVFormat d = CSVFormat.DEFAULT;
        assertTrue(d.withAllowMissingColumnNames().getAllowMissingColumnNames());
        assertFalse(d.withAllowMissingColumnNames(true).withAllowMissingColumnNames(false).getAllowMissingColumnNames());
        assertTrue(d.withAutoFlush(true).getAutoFlush());
        assertEquals(Character.valueOf('#'), d.withCommentMarker('#').getCommentMarker());
        assertEquals(Character.valueOf('#'), d.withCommentMarker(Character.valueOf('#')).getCommentMarker());
        assertEquals(';', d.withDelimiter(';').getDelimiter());
        assertEquals(Character.valueOf('\\'), d.withEscape('\\').getEscapeCharacter());
        assertEquals(Character.valueOf('\\'), d.withEscape(Character.valueOf('\\')).getEscapeCharacter());
        final CSVFormat first = d.withFirstRecordAsHeader();
        assertArrayEquals(new String[0], first.getHeader());
        assertTrue(first.getSkipHeaderRecord());
        assertArrayEquals(new String[] {"FIRST", "SECOND"}, d.withHeader(Hdr.class).getHeader());
        assertArrayEquals(new String[] {"a"}, d.withHeader("a").getHeader());
        assertFalse(d.withIgnoreEmptyLines(false).getIgnoreEmptyLines());
        assertTrue(d.withIgnoreEmptyLines(false).withIgnoreEmptyLines().getIgnoreEmptyLines());
        assertTrue(d.withIgnoreHeaderCase().getIgnoreHeaderCase());
        assertFalse(d.withIgnoreHeaderCase().withIgnoreHeaderCase(false).getIgnoreHeaderCase());
        assertTrue(d.withIgnoreSurroundingSpaces().getIgnoreSurroundingSpaces());
        assertFalse(d.withIgnoreSurroundingSpaces().withIgnoreSurroundingSpaces(false).getIgnoreSurroundingSpaces());
        assertEquals("N", d.withNullString("N").getNullString());
        assertEquals(Character.valueOf('\''), d.withQuote('\'').getQuoteCharacter());
        assertEquals(Character.valueOf('\''), d.withQuote(Character.valueOf('\'')).getQuoteCharacter());
        assertEquals(QuoteMode.ALL, d.withQuoteMode(QuoteMode.ALL).getQuoteMode());
        assertEquals("\r", d.withRecordSeparator('\r').getRecordSeparator());
        assertEquals("X", d.withRecordSeparator("X").getRecordSeparator());
        assertTrue(d.withSkipHeaderRecord().getSkipHeaderRecord());
        assertFalse(d.withSkipHeaderRecord().withSkipHeaderRecord(false).getSkipHeaderRecord());
        assertEquals(System.lineSeparator(), d.withSystemRecordSeparator().getRecordSeparator());
        assertTrue(d.withTrailingDelimiter().getTrailingDelimiter());
        assertFalse(d.withTrailingDelimiter().withTrailingDelimiter(false).getTrailingDelimiter());
        assertTrue(d.withTrim().getTrim());
        assertFalse(d.withTrim().withTrim(false).getTrim());
        assertNotEquals(d, d.withTrim());
    }

    @Test
    void equalsAndHashCodeFieldByField() {
        final CSVFormat base = CSVFormat.DEFAULT;
        assertEquals(base, base);
        assertNotEquals(base, null);
        assertNotEquals(base, "x");
        assertEquals(base, base.builder().get());
        final CSVFormat[] others = {
            base.builder().setAllowMissingColumnNames(true).get(), base.builder().setAutoFlush(true).get(),
            base.builder().setCommentMarker('#').get(), base.builder().setDelimiter(';').get(),
            base.builder().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get(), base.builder().setEscape('\\').get(),
            base.builder().setHeaderComments("x").get(), base.builder().setHeader("h").get(), base.builder().setIgnoreEmptyLines(false).get(),
            base.builder().setIgnoreHeaderCase(true).get(), base.builder().setIgnoreSurroundingSpaces(true).get(),
            base.builder().setLenientEof(true).get(), base.builder().setMaxRows(3).get(), base.builder().setNullString("n").get(),
            base.builder().setQuote('\'').get(), base.builder().setQuote((Character) null).get(), base.builder().setQuoteMode(QuoteMode.ALL).get(),
            base.builder().setRecordSeparator("\n").get(), base.builder().setSkipHeaderRecord(true).get(),
            base.builder().setTrailingData(true).get(), base.builder().setTrailingDelimiter(true).get(), base.builder().setTrim(true).get() };
        for (int i = 0; i < others.length; i++) {
            assertNotEquals(base, others[i], "field " + i);
            assertNotEquals(others[i], base, "field " + i);
            assertNotEquals(base.hashCode(), others[i].hashCode(), "hash " + i);
        }
        assertEquals(base.builder().setHeader("h").setHeaderComments("c").get(), base.builder().setHeader("h").setHeaderComments("c").get());
        assertEquals(base.builder().setHeader("h").setHeaderComments("c").get().hashCode(),
                base.builder().setHeader("h").setHeaderComments("c").get().hashCode());
    }

    @Test
    void toStringContents() {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setEscape('\\').setQuoteMode(QuoteMode.ALL).setCommentMarker('#').setNullString("N")
                .setIgnoreSurroundingSpaces(true).setIgnoreHeaderCase(true).setSkipHeaderRecord(true).setHeaderComments("hc").setHeader("a", "b")
                .setRecordSeparator("\n").get();
        assertEquals("Delimiter=<,> Escape=<\\> QuoteChar=<\"> QuoteMode=<ALL> CommentStart=<#> NullString=<N> RecordSeparator=<\n>"
                + " EmptyLines:ignored SurroundingSpaces:ignored IgnoreHeaderCase:ignored SkipHeaderRecord:true HeaderComments:[hc] Header:[a, b]",
                f.toString());
        assertEquals("Delimiter=<;> SkipHeaderRecord:false", CSVFormat.newFormat(';').toString());
    }

    @Test
    void trimStatic() {
        assertEquals("a b", CSVFormat.trim((CharSequence) "  a b\t"));
        assertEquals("a b", CSVFormat.trim(new StringBuilder("  a b\t")).toString());
        final StringBuilder untouched = new StringBuilder("ab");
        assertSame(untouched, CSVFormat.trim(untouched));
        assertEquals("", CSVFormat.trim(new StringBuilder("   ")).toString());
        assertEquals("b", CSVFormat.trim(new StringBuilder("b ")).toString());
        assertEquals("b", CSVFormat.trim(new StringBuilder(" b")).toString());
        assertEquals("a", CSVFormat.DEFAULT.withTrim().trim(" a "));
        assertEquals(" a ", CSVFormat.DEFAULT.trim(" a "));
    }

    @Test
    void isBlank() {
        assertTrue(CSVFormat.isBlank(null));
        assertTrue(CSVFormat.isBlank(""));
        assertTrue(CSVFormat.isBlank("  \t"));
        assertFalse(CSVFormat.isBlank(" a "));
    }

    @Test
    void useRowAndMaxRows() {
        assertTrue(CSVFormat.DEFAULT.useRow(1000));
        assertFalse(CSVFormat.DEFAULT.useMaxRows());
        final CSVFormat f = CSVFormat.DEFAULT.builder().setMaxRows(3).get();
        assertTrue(f.useMaxRows());
        assertTrue(f.useRow(3));
        assertFalse(f.useRow(4));
        assertTrue(f.useRow(1));
    }

    @Test
    void parseAndPrintHelpers() throws IOException {
        try (CSVParser p = CSVFormat.DEFAULT.parse(new StringReader("a,b"))) {
            assertEquals("b", p.nextRecord().get(1));
        }
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = CSVFormat.DEFAULT.print(w)) {
            p.printRecord("a", "b");
        }
        assertEquals("a,b\r\n", w.toString());
        assertSame(System.out, CSVFormat.DEFAULT.printer().getOut());
    }

    @Test
    void printMethods() throws IOException {
        final StringBuilder sb = new StringBuilder();
        CSVFormat.DEFAULT.print("a,b", sb, true);
        CSVFormat.DEFAULT.print("c", sb, false);
        assertEquals("\"a,b\",c", sb.toString());
        final StringBuilder sb2 = new StringBuilder();
        CSVFormat.DEFAULT.printRecord(sb2, "x", null, "y");
        assertEquals("x,,y\r\n", sb2.toString());
        final StringBuilder sb3 = new StringBuilder();
        CSVFormat.DEFAULT.println(sb3);
        assertEquals("\r\n", sb3.toString());
        final StringBuilder sb4 = new StringBuilder();
        CSVFormat.DEFAULT.withTrailingDelimiter().println(sb4);
        assertEquals(",\r\n", sb4.toString());
        final StringBuilder sb5 = new StringBuilder();
        CSVFormat.DEFAULT.withRecordSeparator((String) null).println(sb5);
        assertEquals("", sb5.toString());
    }

    @Test
    void serialization() throws Exception {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a", "b").setEscape('\\').setNullString("N").get();
        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(f);
        }
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()))) {
            final CSVFormat copy = (CSVFormat) ois.readObject();
            assertEquals(f, copy);
            assertEquals("a,b\r\na,b", copy.format("a", "b"));
        }
    }

    @Test
    void copyStatic() {
        assertNull(CSVFormat.copy(null));
        final CSVFormat f = CSVFormat.TDF;
        assertEquals(f, CSVFormat.copy(f));
    }

    @Test
    void delimiterAccessorsMultiChar() {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setDelimiter("ab").get();
        assertEquals('a', f.getDelimiter());
        assertEquals("ab", f.getDelimiterString());
        assertArrayEquals(new char[] {'a', 'b'}, f.getDelimiterCharArray());
    }

    @Test
    void getMaxRowsDefaultsToZeroAndNullHeaderClone() {
        assertEquals(0, CSVFormat.newFormat(',').getMaxRows());
        assertNull(CSVFormat.newFormat(',').getHeader());
    }
}
