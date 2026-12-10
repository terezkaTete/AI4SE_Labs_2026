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
import static org.junit.jupiter.api.Assertions.assertNotSame;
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
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CSVFormatTest {

    private enum E {
        X, Y
    }

    private static final String RS = "\r\n";

    private static CSVFormat.Builder b() {
        return CSVFormat.DEFAULT.builder();
    }

    private static String fmt(final CSVFormat f, final Object... v) {
        return f.format(v);
    }

    private static String printOne(final CSVFormat f, final Object value, final boolean newRecord) throws IOException {
        final StringBuilder sb = new StringBuilder();
        f.print(value, sb, newRecord);
        return sb.toString();
    }

    @TempDir
    Path tmp;

    // ---- defaults and predefined ----

    @Test
    void defaultFormatProperties() {
        final CSVFormat f = CSVFormat.DEFAULT;
        assertEquals(",", f.getDelimiterString());
        assertEquals(',', f.getDelimiter());
        assertEquals(Character.valueOf('"'), f.getQuoteCharacter());
        assertTrue(f.isQuoteCharacterSet());
        assertEquals(RS, f.getRecordSeparator());
        assertTrue(f.getIgnoreEmptyLines());
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, f.getDuplicateHeaderMode());
        assertTrue(f.getAllowDuplicateHeaderNames());
        assertFalse(f.getAllowMissingColumnNames());
        assertFalse(f.getAutoFlush());
        assertNull(f.getCommentMarker());
        assertFalse(f.isCommentMarkerSet());
        assertNull(f.getEscapeCharacter());
        assertFalse(f.isEscapeCharacterSet());
        assertNull(f.getHeader());
        assertNull(f.getHeaderComments());
        assertFalse(f.getIgnoreHeaderCase());
        assertFalse(f.getIgnoreSurroundingSpaces());
        assertFalse(f.getLenientEof());
        assertEquals(0, f.getMaxRows());
        assertNull(f.getNullString());
        assertFalse(f.isNullStringSet());
        assertNull(f.getQuoteMode());
        assertFalse(f.getSkipHeaderRecord());
        assertFalse(f.getTrailingData());
        assertFalse(f.getTrailingDelimiter());
        assertFalse(f.getTrim());
        assertEquals(0, f.getEscapeChar());
    }

    @Test
    void predefinedFormats() {
        assertFalse(CSVFormat.EXCEL.getIgnoreEmptyLines());
        assertTrue(CSVFormat.EXCEL.getAllowMissingColumnNames());
        assertTrue(CSVFormat.EXCEL.getTrailingData());
        assertTrue(CSVFormat.EXCEL.getLenientEof());
        assertEquals('|', CSVFormat.INFORMIX_UNLOAD.getDelimiter());
        assertEquals(Character.valueOf('\\'), CSVFormat.INFORMIX_UNLOAD.getEscapeCharacter());
        assertEquals("\n", CSVFormat.INFORMIX_UNLOAD.getRecordSeparator());
        assertEquals("\n", CSVFormat.INFORMIX_UNLOAD_CSV.getRecordSeparator());
        assertEquals(Character.valueOf('"'), CSVFormat.MONGODB_CSV.getEscapeCharacter());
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
        assertEquals("\\N", CSVFormat.POSTGRESQL_TEXT.getNullString());
        assertFalse(CSVFormat.RFC4180.getIgnoreEmptyLines());
        assertEquals('\t', CSVFormat.TDF.getDelimiter());
        assertTrue(CSVFormat.TDF.getIgnoreSurroundingSpaces());
    }

    @Test
    void predefinedEnumAndValueOf() {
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
        assertSame(CSVFormat.EXCEL, CSVFormat.valueOf("Excel"));
        assertThrows(IllegalArgumentException.class, () -> CSVFormat.valueOf("nope"));
        assertEquals(CSVFormat.Predefined.TDF, CSVFormat.Predefined.valueOf("TDF"));
    }

    @Test
    void newFormat() {
        final CSVFormat f = CSVFormat.newFormat(';');
        assertEquals(";", f.getDelimiterString());
        assertNull(f.getQuoteCharacter());
        assertNull(f.getRecordSeparator());
        assertFalse(f.getIgnoreEmptyLines());
        assertNull(f.getDuplicateHeaderMode());
    }

    // ---- builder validation ----

    @Test
    void delimiterValidation() {
        assertThrows(IllegalArgumentException.class, () -> b().setDelimiter('\n'));
        assertThrows(IllegalArgumentException.class, () -> b().setDelimiter('\r'));
        assertThrows(IllegalArgumentException.class, () -> b().setDelimiter("a\nb"));
        assertThrows(IllegalArgumentException.class, () -> b().setDelimiter("a\rb"));
        assertEquals("The delimiter cannot be empty", assertThrows(IllegalArgumentException.class, () -> b().setDelimiter("")).getMessage());
        assertEquals("The delimiter cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> b().setDelimiter("\n")).getMessage());
        assertThrows(NullPointerException.class, () -> b().setDelimiter((String) null));
        assertEquals("ab", b().setDelimiter("ab").get().getDelimiterString());
        assertEquals('a', b().setDelimiter("ab").get().getDelimiter());
        assertArrayEquals(new char[] {'a', 'b'}, b().setDelimiter("ab").get().getDelimiterCharArray());
    }

    @Test
    void lineBreakCharactersRejected() {
        assertThrows(IllegalArgumentException.class, () -> b().setQuote('\n'));
        assertThrows(IllegalArgumentException.class, () -> b().setQuote('\r'));
        assertThrows(IllegalArgumentException.class, () -> b().setEscape('\n'));
        assertThrows(IllegalArgumentException.class, () -> b().setEscape('\r'));
        assertThrows(IllegalArgumentException.class, () -> b().setCommentMarker('\n'));
        assertThrows(IllegalArgumentException.class, () -> b().setCommentMarker('\r'));
        assertEquals("The quoteCharacter cannot be a line break", assertThrows(IllegalArgumentException.class, () -> b().setQuote('\n')).getMessage());
        assertEquals("The escape character cannot be a line break", assertThrows(IllegalArgumentException.class, () -> b().setEscape('\n')).getMessage());
        assertEquals("The comment start marker character cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> b().setCommentMarker('\n')).getMessage());
        // 'a' is neither CR nor LF
        b().setQuote('a').setEscape('b').setCommentMarker('c').get();
    }

    @Test
    void conflictingCharactersRejected() {
        assertEquals("The quoteChar character and the delimiter cannot be the same ('\"')",
                assertThrows(IllegalArgumentException.class, () -> b().setDelimiter('"').get()).getMessage());
        assertEquals("The escape character and the delimiter cannot be the same ('\\')",
                assertThrows(IllegalArgumentException.class, () -> b().setEscape('\\').setDelimiter('\\').get()).getMessage());
        assertEquals("The comment start character and the delimiter cannot be the same ('#')",
                assertThrows(IllegalArgumentException.class, () -> b().setCommentMarker('#').setDelimiter('#').get()).getMessage());
        assertEquals("The comment start character and the quoteChar cannot be the same ('\"')",
                assertThrows(IllegalArgumentException.class, () -> b().setCommentMarker('"').get()).getMessage());
        assertEquals("The comment start and the escape character cannot be the same ('#')",
                assertThrows(IllegalArgumentException.class, () -> b().setCommentMarker('#').setEscape('#').get()).getMessage());
        assertEquals("Quote mode set to NONE but no escape character is set",
                assertThrows(IllegalArgumentException.class, () -> b().setQuoteMode(QuoteMode.NONE).get()).getMessage());
        b().setQuoteMode(QuoteMode.NONE).setEscape('\\').get();
        // delimiter containing the quote char as non-first character
        assertThrows(IllegalArgumentException.class, () -> b().setDelimiter("a\"").get());
    }

    @Test
    void headerDuplicateValidation() {
        assertThrows(IllegalArgumentException.class, () -> b().setHeader("a", "a").setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get());
        assertThrows(IllegalArgumentException.class, () -> b().setHeader("a", "a").setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).get());
        assertThrows(IllegalArgumentException.class, () -> b().setHeader("", null).setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get());
        assertThrows(IllegalArgumentException.class, () -> b().setHeader("", " ").setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get());
        b().setHeader("", null, " ").setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).get();
        b().setHeader("a", "a").setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_ALL).get();
        b().setHeader("a", "b").setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        assertEquals("The header contains a duplicate name: \"a\" in [a, a]. If this is valid then use CSVFormat.Builder.setDuplicateHeaderMode().",
                assertThrows(IllegalArgumentException.class, () -> b().setHeader("a", "a").setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get())
                        .getMessage());
        assertThrows(NullPointerException.class, () -> b().setDuplicateHeaderMode(null));
    }

    @SuppressWarnings("deprecation")
    @Test
    void deprecatedAllowDuplicateHeaderNames() {
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, b().setAllowDuplicateHeaderNames(true).get().getDuplicateHeaderMode());
        assertEquals(DuplicateHeaderMode.ALLOW_EMPTY, b().setAllowDuplicateHeaderNames(false).get().getDuplicateHeaderMode());
        assertFalse(b().setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).get().getAllowDuplicateHeaderNames());
        assertFalse(b().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get().getAllowDuplicateHeaderNames());
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, CSVFormat.DEFAULT.withAllowDuplicateHeaderNames().getDuplicateHeaderMode());
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, CSVFormat.DEFAULT.withAllowDuplicateHeaderNames(true).getDuplicateHeaderMode());
        assertEquals(DuplicateHeaderMode.ALLOW_EMPTY, CSVFormat.DEFAULT.withAllowDuplicateHeaderNames(false).getDuplicateHeaderMode());
    }

    // ---- builder setters ----

    @Test
    void builderSettersAreReflected() {
        final CSVFormat f = b().setAllowMissingColumnNames(true).setAutoFlush(true).setCommentMarker('#').setDelimiter("::").setEscape('\\')
                .setHeader("a", "b").setHeaderComments("c1", "c2").setIgnoreEmptyLines(false).setIgnoreHeaderCase(true)
                .setIgnoreSurroundingSpaces(true).setLenientEof(true).setMaxRows(5).setNullString("N").setQuote('\'').setQuoteMode(QuoteMode.ALL)
                .setRecordSeparator('\n').setSkipHeaderRecord(true).setTrailingData(true).setTrailingDelimiter(true).setTrim(true).get();
        assertTrue(f.getAllowMissingColumnNames());
        assertTrue(f.getAutoFlush());
        assertEquals(Character.valueOf('#'), f.getCommentMarker());
        assertTrue(f.isCommentMarkerSet());
        assertEquals("::", f.getDelimiterString());
        assertEquals(Character.valueOf('\\'), f.getEscapeCharacter());
        assertEquals('\\', f.getEscapeChar());
        assertArrayEquals(new String[] {"a", "b"}, f.getHeader());
        assertArrayEquals(new String[] {"c1", "c2"}, f.getHeaderComments());
        assertFalse(f.getIgnoreEmptyLines());
        assertTrue(f.getIgnoreHeaderCase());
        assertTrue(f.getIgnoreSurroundingSpaces());
        assertTrue(f.getLenientEof());
        assertEquals(5, f.getMaxRows());
        assertEquals("N", f.getNullString());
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
    void builderCopyKeepsEveryProperty() {
        final CSVFormat f = b().setAllowMissingColumnNames(true).setAutoFlush(true).setCommentMarker('#').setDelimiter("::").setEscape('\\')
                .setHeader("a", "b").setHeaderComments("c1", "c2").setIgnoreEmptyLines(false).setIgnoreHeaderCase(true)
                .setIgnoreSurroundingSpaces(true).setLenientEof(true).setMaxRows(5).setNullString("N").setQuote('\'').setQuoteMode(QuoteMode.ALL)
                .setRecordSeparator('\n').setSkipHeaderRecord(true).setTrailingData(true).setTrailingDelimiter(true).setTrim(true)
                .setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        final CSVFormat copy = CSVFormat.Builder.create(f).get();
        assertEquals(f, copy);
        assertEquals(f.hashCode(), copy.hashCode());
        assertEquals(f.toString(), copy.toString());
        assertEquals(f, f.copy());
        assertNotSame(f, f.copy());
        assertNull(CSVFormat.copy(null));
        assertEquals(f, CSVFormat.copy(f));
        assertEquals(DuplicateHeaderMode.DISALLOW, copy.getDuplicateHeaderMode());
    }

    @SuppressWarnings("deprecation")
    @Test
    void builderBuildEqualsGet() {
        assertEquals(b().setTrim(true).get(), b().setTrim(true).build());
        assertEquals(CSVFormat.DEFAULT, CSVFormat.Builder.create().get());
    }

    @Test
    void headerFromEnumClass() {
        assertArrayEquals(new String[] {"X", "Y"}, b().setHeader(E.class).get().getHeader());
        assertNull(b().setHeader((Class<? extends Enum<?>>) null).get().getHeader());
    }

    @Test
    void headerFromResultSet() throws SQLException {
        final ResultSet rs = mock(ResultSet.class);
        final ResultSetMetaData md = mock(ResultSetMetaData.class);
        when(rs.getMetaData()).thenReturn(md);
        when(md.getColumnCount()).thenReturn(2);
        when(md.getColumnLabel(1)).thenReturn("c1");
        when(md.getColumnLabel(2)).thenReturn("c2");
        assertArrayEquals(new String[] {"c1", "c2"}, b().setHeader(rs).get().getHeader());
        assertArrayEquals(new String[] {"c1", "c2"}, b().setHeader(md).get().getHeader());
        assertNull(b().setHeader((ResultSet) null).get().getHeader());
        assertNull(b().setHeader((ResultSetMetaData) null).get().getHeader());
    }

    @Test
    void headerArraysAreDefensivelyCopied() {
        final String[] h = {"a", "b"};
        final CSVFormat f = b().setHeader(h).setHeaderComments(h).get();
        h[0] = "changed";
        assertArrayEquals(new String[] {"a", "b"}, f.getHeader());
        f.getHeader()[0] = "changed";
        assertArrayEquals(new String[] {"a", "b"}, f.getHeader());
        f.getHeaderComments()[1] = "changed";
        assertArrayEquals(new String[] {"a", "b"}, f.getHeaderComments());
    }

    @Test
    void headerCommentsFromObjects() {
        final CSVFormat f = b().setHeaderComments(1, null, "x").get();
        assertArrayEquals(new String[] {"1", null, "x"}, f.getHeaderComments());
        assertNull(b().setHeaderComments((Object[]) null).get().getHeaderComments());
        assertNull(b().setHeaderComments((String[]) null).get().getHeaderComments());
        assertArrayEquals(new String[] {"s"}, b().setHeaderComments(new String[] {"s"}).get().getHeaderComments());
    }

    @Test
    void toStringArrayAndClone() {
        assertNull(CSVFormat.toStringArray(null));
        assertArrayEquals(new String[] {"1", null}, CSVFormat.toStringArray(new Object[] {1, null}));
        assertNull(CSVFormat.clone((String[]) null));
        final String[] in = {"a"};
        final String[] out = CSVFormat.clone(in);
        assertNotSame(in, out);
        assertArrayEquals(in, out);
    }

    @Test
    void quoteAndNullStringInteract() throws IOException {
        // quotedNullString is derived from quote char and null string
        assertEquals("'N'", printOne(b().setQuote('\'').setNullString("N").setQuoteMode(QuoteMode.ALL).get(), null, true));
        assertEquals("\"N\"", printOne(b().setNullString("N").setQuoteMode(QuoteMode.ALL).get(), null, true));
        assertEquals("'N'", printOne(b().setNullString("N").setQuote('\'').setQuoteMode(QuoteMode.ALL).get(), null, true));
        assertEquals("\"N\"", printOne(b().setQuote((Character) null).setNullString("N").setQuoteMode(QuoteMode.ALL).setEscape('\\').get(), null, true));
    }

    // ---- equals / hashCode / toString ----

    @Test
    void equalsAndHashCode() {
        final CSVFormat f = CSVFormat.DEFAULT;
        assertEquals(f, f);
        assertNotEquals(f, null);
        assertNotEquals(f, "x");
        assertEquals(f, b().get());
        assertEquals(f.hashCode(), b().get().hashCode());
        final CSVFormat[] others = {
            b().setAllowMissingColumnNames(true).get(), b().setAutoFlush(true).get(), b().setCommentMarker('#').get(), b().setDelimiter(';').get(),
            b().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get(), b().setEscape('\\').get(), b().setHeaderComments("x").get(),
            b().setHeader("x").get(), b().setIgnoreEmptyLines(false).get(), b().setIgnoreHeaderCase(true).get(),
            b().setIgnoreSurroundingSpaces(true).get(), b().setLenientEof(true).get(), b().setMaxRows(1).get(), b().setNullString("n").get(),
            b().setQuote('\'').get(), b().setQuoteMode(QuoteMode.ALL).get(), b().setRecordSeparator("\n").get(),
            b().setSkipHeaderRecord(true).get(), b().setTrailingData(true).get(), b().setTrailingDelimiter(true).get(), b().setTrim(true).get(),
            b().setQuote((Character) null).get()
        };
        for (int i = 0; i < others.length; i++) {
            assertNotEquals(f, others[i], "variant " + i);
            assertNotEquals(others[i], f, "variant " + i);
            assertNotEquals(f.hashCode(), others[i].hashCode(), "hash variant " + i);
        }
    }

    @Test
    void equalsDiffersWhenOnlyQuotedNullStringDiffers() throws Exception {
        final CSVFormat a = b().setNullString("N").get();
        final CSVFormat c = b().setNullString("N").get();
        assertEquals(a, c);
        final Field field = CSVFormat.class.getDeclaredField("quotedNullString");
        field.setAccessible(true);
        field.set(c, "other");
        assertNotEquals(a, c);
    }

    @Test
    void toStringDefault() {
        assertEquals("Delimiter=<,> QuoteChar=<\"> RecordSeparator=<" + RS + "> EmptyLines:ignored SkipHeaderRecord:false", CSVFormat.DEFAULT.toString());
    }

    @Test
    void toStringAllOptions() {
        final CSVFormat f = b().setDelimiter(';').setEscape('\\').setQuote('\'').setQuoteMode(QuoteMode.ALL).setCommentMarker('#').setNullString("N")
                .setRecordSeparator('\n').setIgnoreSurroundingSpaces(true).setIgnoreHeaderCase(true).setSkipHeaderRecord(true)
                .setHeaderComments("hc").setHeader("a", "b").get();
        assertEquals("Delimiter=<;> Escape=<\\> QuoteChar=<'> QuoteMode=<ALL> CommentStart=<#> NullString=<N> RecordSeparator=<\n>"
                + " EmptyLines:ignored SurroundingSpaces:ignored IgnoreHeaderCase:ignored SkipHeaderRecord:true HeaderComments:[hc] Header:[a, b]", f.toString());
    }

    @Test
    void toStringMinimal() {
        assertEquals("Delimiter=<,> SkipHeaderRecord:false", CSVFormat.newFormat(',').toString());
    }

    // ---- serialization ----

    private static CSVFormat roundTrip(final CSVFormat f) throws Exception {
        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(f);
        }
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()))) {
            return (CSVFormat) ois.readObject();
        }
    }

    @Test
    void serializationRoundTrip() throws Exception {
        final CSVFormat f = b().setHeader("a", "b").setNullString("N").setEscape('\\').setCommentMarker('#').get();
        final CSVFormat back = roundTrip(f);
        assertEquals(f, back);
        assertEquals("a,b" + RS + "x", back.format("x").replace("\r\n", RS));
        assertEquals(Character.valueOf('\\'), back.getEscapeCharacter());
        assertEquals("N", back.getNullString());
    }

    @Test
    void deserializationValidates() throws Exception {
        final CSVFormat f = b().get();
        final Field delim = CSVFormat.class.getDeclaredField("delimiter");
        delim.setAccessible(true);
        delim.set(f, "\"");
        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(f);
        }
        final InvalidObjectException e = assertThrows(InvalidObjectException.class, () -> {
            try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()))) {
                ois.readObject();
            }
        });
        assertEquals("The quoteChar character and the delimiter cannot be the same ('\"')", e.getMessage());
        assertTrue(e.getCause() instanceof IllegalArgumentException);
    }

    // ---- helpers ----

    @Test
    void isBlank() {
        assertTrue(CSVFormat.isBlank(null));
        assertTrue(CSVFormat.isBlank(""));
        assertTrue(CSVFormat.isBlank(" \t"));
        assertFalse(CSVFormat.isBlank(" a "));
    }

    @Test
    void trimCharSequence() {
        assertEquals("a b", CSVFormat.trim((CharSequence) "  a b \t"));
        assertEquals("a b", CSVFormat.trim(new StringBuilder("  a b \t")).toString());
        final StringBuilder noTrim = new StringBuilder("ab");
        assertSame(noTrim, CSVFormat.trim(noTrim));
        assertEquals("b", CSVFormat.trim(new StringBuilder(" b")).toString());
        assertEquals("a", CSVFormat.trim(new StringBuilder("a ")).toString());
        assertEquals("", CSVFormat.trim(new StringBuilder("   ")).toString());
        assertEquals("", CSVFormat.trim(new StringBuilder()).toString());
        assertEquals("\u00e9", CSVFormat.trim(new StringBuilder("\u00e9")).toString());
    }

    @Test
    void trimString() {
        assertEquals(" a ", CSVFormat.DEFAULT.trim(" a "));
        assertEquals("a", b().setTrim(true).get().trim(" a "));
    }

    @Test
    void useRowAndMaxRows() {
        assertFalse(CSVFormat.DEFAULT.useMaxRows());
        assertTrue(CSVFormat.DEFAULT.useRow(1));
        assertTrue(CSVFormat.DEFAULT.useRow(Long.MAX_VALUE));
        final CSVFormat f = b().setMaxRows(3).get();
        assertTrue(f.useMaxRows());
        assertTrue(f.useRow(1));
        assertTrue(f.useRow(3));
        assertFalse(f.useRow(4));
        assertFalse(b().setMaxRows(-1).get().useMaxRows());
        assertTrue(b().setMaxRows(1).get().useMaxRows());
    }

    // ---- printing: format() ----

    @Test
    void formatBasics() {
        assertEquals("a,b", fmt(CSVFormat.DEFAULT, "a", "b"));
        assertEquals("a,,3", fmt(CSVFormat.DEFAULT, "a", null, 3));
        assertEquals("", fmt(CSVFormat.DEFAULT));
        assertEquals("a,b", fmt(b().setRecordSeparator((String) null).get(), "a", "b"));
        assertEquals("a;b", fmt(b().setDelimiter(';').setRecordSeparator('\n').get(), "a", "b"));
    }

    @Test
    void formatWithHeaderIncludesHeaderLine() {
        final CSVFormat f = b().setHeader("h1", "h2").setSkipHeaderRecord(true).get();
        assertEquals("a,b", fmt(f, "a", "b"));
    }

    @Test
    void formatWrapsIoFailure() {
        final CSVFormat f = b().get();
        assertEquals("x", f.format("x"));
    }

    // ---- printing: null handling ----

    @Test
    void nullValueHandling() throws IOException {
        assertEquals(",", printOne(CSVFormat.DEFAULT, null, false));
        assertEquals("\"\"", printOne(CSVFormat.DEFAULT, null, true));
        assertEquals(",", printOne(b().setQuoteMode(QuoteMode.ALL).get(), null, false));
        assertEquals("", printOne(b().setQuote((Character) null).get(), null, true));
        assertEquals("", printOne(b().setQuoteMode(QuoteMode.NON_NUMERIC).get(), null, true));
        assertEquals("N", printOne(b().setNullString("N").get(), null, true));
        assertEquals("\"N\"", printOne(b().setNullString("N").setQuoteMode(QuoteMode.ALL).get(), null, true));
        assertEquals("N", printOne(b().setNullString("N").setQuoteMode(QuoteMode.ALL_NON_NULL).get(), null, true));
        assertEquals(",N", printOne(b().setNullString("N").get(), null, false));
    }

    @Test
    void delimiterWrittenWhenNotNewRecord() throws IOException {
        assertEquals(",a", printOne(CSVFormat.DEFAULT, "a", false));
        assertEquals("a", printOne(CSVFormat.DEFAULT, "a", true));
        assertEquals("::a", printOne(b().setDelimiter("::").get(), "a", false));
        assertEquals(",", printOne(CSVFormat.DEFAULT, null, false));
        assertEquals(",", printOne(CSVFormat.DEFAULT, "", false));
    }

    @Test
    void nonStringValuesUseToString() throws IOException {
        assertEquals("12", printOne(CSVFormat.DEFAULT, 12, true));
        assertEquals("abc", printOne(CSVFormat.DEFAULT, new StringBuilder("abc"), true));
    }

    @Test
    void trimOnPrint() throws IOException {
        assertEquals("a b", printOne(b().setTrim(true).get(), "  a b  ", true));
        assertEquals("\"  a b  \"", printOne(b().get(), "  a b  ", true));
        assertEquals("a", printOne(b().setTrim(true).get(), new StringBuilder(" a "), true));
        assertEquals("N", printOne(b().setTrim(true).setNullString(" N ").get(), null, true));
    }

    // ---- printing: quote modes ----

    @Test
    void minimalQuoting() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT;
        assertEquals("abc", printOne(f, "abc", true));
        assertEquals("\"a,b\"", printOne(f, "a,b", true));
        assertEquals("\"a\"\"b\"", printOne(f, "a\"b", true));
        assertEquals("\"a\nb\"", printOne(f, "a\nb", true));
        assertEquals("\"a\rb\"", printOne(f, "a\rb", true));
        assertEquals("\" a\"", printOne(f, " a", true));
        assertEquals("\"a \"", printOne(f, "a ", true));
        assertEquals("\"\tb\"", printOne(f, "\tb", true));
        assertEquals("\u00a0b", printOne(f, "\u00a0b", true));
        assertEquals("\"\"", printOne(f, "", true));
        assertEquals(",", printOne(f, "", false));
        assertEquals("\"#a\"", printOne(f, "#a", true));
        assertEquals("a#", printOne(f, "a#", true));
        assertEquals("\"!\"", printOne(f, "!", true));
        assertEquals("\"\u0001\"", printOne(f, "\u0001", true));
        assertEquals("$", printOne(f, "$", true));
        assertEquals("a b", printOne(f, "a b", true));
    }

    @Test
    void minimalQuotingBoundaryOfLowCharacters() throws IOException {
        // '#' (35) is the upper bound for "needs quoting" first characters
        assertEquals("\"#\"", printOne(CSVFormat.DEFAULT, "#", true));
        assertEquals("$a", printOne(CSVFormat.DEFAULT, "$a", true));
        assertEquals("\"\"\"\"", printOne(CSVFormat.DEFAULT, "\"", true));
    }

    @Test
    void minimalQuotingTrailingTrimChars() throws IOException {
        assertEquals("\"a\u0001\"", printOne(CSVFormat.DEFAULT, "a\u0001", true));
        assertEquals("\"a\u2003\"", printOne(CSVFormat.DEFAULT, "a\u2003", true));
        assertEquals("a!", printOne(CSVFormat.DEFAULT, "a!", true));
    }

    @Test
    void minimalQuotingCommentMarkerFirstChar() throws IOException {
        final CSVFormat f = b().setCommentMarker('!').get();
        assertEquals("\"!a\"", printOne(f, "!a", true));
        assertEquals("a!", printOne(f, "a!", true));
        assertEquals("$a", printOne(f, "$a", true));
    }

    @Test
    void minimalQuotingEscapeCharacterInValue() throws IOException {
        final CSVFormat f = b().setEscape('\\').get();
        assertEquals("\"a\\\\b\"", printOne(f, "a\\b", true));
        assertEquals("\"a\\\"b\"", printOne(f, "a\"b", true));
    }

    @Test
    void minimalQuotingMultiCharDelimiter() throws IOException {
        final CSVFormat f = b().setDelimiter("||").get();
        assertEquals("\"a||b\"", printOne(f, "a||b", true));
        assertEquals("a|b", printOne(f, "a|b", true));
        assertEquals("\"a|\"", printOne(f, "a|", true));
        assertEquals("\"|\"", printOne(f, "|", true));
        assertEquals("ab", printOne(f, "ab", true));
    }

    @Test
    void multiCharDelimiterPrefixDetection() throws IOException {
        final CSVFormat f = b().setDelimiter("abc").get();
        assertEquals("xab", printOne(f, "xab", true));
        assertEquals("xa", printOne(f, "xa", true));
        assertEquals("xb", printOne(f, "xb", true));
        assertEquals("abx", printOne(f, "abx", true));
        assertEquals("\"abc\"", printOne(f, "abc", true));
        assertEquals("xbc", printOne(f, "xbc", true));
    }

    @Test
    void allQuoteMode() throws IOException {
        final CSVFormat f = b().setQuoteMode(QuoteMode.ALL).get();
        assertEquals("\"a\"", printOne(f, "a", true));
        assertEquals("\"1\"", printOne(f, 1, true));
        assertEquals("\"\"", printOne(f, "", true));
        assertEquals("\"a\"\"b\"", printOne(f, "a\"b", true));
        assertEquals(",\"\"", printOne(f, "", false));
    }

    @Test
    void allNonNullQuoteMode() throws IOException {
        final CSVFormat f = b().setQuoteMode(QuoteMode.ALL_NON_NULL).get();
        assertEquals("\"a\"", printOne(f, "a", true));
        assertEquals("", printOne(f, null, true));
        assertEquals("N", printOne(b().setQuoteMode(QuoteMode.ALL_NON_NULL).setNullString("N").get(), null, true));
    }

    @Test
    void nonNumericQuoteMode() throws IOException {
        final CSVFormat f = b().setQuoteMode(QuoteMode.NON_NUMERIC).get();
        assertEquals("\"a\"", printOne(f, "a", true));
        assertEquals("1", printOne(f, 1, true));
        assertEquals("1.5", printOne(f, 1.5, true));
        assertEquals("\"true\"", printOne(f, Boolean.TRUE, true));
    }

    @Test
    void noneQuoteModeEscapes() throws IOException {
        final CSVFormat f = b().setQuoteMode(QuoteMode.NONE).setEscape('\\').get();
        assertEquals("a\\,b", printOne(f, "a,b", true));
        assertEquals("a\\\\b", printOne(f, "a\\b", true));
        assertEquals("a\\\"b", printOne(f, "a\"b", true));
        assertEquals("a\\nb\\rc", printOne(f, "a\nb\rc", true));
        assertEquals("plain", printOne(f, "plain", true));
    }

    // ---- printing: escapes without quote ----

    @Test
    void escapeWithoutQuote() throws IOException {
        final CSVFormat f = b().setQuote((Character) null).setEscape('\\').get();
        assertEquals("a\\,b", printOne(f, "a,b", true));
        assertEquals("a\\\\b", printOne(f, "a\\b", true));
        assertEquals("a\\nb", printOne(f, "a\nb", true));
        assertEquals("a\\rb", printOne(f, "a\rb", true));
        assertEquals("a\"b", printOne(f, "a\"b", true));
        assertEquals("", printOne(f, "", true));
        assertEquals("plain", printOne(f, "plain", true));
    }

    @Test
    void escapeCommentMarkerOnlyAtStart() throws IOException {
        final CSVFormat f = b().setQuote((Character) null).setEscape('\\').setCommentMarker('#').get();
        assertEquals("\\#a", printOne(f, "#a", true));
        assertEquals("a#", printOne(f, "a#", true));
        assertEquals("\\#a#", printOne(f, "#a#", true));
    }

    @Test
    void escapeWithQuoteCharacterSetButNoneMode() throws IOException {
        final CSVFormat f = b().setQuoteMode(QuoteMode.NONE).setEscape('\\').setQuote('\'').get();
        assertEquals("a\\'b", printOne(f, "a'b", true));
    }

    @Test
    void escapeMultiCharDelimiter() throws IOException {
        final CSVFormat f = b().setQuote((Character) null).setEscape('\\').setDelimiter("||").get();
        assertEquals("a\\|\\|b", printOne(f, "a||b", true));
                assertEquals("a\\|", printOne(f, "a|", true));
        assertEquals("a|b", printOne(f, "a|b", true));
    }

    @Test
    void escapeMultiCharDelimiterStraddleBlockedByEscapableLetters() throws IOException {
        // delimiter contains 'n': the straddle escaping logic is skipped
        final CSVFormat f = b().setQuote((Character) null).setEscape('\\').setDelimiter("an").get();
        assertEquals("xa", printOne(f, "xa", true));
        assertEquals("\\a\\n", printOne(f, "an", true));
        for (final String d : new String[] {"ar", "at", "ab", "af"}) {
            final CSVFormat g = b().setQuote((Character) null).setEscape('\\').setDelimiter(d).get();
            assertEquals("xa", printOne(g, "xa", true));
        }
    }

    // ---- printing: Reader values ----

    @Test
    void readerWithEscapesAndMultiCharDelimiter() throws IOException {
        final CSVFormat f = b().setQuote((Character) null).setEscape('\\').setDelimiter("||").get();
        assertEquals("a\\|\\|b", printOne(f, new StringReader("a||b"), true));
        assertEquals("a\\|", printOne(f, new StringReader("a|"), true));
        assertEquals("a|b", printOne(f, new StringReader("a|b"), true));
    }

    @Test
    void readerWithEscapesBasics() throws IOException {
        final CSVFormat f = b().setQuote((Character) null).setEscape('\\').setCommentMarker('#').get();
        assertEquals("\\#a\\,b\\\\c\\nd\\re", printOne(f, new StringReader("#a,b\\c\nd\re"), true));
        assertEquals("a#", printOne(f, new StringReader("a#"), true));
        assertEquals("", printOne(f, new StringReader(""), true));
        assertEquals(",x", printOne(f, new StringReader("x"), false));
    }

    @Test
    void readerWithQuotes() throws IOException {
        assertEquals("\"a\"\"b\"", printOne(CSVFormat.DEFAULT, new StringReader("a\"b"), true));
        assertEquals(",\"x\"", printOne(CSVFormat.DEFAULT, new StringReader("x"), false));
        final CSVFormat esc = b().setEscape('\\').get();
        assertEquals("\"a\\\\b\"\"\"", printOne(esc, new StringReader("a\\b\""), true));
        final CSVFormat none = b().setQuoteMode(QuoteMode.NONE).setEscape('\\').get();
        assertEquals("a\\\"b", printOne(none, new StringReader("a\"b"), true));
    }

    @Test
    void readerPlainToWriterAndAppendable() throws IOException {
        final CSVFormat f = b().setQuote((Character) null).get();
        final StringWriter w = new StringWriter();
        f.print(new StringReader("a,b"), w, true);
        assertEquals("a,b", w.toString());
        assertEquals("a,b", printOne(f, new StringReader("a,b"), true));
    }

    @Test
    void inputStreamValues() throws IOException {
        assertEquals("\"AQID\"", printOne(CSVFormat.DEFAULT, new ByteArrayInputStream(new byte[] {1, 2, 3}), true));
        assertEquals(",\"AQID\"", printOne(CSVFormat.DEFAULT, new ByteArrayInputStream(new byte[] {1, 2, 3}), false));
        assertEquals("AQID", printOne(b().setQuote((Character) null).get(), new ByteArrayInputStream(new byte[] {1, 2, 3}), true));
    }

    // ---- println / printRecord / printers ----

    @Test
    void printlnVariants() throws IOException {
        final StringBuilder sb = new StringBuilder();
        CSVFormat.DEFAULT.println(sb);
        assertEquals(RS, sb.toString());
        final StringBuilder sb2 = new StringBuilder();
        b().setTrailingDelimiter(true).get().println(sb2);
        assertEquals("," + RS, sb2.toString());
        final StringBuilder sb3 = new StringBuilder();
        b().setRecordSeparator((String) null).get().println(sb3);
        assertEquals("", sb3.toString());
    }

    @Test
    void printRecordOnFormat() throws IOException {
        final StringBuilder sb = new StringBuilder();
        CSVFormat.DEFAULT.printRecord(sb, "a", null, "c d", "e,f");
        assertEquals("a,,c d,\"e,f\"" + RS, sb.toString());
        final StringBuilder sb2 = new StringBuilder();
        CSVFormat.DEFAULT.printRecord(sb2);
        assertEquals(RS, sb2.toString());
    }

    @Test
    void printToAppendable() throws IOException {
        final StringWriter w = new StringWriter();
        try (CSVPrinter p = CSVFormat.DEFAULT.print(w)) {
            p.printRecord("a");
        }
        assertEquals("a" + RS, w.toString());
    }

    @Test
    void printToFileAndPath() throws IOException {
        final Path path = tmp.resolve("out.csv");
        try (CSVPrinter p = CSVFormat.DEFAULT.print(path, StandardCharsets.UTF_8)) {
            p.printRecord("a", "\u00e9");
        }
        assertEquals("a,\u00e9" + RS, new String(Files.readAllBytes(path), StandardCharsets.UTF_8));
        final Path file = tmp.resolve("out2.csv");
        try (CSVPrinter p = CSVFormat.DEFAULT.print(file.toFile(), StandardCharsets.UTF_8)) {
            p.printRecord("b");
        }
        assertEquals("b" + RS, new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
    }

    @Test
    void printToPathClosesWriterOnPrinterFailure() throws IOException {
        final Path path = tmp.resolve("hdr.csv");
        final CSVFormat f = b().setHeader("a").setSkipHeaderRecord(false).get();
        try (CSVPrinter p = f.print(path, StandardCharsets.UTF_8)) {
            assertEquals(1, p.getRecordCount());
        }
        assertEquals("a" + RS, new String(Files.readAllBytes(path), StandardCharsets.UTF_8));
        assertThrows(IOException.class, () -> CSVFormat.DEFAULT.print(tmp.resolve("no/such/dir/x.csv"), StandardCharsets.UTF_8));
    }

    @Test
    void printerWritesToSystemOut() throws IOException {
        final java.io.PrintStream original = System.out;
        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(bos, true));
        try {
            final CSVPrinter p = CSVFormat.DEFAULT.printer();
            p.printRecord("sys");
            p.flush();
        } finally {
            System.setOut(original);
        }
        assertEquals("sys" + RS, new String(bos.toByteArray(), StandardCharsets.UTF_8));
    }

    // ---- deprecated with* methods ----

    @SuppressWarnings("deprecation")
    @Test
    void deprecatedWithMethods() throws SQLException {
        final CSVFormat d = CSVFormat.DEFAULT;
        assertTrue(d.withAllowMissingColumnNames().getAllowMissingColumnNames());
        assertFalse(d.withAllowMissingColumnNames(false).getAllowMissingColumnNames());
        assertTrue(d.withAutoFlush(true).getAutoFlush());
        assertEquals(Character.valueOf('#'), d.withCommentMarker('#').getCommentMarker());
        assertEquals(Character.valueOf('#'), d.withCommentMarker(Character.valueOf('#')).getCommentMarker());
        assertEquals(';', d.withDelimiter(';').getDelimiter());
        assertEquals(Character.valueOf('\\'), d.withEscape('\\').getEscapeCharacter());
        assertEquals(Character.valueOf('\\'), d.withEscape(Character.valueOf('\\')).getEscapeCharacter());
        assertArrayEquals(new String[0], d.withFirstRecordAsHeader().getHeader());
        assertTrue(d.withFirstRecordAsHeader().getSkipHeaderRecord());
        assertArrayEquals(new String[] {"X", "Y"}, d.withHeader(E.class).getHeader());
        assertArrayEquals(new String[] {"a"}, d.withHeader("a").getHeader());
        final ResultSet rs = mock(ResultSet.class);
        final ResultSetMetaData md = mock(ResultSetMetaData.class);
        when(rs.getMetaData()).thenReturn(md);
        when(md.getColumnCount()).thenReturn(1);
        when(md.getColumnLabel(1)).thenReturn("q");
        assertArrayEquals(new String[] {"q"}, d.withHeader(rs).getHeader());
        assertArrayEquals(new String[] {"q"}, d.withHeader(md).getHeader());
        assertArrayEquals(new String[] {"1", "2"}, d.withHeaderComments(1, 2).getHeaderComments());
        assertTrue(d.withIgnoreEmptyLines().getIgnoreEmptyLines());
        assertFalse(d.withIgnoreEmptyLines(false).getIgnoreEmptyLines());
        assertTrue(d.withIgnoreHeaderCase().getIgnoreHeaderCase());
        assertFalse(d.withIgnoreHeaderCase(false).getIgnoreHeaderCase());
        assertTrue(d.withIgnoreSurroundingSpaces().getIgnoreSurroundingSpaces());
        assertFalse(d.withIgnoreSurroundingSpaces(false).getIgnoreSurroundingSpaces());
        assertEquals("N", d.withNullString("N").getNullString());
        assertEquals(Character.valueOf('\''), d.withQuote('\'').getQuoteCharacter());
        assertEquals(Character.valueOf('\''), d.withQuote(Character.valueOf('\'')).getQuoteCharacter());
        assertEquals(QuoteMode.ALL, d.withQuoteMode(QuoteMode.ALL).getQuoteMode());
        assertEquals("\r", d.withRecordSeparator('\r').getRecordSeparator());
        assertEquals("|", d.withRecordSeparator("|").getRecordSeparator());
        assertTrue(d.withSkipHeaderRecord().getSkipHeaderRecord());
        assertFalse(d.withSkipHeaderRecord(false).getSkipHeaderRecord());
        assertEquals(System.lineSeparator(), d.withSystemRecordSeparator().getRecordSeparator());
        assertTrue(d.withTrailingDelimiter().getTrailingDelimiter());
        assertFalse(d.withTrailingDelimiter(false).getTrailingDelimiter());
        assertTrue(d.withTrim().getTrim());
        assertFalse(d.withTrim(false).getTrim());
    }

    @Test
    void indexOfDelimiterPrefixViaMinimalQuoting() throws IOException {
        // the prefix check wraps around to the first delimiter char, so only repeated-char delimiters match a partial tail
        final CSVFormat f = b().setDelimiter("ab").get();
        assertEquals("xa", printOne(f, "xa", true));
        assertEquals("x", printOne(f, "x", true));
        assertEquals("a", printOne(f, "a", true));
        assertEquals("b", printOne(f, "b", true));
        final CSVFormat g = b().setDelimiter("aa").get();
        assertEquals("\"xa\"", printOne(g, "xa", true));
    }

    @Test
    void parseRoundTripForEveryPredefinedFormat() throws IOException {
        for (final CSVFormat.Predefined p : CSVFormat.Predefined.values()) {
            final CSVFormat f = p.getFormat();
            final String out = f.format("a", "b c", "d");
            try (CSVParser parser = f.parse(new StringReader(out + (f.getRecordSeparator() == null ? "" : f.getRecordSeparator())))) {
                assertEquals(Arrays.asList("a", "b c", "d"), parser.getRecords().get(0).toList(), p.name());
            }
        }
    }

    @Test
    void plainValueWithoutQuoteOrEscape() throws IOException {
        assertEquals("a,b", printOne(b().setQuote((Character) null).get(), "a,b", true));
    }

    @Test
    void emptyNullObjectWithExplicitMinimalMode() throws IOException {
        assertEquals("\"\"", printOne(b().setQuoteMode(QuoteMode.MINIMAL).get(), null, true));
        assertEquals("", printOne(b().setQuoteMode(QuoteMode.ALL).get(), null, true));
    }
}
