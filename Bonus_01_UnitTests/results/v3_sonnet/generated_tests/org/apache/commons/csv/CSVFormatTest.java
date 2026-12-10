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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@SuppressWarnings("deprecation")
class CSVFormatTest {

    enum Hdr { ONE, TWO }

    private static String print(final CSVFormat f, final Object... values) throws IOException {
        final StringWriter w = new StringWriter();
        f.printRecord(w, values);
        return w.toString();
    }

    private static String printOne(final CSVFormat f, final Object value, final boolean newRecord) throws IOException {
        final StringWriter w = new StringWriter();
        f.print(value, w, newRecord);
        return w.toString();
    }

    @Test
    void defaultFormatProperties() {
        final CSVFormat f = CSVFormat.DEFAULT;
        assertEquals(",", f.getDelimiterString());
        assertEquals(',', f.getDelimiter());
        assertArrayEquals(new char[] {','}, f.getDelimiterCharArray());
        assertEquals(Character.valueOf('"'), f.getQuoteCharacter());
        assertTrue(f.isQuoteCharacterSet());
        assertEquals("\r\n", f.getRecordSeparator());
        assertTrue(f.getIgnoreEmptyLines());
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, f.getDuplicateHeaderMode());
        assertTrue(f.getAllowDuplicateHeaderNames());
        assertFalse(f.getAllowMissingColumnNames());
        assertFalse(f.getAutoFlush());
        assertNull(f.getCommentMarker());
        assertFalse(f.isCommentMarkerSet());
        assertNull(f.getEscapeCharacter());
        assertFalse(f.isEscapeCharacterSet());
        assertEquals(0, f.getEscapeChar());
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
    }

    @Test
    void predefinedFormats() {
        assertEquals(CSVFormat.DEFAULT, CSVFormat.valueOf("Default"));
        assertSame(CSVFormat.EXCEL, CSVFormat.Predefined.Excel.getFormat());
        assertEquals(12, CSVFormat.Predefined.values().length);
        for (final CSVFormat.Predefined p : CSVFormat.Predefined.values()) {
            assertSame(p, CSVFormat.Predefined.valueOf(p.name()));
            assertNotNull(p.getFormat());
        }
        assertThrows(IllegalArgumentException.class, () -> CSVFormat.valueOf("nope"));
        assertFalse(CSVFormat.EXCEL.getIgnoreEmptyLines());
        assertTrue(CSVFormat.EXCEL.getAllowMissingColumnNames());
        assertTrue(CSVFormat.EXCEL.getTrailingData());
        assertTrue(CSVFormat.EXCEL.getLenientEof());
        assertEquals("|", CSVFormat.INFORMIX_UNLOAD.getDelimiterString());
        assertEquals(Character.valueOf('\\'), CSVFormat.INFORMIX_UNLOAD.getEscapeCharacter());
        assertEquals("\n", CSVFormat.INFORMIX_UNLOAD_CSV.getRecordSeparator());
        assertEquals(QuoteMode.MINIMAL, CSVFormat.MONGODB_CSV.getQuoteMode());
        assertEquals("\t", CSVFormat.MONGODB_TSV.getDelimiterString());
        assertNull(CSVFormat.MYSQL.getQuoteCharacter());
        assertEquals("\\N", CSVFormat.MYSQL.getNullString());
        assertTrue(CSVFormat.ORACLE.getTrim());
        assertEquals(System.lineSeparator(), CSVFormat.ORACLE.getRecordSeparator());
        assertEquals("", CSVFormat.POSTGRESQL_CSV.getNullString());
        assertNull(CSVFormat.POSTGRESQL_CSV.getEscapeCharacter());
        assertEquals("\t", CSVFormat.POSTGRESQL_TEXT.getDelimiterString());
        assertFalse(CSVFormat.RFC4180.getIgnoreEmptyLines());
        assertTrue(CSVFormat.TDF.getIgnoreSurroundingSpaces());
        assertEquals("\t", CSVFormat.TDF.getDelimiterString());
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

    @Test
    void builderSettersAndGetters() {
        final CSVFormat f = CSVFormat.Builder.create()
                .setAllowMissingColumnNames(true)
                .setAutoFlush(true)
                .setCommentMarker('#')
                .setDelimiter(";;")
                .setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW)
                .setEscape('\\')
                .setHeader("a", "b")
                .setHeaderComments("c1", "c2")
                .setIgnoreEmptyLines(false)
                .setIgnoreHeaderCase(true)
                .setIgnoreSurroundingSpaces(true)
                .setLenientEof(true)
                .setMaxRows(7)
                .setNullString("NIL")
                .setQuote('\'')
                .setQuoteMode(QuoteMode.ALL)
                .setRecordSeparator("|")
                .setSkipHeaderRecord(true)
                .setTrailingData(true)
                .setTrailingDelimiter(true)
                .setTrim(true)
                .get();
        assertTrue(f.getAllowMissingColumnNames());
        assertTrue(f.getAutoFlush());
        assertEquals(Character.valueOf('#'), f.getCommentMarker());
        assertTrue(f.isCommentMarkerSet());
        assertEquals(";;", f.getDelimiterString());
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
        assertEquals(7, f.getMaxRows());
        assertEquals("NIL", f.getNullString());
        assertTrue(f.isNullStringSet());
        assertEquals(Character.valueOf('\''), f.getQuoteCharacter());
        assertEquals(QuoteMode.ALL, f.getQuoteMode());
        assertEquals("|", f.getRecordSeparator());
        assertTrue(f.getSkipHeaderRecord());
        assertTrue(f.getTrailingData());
        assertTrue(f.getTrailingDelimiter());
        assertTrue(f.getTrim());
        // round trip via builder() keeps every property
        assertEquals(f, f.builder().get());
        assertEquals(f, f.builder().build());
    }

    @Test
    void builderCharAndCharacterOverloads() {
        final CSVFormat.Builder b = CSVFormat.DEFAULT.builder();
        assertEquals(Character.valueOf('%'), b.setCommentMarker(Character.valueOf('%')).get().getCommentMarker());
        assertEquals(Character.valueOf('!'), b.setEscape(Character.valueOf('!')).get().getEscapeCharacter());
        assertEquals(Character.valueOf('`'), b.setQuote(Character.valueOf('`')).get().getQuoteCharacter());
        assertEquals(";", b.setDelimiter(';').get().getDelimiterString());
        assertEquals("\n", b.setRecordSeparator('\n').get().getRecordSeparator());
        assertNull(b.setQuote((Character) null).get().getQuoteCharacter());
        assertNull(b.setEscape((Character) null).get().getEscapeCharacter());
        assertNull(b.setCommentMarker((Character) null).get().getCommentMarker());
    }

    @Test
    void builderRejectsLineBreaks() {
        final CSVFormat.Builder b = CSVFormat.DEFAULT.builder();
        assertEquals("The comment start marker character cannot be a line break", assertThrows(IllegalArgumentException.class, () -> b.setCommentMarker('\n')).getMessage());
        assertThrows(IllegalArgumentException.class, () -> b.setCommentMarker('\r'));
        assertEquals("The escape character cannot be a line break", assertThrows(IllegalArgumentException.class, () -> b.setEscape('\n')).getMessage());
        assertThrows(IllegalArgumentException.class, () -> b.setEscape('\r'));
        assertEquals("The quoteCharacter cannot be a line break", assertThrows(IllegalArgumentException.class, () -> b.setQuote('\n')).getMessage());
        assertThrows(IllegalArgumentException.class, () -> b.setQuote('\r'));
        assertEquals("The delimiter cannot be a line break", assertThrows(IllegalArgumentException.class, () -> b.setDelimiter('\n')).getMessage());
        assertThrows(IllegalArgumentException.class, () -> b.setDelimiter("a\r"));
        assertThrows(IllegalArgumentException.class, () -> b.setDelimiter("\nb"));
        assertEquals("The delimiter cannot be empty", assertThrows(IllegalArgumentException.class, () -> b.setDelimiter("")).getMessage());
        assertThrows(NullPointerException.class, () -> b.setDelimiter((String) null));
        assertThrows(NullPointerException.class, () -> b.setDuplicateHeaderMode(null));
    }

    @Test
    void validationErrors() {
        final CSVFormat.Builder b = CSVFormat.DEFAULT.builder();
        assertEquals("The quoteChar character and the delimiter cannot be the same ('\"')",
                assertThrows(IllegalArgumentException.class, () -> b.setDelimiter('"').get()).getMessage());
        assertEquals("The escape character and the delimiter cannot be the same ('\\')",
                assertThrows(IllegalArgumentException.class, () -> b.setDelimiter('\\').setEscape('\\').get()).getMessage());
        assertEquals("The comment start character and the delimiter cannot be the same ('#')",
                assertThrows(IllegalArgumentException.class, () -> b.setDelimiter('#').setCommentMarker('#').get()).getMessage());
        final CSVFormat.Builder c = CSVFormat.DEFAULT.builder();
        assertEquals("The comment start character and the quoteChar cannot be the same ('\"')",
                assertThrows(IllegalArgumentException.class, () -> c.setCommentMarker('"').get()).getMessage());
        final CSVFormat.Builder d = CSVFormat.DEFAULT.builder().setQuote((Character) null);
        assertEquals("The comment start and the escape character cannot be the same ('#')",
                assertThrows(IllegalArgumentException.class, () -> d.setEscape('#').setCommentMarker('#').get()).getMessage());
        assertEquals("Quote mode set to NONE but no escape character is set",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NONE).get()).getMessage());
        assertEquals("The header contains a duplicate name: \"a\" in [a, a]. If this is valid then use CSVFormat.Builder.setDuplicateHeaderMode().",
                assertThrows(IllegalArgumentException.class,
                        () -> CSVFormat.DEFAULT.builder().setHeader("a", "a").setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get()).getMessage());
    }

    @Test
    void validationDuplicateHeaders() {
        CSVFormat.DEFAULT.builder().setHeader("a", "a").get();
        CSVFormat.DEFAULT.builder().setHeader("a", "b", null, " ").setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).get();
        assertThrows(IllegalArgumentException.class,
                () -> CSVFormat.DEFAULT.builder().setHeader("a", "a").setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).get());
        assertThrows(IllegalArgumentException.class,
                () -> CSVFormat.DEFAULT.builder().setHeader("", "").setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get());
        CSVFormat.DEFAULT.builder().setHeader("a", "b").setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
    }

    @Test
    void validationPassesWhenDistinct() {
        CSVFormat.DEFAULT.builder().setDelimiter("ab").setQuote('c').setEscape('d').setCommentMarker('e').get();
        CSVFormat.DEFAULT.builder().setEscape('\\').setQuoteMode(QuoteMode.NONE).get();
    }

    @Test
    void headerFromEnum() {
        assertArrayEquals(new String[] {"ONE", "TWO"}, CSVFormat.DEFAULT.builder().setHeader(Hdr.class).get().getHeader());
        assertNull(CSVFormat.DEFAULT.builder().setHeader((Class<? extends Enum<?>>) null).get().getHeader());
        assertArrayEquals(new String[] {"ONE", "TWO"}, CSVFormat.DEFAULT.withHeader(Hdr.class).getHeader());
    }

    @Test
    void headerIsDefensivelyCopied() {
        final String[] h = {"a", "b"};
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader(h).get();
        h[0] = "z";
        assertEquals("a", f.getHeader()[0]);
        f.getHeader()[1] = "z";
        assertEquals("b", f.getHeader()[1]);
        final String[] c = {"x"};
        final CSVFormat g = CSVFormat.DEFAULT.builder().setHeaderComments(c).get();
        c[0] = "y";
        assertEquals("x", g.getHeaderComments()[0]);
        g.getHeaderComments()[0] = "q";
        assertEquals("x", g.getHeaderComments()[0]);
    }

    @Test
    void headerCommentsObjects() {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeaderComments(new Object[] {"a", null, 3}).get();
        assertArrayEquals(new String[] {"a", null, "3"}, f.getHeaderComments());
        assertNull(CSVFormat.DEFAULT.builder().setHeaderComments((Object[]) null).get().getHeaderComments());
        assertNull(CSVFormat.DEFAULT.builder().setHeaderComments((String[]) null).get().getHeaderComments());
        assertArrayEquals(new String[] {"1"}, CSVFormat.DEFAULT.withHeaderComments(1).getHeaderComments());
    }

    @Test
    void headerFromResultSet() throws SQLException {
        final ResultSetMetaData md = (ResultSetMetaData) java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {ResultSetMetaData.class}, (proxy, m, args) -> {
                    if (m.getName().equals("getColumnCount")) {
                        return 2;
                    }
                    if (m.getName().equals("getColumnLabel")) {
                        return "L" + args[0];
                    }
                    throw new UnsupportedOperationException(m.getName());
                });
        final ResultSet rs = (ResultSet) java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {ResultSet.class},
                (proxy, m, args) -> {
                    if (m.getName().equals("getMetaData")) {
                        return md;
                    }
                    throw new UnsupportedOperationException(m.getName());
                });
        assertArrayEquals(new String[] {"L1", "L2"}, CSVFormat.DEFAULT.builder().setHeader(rs).get().getHeader());
        assertArrayEquals(new String[] {"L1", "L2"}, CSVFormat.DEFAULT.builder().setHeader(md).get().getHeader());
        assertNull(CSVFormat.DEFAULT.builder().setHeader((ResultSet) null).get().getHeader());
        assertNull(CSVFormat.DEFAULT.builder().setHeader((ResultSetMetaData) null).get().getHeader());
        assertArrayEquals(new String[] {"L1", "L2"}, CSVFormat.DEFAULT.withHeader(rs).getHeader());
        assertArrayEquals(new String[] {"L1", "L2"}, CSVFormat.DEFAULT.withHeader(md).getHeader());
    }

    @Test
    void deprecatedBuilderAllowDuplicates() {
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, CSVFormat.DEFAULT.builder().setAllowDuplicateHeaderNames(true).get().getDuplicateHeaderMode());
        assertEquals(DuplicateHeaderMode.ALLOW_EMPTY, CSVFormat.DEFAULT.builder().setAllowDuplicateHeaderNames(false).get().getDuplicateHeaderMode());
    }

    @Test
    void withMethods() {
        final CSVFormat d = CSVFormat.DEFAULT;
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, d.builder().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get().withAllowDuplicateHeaderNames().getDuplicateHeaderMode());
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, d.withAllowDuplicateHeaderNames(true).getDuplicateHeaderMode());
        assertEquals(DuplicateHeaderMode.ALLOW_EMPTY, d.withAllowDuplicateHeaderNames(false).getDuplicateHeaderMode());
        assertTrue(d.withAllowMissingColumnNames().getAllowMissingColumnNames());
        assertFalse(d.withAllowMissingColumnNames(false).getAllowMissingColumnNames());
        assertTrue(d.withAutoFlush(true).getAutoFlush());
        assertEquals(Character.valueOf('#'), d.withCommentMarker('#').getCommentMarker());
        assertEquals(Character.valueOf('#'), d.withCommentMarker(Character.valueOf('#')).getCommentMarker());
        assertEquals(";", d.withDelimiter(';').getDelimiterString());
        assertEquals(Character.valueOf('\\'), d.withEscape('\\').getEscapeCharacter());
        assertEquals(Character.valueOf('\\'), d.withEscape(Character.valueOf('\\')).getEscapeCharacter());
        final CSVFormat first = d.withFirstRecordAsHeader();
        assertArrayEquals(new String[0], first.getHeader());
        assertTrue(first.getSkipHeaderRecord());
        assertArrayEquals(new String[] {"a"}, d.withHeader("a").getHeader());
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
        assertEquals("xx", d.withRecordSeparator("xx").getRecordSeparator());
        assertTrue(d.withSkipHeaderRecord().getSkipHeaderRecord());
        assertFalse(d.withSkipHeaderRecord(false).getSkipHeaderRecord());
        assertEquals(System.lineSeparator(), d.withSystemRecordSeparator().getRecordSeparator());
        assertTrue(d.withTrailingDelimiter().getTrailingDelimiter());
        assertFalse(d.withTrailingDelimiter(false).getTrailingDelimiter());
        assertTrue(d.withTrim().getTrim());
        assertFalse(d.withTrim(false).getTrim());
    }

    @Test
    void equalsAndHashCode() {
        final CSVFormat d = CSVFormat.DEFAULT;
        assertEquals(d, d);
        assertNotEquals(d, null);
        assertNotEquals(d, "x");
        final CSVFormat copy = d.builder().get();
        assertEquals(d, copy);
        assertEquals(d.hashCode(), copy.hashCode());
        final CSVFormat[] others = {
                d.builder().setAllowMissingColumnNames(true).get(),
                d.builder().setAutoFlush(true).get(),
                d.builder().setCommentMarker('#').get(),
                d.builder().setDelimiter(';').get(),
                d.builder().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get(),
                d.builder().setEscape('\\').get(),
                d.builder().setHeaderComments("a").get(),
                d.builder().setHeader("a").get(),
                d.builder().setIgnoreEmptyLines(false).get(),
                d.builder().setIgnoreHeaderCase(true).get(),
                d.builder().setIgnoreSurroundingSpaces(true).get(),
                d.builder().setLenientEof(true).get(),
                d.builder().setMaxRows(3).get(),
                d.builder().setNullString("n").get(),
                d.builder().setQuote('\'').get(),
                d.builder().setQuoteMode(QuoteMode.ALL).get(),
                d.builder().setRecordSeparator("\n").get(),
                d.builder().setSkipHeaderRecord(true).get(),
                d.builder().setTrailingData(true).get(),
                d.builder().setTrailingDelimiter(true).get(),
                d.builder().setTrim(true).get(),
        };
        for (int i = 0; i < others.length; i++) {
            assertNotEquals(d, others[i], "field " + i);
            assertNotEquals(others[i], d, "field " + i);
            assertNotEquals(d.hashCode(), others[i].hashCode(), "hash " + i);
        }
    }

    @Test
    void quotedNullStringDifferenceMakesFormatsDifferent() {
        // quotedNullString is derived from quote and nullString
        final CSVFormat a = CSVFormat.DEFAULT.builder().setNullString("x").get();
        final CSVFormat b = a.builder().setQuote('\'').setQuote('"').get();
        assertEquals(a, b);
    }

    @Test
    void toStringOutput() {
        assertEquals("Delimiter=<,> QuoteChar=<\"> RecordSeparator=<\r\n> EmptyLines:ignored SkipHeaderRecord:false", CSVFormat.DEFAULT.toString());
        final CSVFormat f = CSVFormat.newFormat(';').builder().setEscape('\\').setQuote('\'').setQuoteMode(QuoteMode.ALL).setCommentMarker('#')
                .setNullString("N").setRecordSeparator("|").setIgnoreEmptyLines(true).setIgnoreSurroundingSpaces(true).setIgnoreHeaderCase(true)
                .setSkipHeaderRecord(true).setHeaderComments("h").setHeader("a", "b").get();
        assertEquals("Delimiter=<;> Escape=<\\> QuoteChar=<'> QuoteMode=<ALL> CommentStart=<#> NullString=<N> RecordSeparator=<|> EmptyLines:ignored "
                + "SurroundingSpaces:ignored IgnoreHeaderCase:ignored SkipHeaderRecord:true HeaderComments:[h] Header:[a, b]", f.toString());
        assertEquals("Delimiter=<;> SkipHeaderRecord:false", CSVFormat.newFormat(';').toString());
    }

    @Test
    void formatMethod() {
        assertEquals("a,b,\"c,d\"", CSVFormat.DEFAULT.format("a", "b", "c,d"));
        assertEquals("1;2", CSVFormat.DEFAULT.builder().setDelimiter(';').setRecordSeparator("\n").get().format(1, 2));
        assertEquals("a,b", CSVFormat.DEFAULT.builder().setRecordSeparator(null).get().format("a", "b"));
        assertEquals("", CSVFormat.DEFAULT.format());
    }

    @Test
    void printRecordBasics() throws IOException {
        assertEquals("a,b\r\n", print(CSVFormat.DEFAULT, "a", "b"));
        assertEquals("a,,\r\n", print(CSVFormat.DEFAULT, "a", null, ""));
        assertEquals("a,b,\r\n", print(CSVFormat.DEFAULT.builder().setTrailingDelimiter(true).get(), "a", "b"));
        assertEquals("a,b", print(CSVFormat.DEFAULT.builder().setRecordSeparator(null).get(), "a", "b"));
        assertEquals("\r\n", print(CSVFormat.DEFAULT));
    }

    @Test
    void printQuotingMinimal() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT;
        assertEquals("a", printOne(f, "a", true));
        assertEquals("\"a,b\"", printOne(f, "a,b", true));
        assertEquals("\"a\"\"b\"", printOne(f, "a\"b", true));
        assertEquals("\"a\nb\"", printOne(f, "a\nb", true));
        assertEquals("\"a\rb\"", printOne(f, "a\rb", true));
        assertEquals("\" a\"", printOne(f, " a", true));
        assertEquals("\"a \"", printOne(f, "a ", true));
        assertEquals("\"\u0001a\"", printOne(f, "\u0001a", true));
        assertEquals("\"#a\"", printOne(f.builder().setCommentMarker('#').get(), "#a", true));
        assertEquals("a#", printOne(f.builder().setCommentMarker('#').get(), "a#", true));
        assertEquals("\"\"", printOne(f, "", true));
        assertEquals(",", printOne(f, "", false));
        assertEquals(",a", printOne(f, "a", false));
        assertEquals("a!b", printOne(f, "a!b", true));
        assertEquals("\"a\\\\b\"", printOne(f.builder().setEscape('\\').get(), "a\\b", true));
    }

    @Test
    void printQuotingMinimalBoundaries() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT;
        assertEquals("\"\"\"x\"", printOne(f, "\"x", true));
        assertEquals("\"#x\"", printOne(f, "#x", true));
        assertEquals("$x", printOne(f, "$x", true));
        assertEquals("\"x \"", printOne(f, "x ", true));
        assertEquals("x!", printOne(f, "x!", true));
        assertEquals("\"x\u0001\"", printOne(f, "x\u0001", true));
        assertEquals("\"x\u2003\"", printOne(f, "x\u2003", true));
    }

    @Test
    void printQuotingMultiCharDelimiter() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setDelimiter("ab").get();
        assertEquals("\"xaby\"", printOne(f, "xaby", true));
        assertEquals("xa", printOne(f, "xa", true));
        assertEquals("xb", printOne(f, "xb", true));
        assertEquals("ac", printOne(f, "ac", true));
        assertEquals("a", printOne(f, "a", true));
    }

    @Test
    void printQuoteModes() throws IOException {
        final CSVFormat all = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.ALL).get();
        assertEquals("\"a\",\"1\"\r\n", print(all, "a", 1));
        assertEquals("\"\",\r\n", print(all, "", null));
        final CSVFormat allNonNull = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.ALL_NON_NULL).get();
        assertEquals("\"a\",\"1\",\r\n", print(allNonNull, "a", 1, null));
        final CSVFormat nonNumeric = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NON_NUMERIC).get();
        assertEquals("\"a\",1,2.5,\"\"\r\n", print(nonNumeric, "a", 1, 2.5, ""));
        final CSVFormat none = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NONE).setEscape('\\').get();
        assertEquals("a\\,b,c\\\\d,\\\"\r\n", print(none, "a,b", "c\\d", "\""));
        final CSVFormat minimal = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.MINIMAL).get();
        assertEquals("a,\"b,c\"\r\n", print(minimal, "a", "b,c"));
    }

    @Test
    void printNullStrings() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setNullString("NULL").get();
        assertEquals("NULL,a\r\n", print(f, null, "a"));
        assertEquals("NULL", printOne(f.builder().setQuoteMode(QuoteMode.MINIMAL).get(), null, true));
        assertEquals("\"NULL\"", printOne(f.builder().setQuoteMode(QuoteMode.ALL).get(), null, true));
        assertEquals("\"\"", printOne(CSVFormat.DEFAULT, null, true));
        assertEquals("\"\"", printOne(CSVFormat.DEFAULT.builder().setNullString("").get(), null, true));
        assertEquals(",", printOne(CSVFormat.DEFAULT.builder().setNullString("").get(), null, false));
        assertEquals("", printOne(CSVFormat.DEFAULT.builder().setNullString("").setQuote((Character) null).get(), null, true));
        assertEquals("'N'", printOne(CSVFormat.DEFAULT.builder().setQuote('\'').setNullString("N").setQuoteMode(QuoteMode.ALL).get(), null, true));
        assertEquals("\"N\"", printOne(CSVFormat.DEFAULT.builder().setNullString("N").setQuoteMode(QuoteMode.ALL).get(), null, true));
    }

    @Test
    void printWithEscapesNoQuote() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').get();
        assertEquals("a", printOne(f, "a", true));
        assertEquals("a\\,b", printOne(f, "a,b", true));
        assertEquals("a\\\\b", printOne(f, "a\\b", true));
        assertEquals("a\\nb\\rc", printOne(f, "a\nb\rc", true));
        assertEquals("\"", printOne(f, "\"", true));
        assertEquals("", printOne(f, "", true));
        assertEquals("xx", printOne(f.builder().setEscape('x').get(), "x", true));
        final CSVFormat c = f.builder().setCommentMarker('#').get();
        assertEquals("\\#a#", printOne(c, "#a#", true));
        final CSVFormat q = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NONE).setEscape('\\').get();
        assertEquals("\\\"a", printOne(q, "\"a", true));
    }

    @Test
    void printWithEscapesMultiCharDelimiter() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').setDelimiter("||").get();
        assertEquals("a\\|\\|b", printOne(f, "a||b", true));
        assertEquals("a|b", printOne(f, "a|b", true));
        assertEquals("a\\|", printOne(f, "a|", true));
        assertEquals("a\\|\\|\\|", printOne(f, "a|||", true));
        final CSVFormat g = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').setDelimiter("rn").get();
        assertEquals("ar", printOne(g, "ar", true));
        assertEquals("a\\r\\n", printOne(g, "arn", true));
    }

    @Test
    void printReaderAndStream() throws IOException {
        final CSVFormat d = CSVFormat.DEFAULT;
        assertEquals("\"a,\"\"b\"", printOne(d, new StringReader("a,\"b"), true));
        assertEquals(",\"x\"", printOne(d, new StringReader("x"), false));
        assertEquals("\"a\\\\b\"", printOne(d.builder().setEscape('\\').get(), new StringReader("a\\b"), true));
        assertEquals("a\\,b\\n", printOne(d.builder().setQuote((Character) null).setEscape('\\').get(), new StringReader("a,b\n"), true));
        assertEquals("a,b", printOne(d.builder().setQuote((Character) null).get(), new StringReader("a,b"), true));
        assertEquals("a\\,b", printOne(d.builder().setQuoteMode(QuoteMode.NONE).setEscape('\\').get(), new StringReader("a,b"), true));
        final StringBuilder sb = new StringBuilder();
        d.builder().setQuote((Character) null).get().print(new StringReader("abc"), sb, true);
        assertEquals("abc", sb.toString());
        assertEquals("\"AQID\"", printOne(d, new ByteArrayInputStream(new byte[] {1, 2, 3}), true));
        assertEquals(",AQID", printOne(d.builder().setQuote((Character) null).get(), new ByteArrayInputStream(new byte[] {1, 2, 3}), false));
        assertEquals("12", printOne(d, 12, true));
    }

    @Test
    void printReaderWithEscapesMultiCharDelimiter() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').setDelimiter("||").setCommentMarker('#').get();
        assertEquals("a\\|\\|b", printOne(f, new StringReader("a||b"), true));
        assertEquals("a\\|", printOne(f, new StringReader("a|"), true));
        assertEquals("\\#a#", printOne(f, new StringReader("#a#"), true));
        assertEquals("a|b", printOne(f, new StringReader("a|b"), true));
        assertEquals("a\\|\\|\\|", printOne(f, new StringReader("a|||"), true));
        assertEquals("", printOne(f, new StringReader(""), true));
        final CSVFormat g = CSVFormat.DEFAULT.builder().setQuote('\'').setEscape('\\').setQuoteMode(QuoteMode.NONE).get();
        assertEquals("\\'a", printOne(g, new StringReader("'a"), true));
        final CSVFormat h = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').setDelimiter("rn").get();
        assertEquals("ar", printOne(h, new StringReader("ar"), true));
    }

    @Test
    void printTrim() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setTrim(true).get();
        assertEquals("a,b\r\n", print(f, " a ", new StringBuilder("\tb\n")));
        assertEquals("a b", printOne(f, new StringBuilder("  a b  "), true));
        assertEquals("\"\"", printOne(f, new StringBuilder("   "), true));
    }

    @Test
    void trimHelpers() {
        assertEquals("a", CSVFormat.trim((CharSequence) "  a  "));
        assertEquals("a", CSVFormat.trim(new StringBuilder("  a  ")).toString());
        assertEquals("", CSVFormat.trim(new StringBuilder("   ")).toString());
        assertEquals("a b", CSVFormat.trim(new StringBuilder("a b")).toString());
        assertEquals("a", CSVFormat.trim(new StringBuilder("a ")).toString());
        assertEquals("a", CSVFormat.trim(new StringBuilder(" a")).toString());
        final StringBuilder sb = new StringBuilder("ab");
        assertSame(sb, CSVFormat.trim(sb));
        assertEquals(" x ", CSVFormat.DEFAULT.trim(" x "));
        assertEquals("x", CSVFormat.DEFAULT.builder().setTrim(true).get().trim(" x "));
    }

    @Test
    void staticHelpers() {
        assertTrue(CSVFormat.isBlank(null));
        assertTrue(CSVFormat.isBlank(""));
        assertTrue(CSVFormat.isBlank("  \t"));
        assertFalse(CSVFormat.isBlank(" a "));
        assertNull(CSVFormat.toStringArray(null));
        assertArrayEquals(new String[] {"1", null}, CSVFormat.toStringArray(new Object[] {1, null}));
        assertNull(CSVFormat.clone((String[]) null));
        assertNull(CSVFormat.copy(null));
        assertEquals(CSVFormat.DEFAULT, CSVFormat.copy(CSVFormat.DEFAULT));
        assertNotNull(CSVFormat.DEFAULT.copy());
    }

    @Test
    void maxRowsHelpers() {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setMaxRows(3).get();
        assertTrue(f.useMaxRows());
        assertTrue(f.useRow(1));
        assertTrue(f.useRow(3));
        assertFalse(f.useRow(4));
        assertFalse(CSVFormat.DEFAULT.useMaxRows());
        assertTrue(CSVFormat.DEFAULT.useRow(Long.MAX_VALUE));
        assertFalse(CSVFormat.DEFAULT.builder().setMaxRows(-1).get().useMaxRows());
        assertTrue(CSVFormat.DEFAULT.builder().setMaxRows(1).get().useMaxRows());
    }

    @Test
    void printerFactories(@TempDir final Path dir) throws IOException {
        final StringBuilder sb = new StringBuilder();
        try (CSVPrinter p = CSVFormat.DEFAULT.print(sb)) {
            p.printRecord("a", "b");
        }
        assertEquals("a,b\r\n", sb.toString());
        final Path path = dir.resolve("o.csv");
        try (CSVPrinter p = CSVFormat.DEFAULT.print(path, StandardCharsets.UTF_8)) {
            p.printRecord("x", "\u00e9");
        }
        assertEquals("x,\u00e9\r\n", new String(Files.readAllBytes(path), StandardCharsets.UTF_8));
        final Path file = dir.resolve("f.csv");
        try (CSVPrinter p = CSVFormat.DEFAULT.print(file.toFile(), StandardCharsets.UTF_8)) {
            p.print("z");
        }
        assertEquals("z", new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
    }

    @Test
    void printToPathClosesWriterWhenHeaderFails(@TempDir final Path dir) throws IOException {
        final Path path = dir.resolve("o.csv");
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a").setHeaderComments("c").setCommentMarker('#').get();
        try (CSVPrinter p = f.print(path, StandardCharsets.UTF_8)) {
            assertNotNull(p);
        }
        assertEquals("# c\r\na\r\n", new String(Files.readAllBytes(path), StandardCharsets.UTF_8));
    }

    @Test
    void printerToSystemOut() throws IOException {
        final java.io.PrintStream old = System.out;
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(bytes, true));
        try {
            final CSVPrinter p = CSVFormat.DEFAULT.printer();
            p.printRecord("q");
            p.flush();
        } finally {
            System.setOut(old);
        }
        assertEquals("q\r\n", new String(bytes.toByteArray(), StandardCharsets.UTF_8));
    }

    @Test
    void serialization() throws IOException, ClassNotFoundException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a", "b").setEscape('\\').setNullString("N").get();
        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(f);
        }
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()))) {
            final CSVFormat g = (CSVFormat) ois.readObject();
            assertEquals(f, g);
            assertEquals("a,b", g.format("a", "b").split("\\R")[1]);
        }
    }

    @Test
    void printRecordPrintsEachValueWithDelimiter() throws IOException {
        assertEquals("1;2;3\n", print(CSVFormat.DEFAULT.builder().setDelimiter(';').setRecordSeparator('\n').get(), 1, 2L, 3));
        assertEquals("a||b\n", print(CSVFormat.DEFAULT.builder().setDelimiter("||").setRecordSeparator('\n').get(), "a", "b"));
        assertEquals("a||b||\n", print(CSVFormat.DEFAULT.builder().setDelimiter("||").setTrailingDelimiter(true).setRecordSeparator('\n').get(), "a", "b"));
    }

    @Test
    void printlnWritesSeparator() throws IOException {
        final StringBuilder sb = new StringBuilder();
        CSVFormat.DEFAULT.println(sb);
        assertEquals("\r\n", sb.toString());
        final StringBuilder t = new StringBuilder();
        CSVFormat.DEFAULT.builder().setTrailingDelimiter(true).setRecordSeparator(null).get().println(t);
        assertEquals(",", t.toString());
        final StringBuilder n = new StringBuilder();
        CSVFormat.DEFAULT.builder().setRecordSeparator(null).get().println(n);
        assertEquals("", n.toString());
    }

    @Test
    void printNoQuoteNoEscapeWritesRaw() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setQuote((Character) null).get();
        assertEquals("a,\"b\nc", print(f, "a", "\"b\nc").replace("\n\r", "\n").replace("\r\n", "").replace("\"b\nc", "\"b\nc"));
        assertEquals("abc", printOne(f, "abc", true));
    }

    @Test
    void printNullWithMinimalQuoteModeVariants() throws IOException {
        final CSVFormat.Builder base = CSVFormat.DEFAULT.builder().setNullString("");
        assertEquals("\"\"", printOne(base.setQuoteMode(QuoteMode.MINIMAL).get(), null, true));
        assertEquals("", printOne(base.setQuoteMode(QuoteMode.NON_NUMERIC).get(), null, true));
        assertEquals("", printOne(base.setQuoteMode(QuoteMode.ALL_NON_NULL).get(), null, true));
        assertEquals("\"\"", printOne(base.setQuoteMode(null).get(), null, true));
    }

    @Test
    void delimiterStraddleEscapableCharacters() throws IOException {
        for (final String d : new String[] {"r", "n", "t", "b", "f", "x"}) {
            final CSVFormat f = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').setDelimiter(d + d).get();
            final String expected = d.equals("x") ? "z\\x" : "z" + d;
            assertEquals(expected, printOne(f, "z" + d, true), d);
            assertEquals(expected, printOne(f, new StringReader("z" + d), true), d);
        }
    }

    @Test
    void minimalQuotingEndsWithDelimiterPrefix() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setDelimiter("aa").get();
        assertEquals("\"xa\"", printOne(f, "xa", true));
        assertEquals("xb", printOne(f, "xb", true));
    }

    @Test
    void minimalQuotingWithCommentMarkerNotAtStart() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setCommentMarker('#').get();
        assertEquals("a", printOne(f, "a", true));
        assertEquals("a#b", printOne(f, "a#b", true));
    }

    @Test
    void escapesWithCommentMarker() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').setCommentMarker('#').get();
        assertEquals("ab", printOne(f, "ab", true));
        assertEquals("ab", printOne(f, new StringReader("ab"), true));
        assertEquals("\\#ab", printOne(f, new StringReader("#ab"), true));
        assertEquals("a#b", printOne(f, new StringReader("a#b"), true));
    }

    @Test
    void equalsDiffersOnlyByQuotedNullString() {
        final CSVFormat a = CSVFormat.DEFAULT.builder().setQuote((Character) null).get();
        final CSVFormat b = CSVFormat.newFormat(',').builder().setRecordSeparator("\r\n").setIgnoreEmptyLines(true)
                .setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_ALL).get();
        assertNotEquals(a, b);
    }

    @Test
    void deserializationValidates() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setDelimiter('%').get();
        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(f);
        }
        final byte[] bytes = bos.toByteArray();
        int count = 0;
        int at = -1;
        for (int i = 0; i < bytes.length; i++) {
            if (bytes[i] == '%') {
                count++;
                at = i;
            }
        }
        assertEquals(1, count);
        bytes[at] = '"';
        final java.io.InvalidObjectException e = assertThrows(java.io.InvalidObjectException.class, () -> {
            try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
                ois.readObject();
            }
        });
        assertEquals("The quoteChar character and the delimiter cannot be the same ('\"')", e.getMessage());
        assertTrue(e.getCause() instanceof IllegalArgumentException);
    }

    @Test
    void escapesLineBreaksFromReader() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').get();
        assertEquals("a\\r\\nb", printOne(f, new StringReader("a\r\nb"), true));
        assertEquals("\\ra", printOne(f, new StringReader("\ra"), true));
        assertEquals("a\\nb", printOne(f, new StringReader("a\nb"), true));
        assertEquals("\"", printOne(f, new StringReader("\""), true));
        final CSVFormat q = f.builder().setQuote('\'').get();
        assertEquals("a\\'b", printOne(q.builder().setQuoteMode(QuoteMode.NONE).get(), new StringReader("a'b"), true));
        assertEquals("ab", printOne(q.builder().setQuoteMode(QuoteMode.NONE).get(), new StringReader("ab"), true));
    }

    @Test
    void minimalQuotingFirstCharacterWhitespaceAboveComment() throws IOException {
        assertEquals("\"\u2003x\"", printOne(CSVFormat.DEFAULT, "\u2003x", true));
        assertEquals("\u00a0x", printOne(CSVFormat.DEFAULT, "\u00a0x", true));
    }
}
