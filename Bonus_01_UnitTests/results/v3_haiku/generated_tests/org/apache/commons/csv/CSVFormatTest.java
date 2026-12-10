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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintStream;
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
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CSVFormatTest {

    /** hashCode of {@code newFormat(',')}; all enum-typed fields are null, so the value is stable across JVMs. */
    private static final int HASH_OF_NEW_FORMAT_COMMA = 2074169132;

    enum Col { ONE, TWO }

    @TempDir
    Path tempDir;

    private static void assertInvalid(final String messagePrefix, final CSVFormat.Builder builder) {
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, builder::get);
        assertTrue(e.getMessage().startsWith(messagePrefix), e.getMessage());
    }

    @Test
    void defaultFormatProperties() {
        final CSVFormat f = CSVFormat.DEFAULT;
        assertEquals(',', f.getDelimiter());
        assertEquals(",", f.getDelimiterString());
        assertEquals(Character.valueOf('"'), f.getQuoteCharacter());
        assertTrue(f.isQuoteCharacterSet());
        assertNull(f.getEscapeCharacter());
        assertFalse(f.isEscapeCharacterSet());
        assertNull(f.getCommentMarker());
        assertFalse(f.isCommentMarkerSet());
        assertEquals("\r\n", f.getRecordSeparator());
        assertTrue(f.getIgnoreEmptyLines());
        assertFalse(f.getIgnoreSurroundingSpaces());
        assertNull(f.getNullString());
        assertFalse(f.isNullStringSet());
        assertNull(f.getQuoteMode());
        assertNull(f.getHeader());
        assertNull(f.getHeaderComments());
        assertFalse(f.getSkipHeaderRecord());
        assertFalse(f.getTrailingDelimiter());
        assertFalse(f.getTrailingData());
        assertFalse(f.getTrim());
        assertFalse(f.getIgnoreHeaderCase());
        assertFalse(f.getAllowMissingColumnNames());
        assertFalse(f.getAutoFlush());
        assertFalse(f.getLenientEof());
        assertEquals(0, f.getMaxRows());
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, f.getDuplicateHeaderMode());
        assertTrue(f.getAllowDuplicateHeaderNames());
    }

    @Test
    void predefinedFormatsAreAvailableByName() {
        assertEquals(12, CSVFormat.Predefined.values().length);
        for (final CSVFormat.Predefined predefined : CSVFormat.Predefined.values()) {
            assertNotNull(predefined.getFormat());
        }
        assertSame(CSVFormat.EXCEL, CSVFormat.Predefined.Excel.getFormat());
        assertEquals(CSVFormat.EXCEL, CSVFormat.valueOf("Excel"));
        assertSame(CSVFormat.DEFAULT, CSVFormat.Predefined.Default.getFormat());
        assertThrows(IllegalArgumentException.class, () -> CSVFormat.valueOf("excel"));
    }

    @Test
    void predefinedFormatsHaveDistinctCharacteristics() {
        assertEquals('\t', CSVFormat.TDF.getDelimiter());
        assertEquals('\t', CSVFormat.Predefined.MongoDBTsv.getFormat().getDelimiter());
        assertEquals(',', CSVFormat.RFC4180.getDelimiter());
        assertFalse(CSVFormat.RFC4180.getIgnoreEmptyLines());
        assertEquals(Character.valueOf('\\'), CSVFormat.MYSQL.getEscapeCharacter());
        assertEquals(Character.valueOf('"'), CSVFormat.POSTGRESQL_CSV.getQuoteCharacter());
    }

    @Test
    void newFormatSetsOnlyDelimiter() {
        final CSVFormat f = CSVFormat.newFormat('|');
        assertEquals('|', f.getDelimiter());
        assertNull(f.getQuoteCharacter());
        assertFalse(f.isQuoteCharacterSet());
    }

    @Test
    void builderCreatesAndCopiesFormats() {
        final CSVFormat copy = CSVFormat.DEFAULT.builder().get();
        assertEquals(CSVFormat.DEFAULT, copy);
        assertEquals(CSVFormat.DEFAULT, CSVFormat.DEFAULT.builder().build());
        assertEquals(CSVFormat.EXCEL, CSVFormat.Builder.create(CSVFormat.EXCEL).get());
        assertEquals(';', CSVFormat.Builder.create().setDelimiter(';').get().getDelimiter());
    }

    @Test
    void builderSetsDelimiterFromCharAndString() {
        assertEquals("::", CSVFormat.Builder.create().setDelimiter("::").get().getDelimiterString());
        assertEquals('x', CSVFormat.Builder.create().setDelimiter('x').get().getDelimiter());
    }

    @Test
    void builderRejectsEmptyOrLineBreakDelimiter() {
        final IllegalArgumentException empty = assertThrows(IllegalArgumentException.class,
                () -> CSVFormat.Builder.create().setDelimiter(""));
        assertEquals("The delimiter cannot be empty", empty.getMessage());
        final IllegalArgumentException lineBreak = assertThrows(IllegalArgumentException.class,
                () -> CSVFormat.Builder.create().setDelimiter("\n"));
        assertEquals("The delimiter cannot be a line break", lineBreak.getMessage());
        assertThrows(IllegalArgumentException.class, () -> CSVFormat.Builder.create().setDelimiter("a\rb"));
    }

    @Test
    void builderRejectsConflictingCharacters() {
        assertInvalid("The quoteChar character and the delimiter cannot be the same", CSVFormat.Builder.create().setQuote(','));
        assertInvalid("The escape character and the delimiter cannot be the same",
                CSVFormat.Builder.create().setEscape(',').setQuote((Character) null));
        assertInvalid("The comment start character and the delimiter cannot be the same",
                CSVFormat.Builder.create().setCommentMarker(',').setQuote((Character) null));
        assertInvalid("The comment start character and the quoteChar cannot be the same",
                CSVFormat.Builder.create().setCommentMarker('"'));
        assertInvalid("The comment start and the escape character cannot be the same",
                CSVFormat.Builder.create().setCommentMarker('\\').setEscape('\\'));
    }

    @Test
    void builderRejectsNoneQuoteModeWithoutEscape() {
        assertInvalid("Quote mode set to NONE but no escape character is set",
                CSVFormat.Builder.create().setQuoteMode(QuoteMode.NONE));
        assertNotNull(CSVFormat.Builder.create().setQuoteMode(QuoteMode.NONE).setEscape('\\').get());
    }

    @Test
    void builderRejectsDuplicateHeadersWhenNotAllowed() {
        assertInvalid("The header contains a duplicate name: \"a\"",
                CSVFormat.Builder.create().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).setHeader("a", "b", "a"));
        assertNotNull(CSVFormat.Builder.create().setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_ALL).setHeader("a", "a").get());
    }

    @Test
    void builderAllowsBlankDuplicatesOnlyInAllowEmptyMode() {
        assertInvalid("The header contains a duplicate name",
                CSVFormat.Builder.create().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).setHeader("", ""));
        assertNotNull(CSVFormat.Builder.create().setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).setHeader("", " ", "a").get());
        assertInvalid("The header contains a duplicate name",
                CSVFormat.Builder.create().setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).setHeader("a", "a"));
    }

    @Test
    void allowDuplicateHeaderNamesSwitchesMode() {
        final CSVFormat allowed = CSVFormat.Builder.create().setAllowDuplicateHeaderNames(true).get();
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, allowed.getDuplicateHeaderMode());
        assertTrue(allowed.getAllowDuplicateHeaderNames());
        final CSVFormat disallowed = CSVFormat.Builder.create().setAllowDuplicateHeaderNames(false).get();
        assertEquals(DuplicateHeaderMode.ALLOW_EMPTY, disallowed.getDuplicateHeaderMode());
        assertFalse(disallowed.getAllowDuplicateHeaderNames());
    }

    @Test
    void withAllowDuplicateHeaderNamesVariants() {
        assertTrue(CSVFormat.DEFAULT.withAllowDuplicateHeaderNames().getAllowDuplicateHeaderNames());
        assertEquals(DuplicateHeaderMode.ALLOW_EMPTY,
                CSVFormat.DEFAULT.withAllowDuplicateHeaderNames(false).getDuplicateHeaderMode());
    }

    @Test
    void withAllowMissingColumnNamesVariants() {
        assertTrue(CSVFormat.DEFAULT.withAllowMissingColumnNames().getAllowMissingColumnNames());
        assertFalse(CSVFormat.DEFAULT.withAllowMissingColumnNames(false).getAllowMissingColumnNames());
        assertTrue(CSVFormat.DEFAULT.builder().setAllowMissingColumnNames(true).get().getAllowMissingColumnNames());
    }

    @Test
    void withAutoFlushSetsFlag() {
        assertTrue(CSVFormat.DEFAULT.withAutoFlush(true).getAutoFlush());
    }

    @Test
    void withCommentMarkerSetsAndClearsMarker() {
        final CSVFormat f = CSVFormat.DEFAULT.withCommentMarker('#');
        assertEquals(Character.valueOf('#'), f.getCommentMarker());
        assertTrue(f.isCommentMarkerSet());
        assertNull(f.withCommentMarker((Character) null).getCommentMarker());
        assertEquals(Character.valueOf('%'), CSVFormat.DEFAULT.withCommentMarker('%').getCommentMarker());
    }

    @Test
    void withDelimiterAndQuoteAndEscape() {
        assertEquals(';', CSVFormat.DEFAULT.withDelimiter(';').getDelimiter());
        assertEquals(Character.valueOf('\''), CSVFormat.DEFAULT.withQuote('\'').getQuoteCharacter());
        assertNull(CSVFormat.DEFAULT.withQuote((Character) null).getQuoteCharacter());
        assertFalse(CSVFormat.DEFAULT.withQuote((Character) null).isQuoteCharacterSet());
        assertEquals(Character.valueOf('\\'), CSVFormat.DEFAULT.withEscape('\\').getEscapeCharacter());
        assertTrue(CSVFormat.DEFAULT.withEscape('\\').isEscapeCharacterSet());
        assertNull(CSVFormat.DEFAULT.withEscape((Character) null).getEscapeCharacter());
    }

    @Test
    void withFirstRecordAsHeaderUsesEmptyHeaderArray() {
        final String[] header = CSVFormat.DEFAULT.withFirstRecordAsHeader().getHeader();
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    @Test
    void withHeaderFromEnumUsesConstantNames() {
        assertArrayEquals(new String[] { "ONE", "TWO" }, CSVFormat.DEFAULT.withHeader(Col.class).getHeader());
        assertNull(CSVFormat.Builder.create().setHeader((Class<? extends Enum<?>>) null).get().getHeader());
    }

    @Test
    void withHeaderFromResultSetUsesColumnLabels() throws SQLException {
        final ResultSetMetaData metaData = mock(ResultSetMetaData.class);
        when(metaData.getColumnCount()).thenReturn(2);
        when(metaData.getColumnLabel(1)).thenReturn("id");
        when(metaData.getColumnLabel(2)).thenReturn("name");
        final ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.getMetaData()).thenReturn(metaData);
        assertArrayEquals(new String[] { "id", "name" }, CSVFormat.DEFAULT.withHeader(resultSet).getHeader());
        assertArrayEquals(new String[] { "id", "name" }, CSVFormat.DEFAULT.withHeader(metaData).getHeader());
        assertNull(CSVFormat.DEFAULT.withHeader((ResultSet) null).getHeader());
        assertNull(CSVFormat.DEFAULT.withHeader((ResultSetMetaData) null).getHeader());
    }

    @Test
    void headerArrayIsDefensivelyCopied() {
        final String[] source = { "a", "b" };
        final CSVFormat f = CSVFormat.DEFAULT.withHeader(source);
        source[0] = "changed";
        assertEquals("a", f.getHeader()[0]);
        f.getHeader()[1] = "changed";
        assertEquals("b", f.getHeader()[1]);
    }

    @Test
    void headerCommentsAreStoredAsStrings() {
        final CSVFormat f = CSVFormat.DEFAULT.withHeaderComments(1, "two", null);
        assertArrayEquals(new String[] { "1", "two", null }, f.getHeaderComments());
        assertArrayEquals(new String[] { "x" }, CSVFormat.DEFAULT.withHeaderComments("x").getHeaderComments());
        assertNull(CSVFormat.DEFAULT.withHeaderComments((Object[]) null).getHeaderComments());
    }

    @Test
    void withIgnoreFlagsSetTheirOptions() {
        assertTrue(CSVFormat.DEFAULT.withIgnoreEmptyLines().getIgnoreEmptyLines());
        assertFalse(CSVFormat.DEFAULT.withIgnoreEmptyLines(false).getIgnoreEmptyLines());
        assertTrue(CSVFormat.DEFAULT.withIgnoreHeaderCase().getIgnoreHeaderCase());
        assertFalse(CSVFormat.DEFAULT.withIgnoreHeaderCase(false).getIgnoreHeaderCase());
        assertTrue(CSVFormat.DEFAULT.withIgnoreSurroundingSpaces().getIgnoreSurroundingSpaces());
        assertFalse(CSVFormat.DEFAULT.withIgnoreSurroundingSpaces(false).getIgnoreSurroundingSpaces());
    }

    @Test
    void withNullStringAndQuoteModeAndRecordSeparator() {
        assertEquals("NULL", CSVFormat.DEFAULT.withNullString("NULL").getNullString());
        assertTrue(CSVFormat.DEFAULT.withNullString("NULL").isNullStringSet());
        assertEquals(QuoteMode.ALL, CSVFormat.DEFAULT.withQuoteMode(QuoteMode.ALL).getQuoteMode());
        assertEquals("|", CSVFormat.DEFAULT.withRecordSeparator("|").getRecordSeparator());
        assertEquals("\n", CSVFormat.DEFAULT.withRecordSeparator('\n').getRecordSeparator());
        assertEquals(System.lineSeparator(), CSVFormat.DEFAULT.withSystemRecordSeparator().getRecordSeparator());
    }

    @Test
    void withSkipHeaderRecordAndTrailingDelimiterAndTrim() {
        assertTrue(CSVFormat.DEFAULT.withSkipHeaderRecord().getSkipHeaderRecord());
        assertFalse(CSVFormat.DEFAULT.withSkipHeaderRecord(false).getSkipHeaderRecord());
        assertTrue(CSVFormat.DEFAULT.withTrailingDelimiter().getTrailingDelimiter());
        assertFalse(CSVFormat.DEFAULT.withTrailingDelimiter(false).getTrailingDelimiter());
        assertTrue(CSVFormat.DEFAULT.withTrim().getTrim());
        assertFalse(CSVFormat.DEFAULT.withTrim(false).getTrim());
    }

    @Test
    void trailingDataAndLenientEofAndMaxRowsViaBuilder() {
        final CSVFormat f = CSVFormat.Builder.create().setTrailingData(true).setLenientEof(true).setMaxRows(5).get();
        assertTrue(f.getTrailingData());
        assertTrue(f.getLenientEof());
        assertEquals(5, f.getMaxRows());
    }

    @Test
    void trimOnlyTrimsWhenTrimIsEnabled() {
        assertEquals("  a b\t", CSVFormat.DEFAULT.trim("  a b\t"));
        assertEquals("a b", CSVFormat.DEFAULT.withTrim().trim("  a b\t"));
    }

    @Test
    void staticTrimRemovesControlAndSpaceCharacters() {
        assertEquals("a", CSVFormat.trim(new StringBuilder(" a ")).toString());
        assertEquals("ab", CSVFormat.trim(new StringBuilder("ab")).toString());
        assertEquals("", CSVFormat.trim(new StringBuilder("   ")).toString());
        assertEquals("x", CSVFormat.trim(new StringBuilder("x ")).toString());
        assertEquals("x", CSVFormat.trim(new StringBuilder(" x")).toString());
        assertEquals("x", CSVFormat.trim((CharSequence) "x ").toString());
    }

    @Test
    void useRowAndUseMaxRowsFollowMaxRows() {
        assertFalse(CSVFormat.DEFAULT.useMaxRows());
        assertTrue(CSVFormat.DEFAULT.useRow(Long.MAX_VALUE));
        final CSVFormat limited = CSVFormat.DEFAULT.builder().setMaxRows(2).get();
        assertTrue(limited.useMaxRows());
        assertTrue(limited.useRow(2));
        assertFalse(limited.useRow(3));
    }

    @Test
    void isBlankIsTrueForNullOrWhitespace() {
        assertTrue(CSVFormat.isBlank(null));
        assertTrue(CSVFormat.isBlank(""));
        assertTrue(CSVFormat.isBlank(" \t "));
        assertFalse(CSVFormat.isBlank(" a "));
    }

    @Test
    void formatJoinsValuesWithoutRecordSeparator() {
        assertEquals("a,b", CSVFormat.DEFAULT.format("a", "b"));
        assertEquals("", CSVFormat.DEFAULT.format());
        assertEquals("\"a,b\",c", CSVFormat.DEFAULT.format("a,b", "c"));
        assertEquals("a|b", CSVFormat.newFormat('|').format("a", "b"));
    }

    @Test
    void printRecordWritesValuesAndSeparator() throws IOException {
        final StringBuilder out = new StringBuilder();
        CSVFormat.DEFAULT.printRecord(out, "a", 1, null);
        assertEquals("a,1,\r\n", out.toString());
    }

    @Test
    void printObjectValueWritesSingleField() throws IOException {
        final StringBuilder out = new StringBuilder();
        CSVFormat.DEFAULT.print("x", out, true);
        CSVFormat.DEFAULT.print("y", out, false);
        assertEquals("x,y", out.toString());
    }

    @Test
    void printAndParseThroughWriterAndReader() throws IOException {
        final StringWriter out = new StringWriter();
        try (org.apache.commons.csv.CSVPrinter printer = CSVFormat.DEFAULT.print(out)) {
            printer.printRecord("a", "b c");
        }
        assertEquals("a,b c\r\n", out.toString());
        try (CSVParser parser = CSVFormat.DEFAULT.parse(new StringReader(out.toString()))) {
            assertEquals(Arrays.asList("a", "b c"), parser.iterator().next().toList());
        }
    }

    @Test
    void printsAndParsesFiles() throws IOException {
        final Path file = tempDir.resolve("format.csv");
        try (org.apache.commons.csv.CSVPrinter printer = CSVFormat.DEFAULT.print(file, StandardCharsets.UTF_8)) {
            printer.printRecord("p", "q");
        }
        assertEquals("p,q\r\n", new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
        final File f = file.toFile();
        try (org.apache.commons.csv.CSVPrinter printer = CSVFormat.DEFAULT.print(f, StandardCharsets.UTF_8)) {
            printer.printRecord("r");
        }
        assertEquals("r\r\n", new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
    }

    @Test
    void printRecordEscapesWithEscapeCharacter() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').get();
        final StringBuilder out = new StringBuilder();
        format.printRecord(out, "a,b", "c");
        assertEquals("a\\,b,c\r\n", out.toString());
    }

    @Test
    void equalsAndHashCodeDependOnConfiguration() {
        assertEquals(CSVFormat.DEFAULT, CSVFormat.DEFAULT);
        assertEquals(CSVFormat.DEFAULT, CSVFormat.DEFAULT.builder().get());
        assertEquals(CSVFormat.DEFAULT.hashCode(), CSVFormat.DEFAULT.builder().get().hashCode());
        assertNotEquals(CSVFormat.DEFAULT, null);
        assertNotEquals(CSVFormat.DEFAULT, "CSVFormat");
        assertNotEquals(CSVFormat.DEFAULT, CSVFormat.TDF);
    }

    @Test
    void equalsDistinguishesEachProperty() {
        final List<CSVFormat> variants = Arrays.asList(
                CSVFormat.DEFAULT.withDelimiter(';'),
                CSVFormat.DEFAULT.withQuote('\''),
                CSVFormat.DEFAULT.withEscape('\\'),
                CSVFormat.DEFAULT.withCommentMarker('#'),
                CSVFormat.DEFAULT.withIgnoreEmptyLines(false),
                CSVFormat.DEFAULT.withIgnoreSurroundingSpaces(),
                CSVFormat.DEFAULT.withNullString("N"),
                CSVFormat.DEFAULT.withQuoteMode(QuoteMode.ALL),
                CSVFormat.DEFAULT.withRecordSeparator("\n"),
                CSVFormat.DEFAULT.withSkipHeaderRecord(),
                CSVFormat.DEFAULT.withTrailingDelimiter(),
                CSVFormat.DEFAULT.withTrim(),
                CSVFormat.DEFAULT.withIgnoreHeaderCase(),
                CSVFormat.DEFAULT.withAllowMissingColumnNames(),
                CSVFormat.DEFAULT.withAutoFlush(true),
                CSVFormat.DEFAULT.withHeader("h"),
                CSVFormat.DEFAULT.withHeaderComments("c"),
                CSVFormat.DEFAULT.withDelimiter(',').builder().setMaxRows(3).get(),
                CSVFormat.DEFAULT.builder().setLenientEof(true).get(),
                CSVFormat.DEFAULT.builder().setTrailingData(true).get(),
                CSVFormat.DEFAULT.withAllowDuplicateHeaderNames(false));
        for (final CSVFormat variant : variants) {
            assertNotEquals(CSVFormat.DEFAULT, variant, variant.toString());
        }
        assertNotEquals(CSVFormat.DEFAULT.withHeader("a"), CSVFormat.DEFAULT.withHeader("b"));
    }

    @Test
    void toStringIsStableForEqualFormats() {
        assertNotNull(CSVFormat.DEFAULT.toString());
        assertEquals(CSVFormat.DEFAULT.toString(), CSVFormat.DEFAULT.builder().get().toString());
        assertNotEquals(CSVFormat.DEFAULT.toString(), CSVFormat.TDF.toString());
    }

    @Test
    void copyKeepsEqualityButReturnsNewInstance() {
        final CSVFormat copy = CSVFormat.DEFAULT.withHeader("a", "b").builder().get();
        assertEquals(CSVFormat.DEFAULT.withHeader("a", "b"), copy);
        assertFalse(CSVFormat.DEFAULT.withHeader("a", "b") == copy);
    }

    @Test
    void valueOfMatchesPredefinedNames() {
        for (final CSVFormat.Predefined predefined : CSVFormat.Predefined.values()) {
            assertEquals(predefined.getFormat(), CSVFormat.valueOf(predefined.name()));
        }
    }

    @Test
    void characterAndDelimiterHelpersExposeArrays() {
        assertArrayEquals(new char[] { ',' }, CSVFormat.DEFAULT.getDelimiterCharArray());
        assertArrayEquals(new char[] { ':', ':' }, CSVFormat.Builder.create().setDelimiter("::").get().getDelimiterCharArray());
        assertEquals('"', CSVFormat.DEFAULT.getQuoteCharacter().charValue());
    }

    @Test
    void printerCreatedFromFormatUsesFormatSettings() throws IOException {
        final StringWriter out = new StringWriter();
        try (org.apache.commons.csv.CSVPrinter printer = CSVFormat.DEFAULT.withHeader("x").print(out)) {
            printer.printRecord("y");
        }
        assertEquals("x\r\ny\r\n", out.toString());
    }

    @Test
    void formatConvertsNonStringValues() {
        assertEquals("1,2", CSVFormat.DEFAULT.format(1, 2));
    }

    @Test
    void lineBreakCharactersAreRejectedAsSpecialCharacters() {
        assertEquals("The comment start marker character cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.Builder.create().setCommentMarker('\n')).getMessage());
        assertEquals("The comment start marker character cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.Builder.create().setCommentMarker('\r')).getMessage());
        assertEquals("The escape character cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.Builder.create().setEscape('\n')).getMessage());
        assertEquals("The escape character cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.Builder.create().setEscape('\r')).getMessage());
        assertEquals("The quoteCharacter cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.Builder.create().setQuote('\n')).getMessage());
        assertEquals("The quoteCharacter cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.Builder.create().setQuote('\r')).getMessage());
    }

    @Test
    void builderStoresHeaderCommentsGivenAsStrings() {
        assertArrayEquals(new String[] { "x", "y" }, CSVFormat.Builder.create().setHeaderComments("x", "y").get().getHeaderComments());
    }

    @Test
    void escapeCharacterIsZeroWhenUnset() {
        assertEquals(0, CSVFormat.DEFAULT.getEscapeChar());
        assertEquals('\\', CSVFormat.DEFAULT.withEscape('\\').getEscapeChar());
    }

    @Test
    void multiCharacterDelimiterPrefixAtEndOfValueIsQuoted() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("::").get();
        assertEquals("\"a:\"", format.format("a:"));
        assertEquals("a", format.format("a"));
        assertEquals("a:b", format.format("a:b"));
    }

    @Test
    void multiCharacterDelimiterPrefixAtEndOfValueIsEscaped() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("::").setQuote((Character) null).setEscape('\\').get();
        assertEquals("a\\:", format.format("a:"));
        assertEquals("a\\:\\:b", format.format("a::b"));
        assertEquals("a:b", format.format("a:b"));
    }

    @Test
    void readerValueEscapesDelimiterPrefixAtEnd() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("::").setQuote((Character) null).setEscape('\\').get();
        assertEquals("a\\:", format.format(new StringReader("a:")));
        assertEquals("a\\:\\:b", format.format(new StringReader("a::b")));
    }

    @Test
    void readerValueEscapesSpecialCharactersAndCommentMarker() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').setCommentMarker('#').get();
        assertEquals("\\#x", format.format(new StringReader("#x")));
        assertEquals("a#", format.format(new StringReader("a#")));
        assertEquals("a\\rb", format.format(new StringReader("a\rb")));
        assertEquals("\\n", format.format(new StringReader("\n")));
        assertEquals("a\\,b", format.format(new StringReader("a,b")));
    }

    @Test
    void readerValueStraddleCheckIsSkippedForEscapeLetterDelimiters() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("n:").setQuote((Character) null).setEscape('\\').get();
        assertEquals("a:", format.format(new StringReader("a:")));
    }

    @Test
    void readerValueWithoutDelimiterPrefixAtEndIsUnchanged() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("::").setQuote((Character) null).setEscape('\\').get();
        assertEquals("a,", format.format(new StringReader("a,")));
    }

    @Test
    void readerValueEscapesEscapeCharacterAndQuotesInNoneMode() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NONE).setEscape('\\').get();
        assertEquals("a\\\\b\\\"c", format.format(new StringReader("a\\b\"c")));
        final CSVFormat noQuote = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').get();
        assertEquals("a\\\\b", noQuote.format(new StringReader("a\\b")));
    }

    @Test
    void minimalQuotingTreatsCommentMarkerAndUnicodeWhitespaceAtStartAsSpecial() {
        assertEquals("\"%x\"", CSVFormat.DEFAULT.withCommentMarker('%').format("%x"));
        assertEquals("\" a\"", CSVFormat.DEFAULT.format(" a"));
    }

    @Test
    void readerValueWithDoubleQuoteAndEscapeUsesEscapeForQuotes() {
        final CSVFormat format = CSVFormat.DEFAULT.withEscape('\\');
        assertEquals("\"a\"\"b\\\\c\"", format.format(new StringReader("a\"b\\c")));
    }

    @Test
    void minimalQuotingOfValueContainingEscapeCharacterDoublesIt() {
        final CSVFormat format = CSVFormat.DEFAULT.withEscape('\\');
        assertEquals("\"a\\\\b\"", format.format("a\\b"));
    }

    @Test
    void minimalQuotingOfUnicodeWhitespaceAtEnd() {
        assertEquals("\"a\u2003\"", CSVFormat.DEFAULT.format("a\u2003"));
    }

    @Test
    void noneQuoteModeEscapesCommentMarkerAtStartAndQuoteCharacters() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NONE).setEscape('\\').setCommentMarker('#').get();
        assertEquals("\\#a", format.format("#a"));
        assertEquals("a\\\"b#c", format.format("a\"b#c"));
    }

    @Test
    void delimitersWithEscapeLettersPrintWithoutStraddleEscaping() {
        for (final char delimiter : "rntbfx".toCharArray()) {
            final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter(delimiter).setQuote((Character) null).setEscape('\\').get();
            // The value "c" contains no delimiter character, so it is written unchanged.
            assertEquals("a" + delimiter + "c", format.format("a", "c"));
        }
    }

    @Test
    void quoteModeAllWritesNullAsUnquotedEmptyOrQuotedNullString() {
        assertEquals(",\"x\"", CSVFormat.DEFAULT.withQuoteMode(QuoteMode.ALL).format(null, "x"));
        assertEquals("\"NULL\"", CSVFormat.DEFAULT.withNullString("NULL").withQuoteMode(QuoteMode.ALL).format((Object) null));
    }

    @Test
    void minimalQuoteModeQuotesLeadingEmptyNull() {
        assertEquals("\"\",x", CSVFormat.DEFAULT.withQuoteMode(QuoteMode.MINIMAL).format(null, "x"));
    }

    @Test
    void trimOnPrintRemovesSurroundingSpaces() {
        assertEquals("a", CSVFormat.DEFAULT.withTrim().format(" a "));
    }

    @Test
    void printerWritesToStandardOutput() throws IOException {
        final PrintStream original = System.out;
        final ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, "UTF-8"));
        try {
            CSVFormat.DEFAULT.printer().printRecord("a", "b");
        } finally {
            System.setOut(original);
        }
        assertEquals("a,b\r\n", new String(captured.toByteArray(), StandardCharsets.UTF_8));
    }

    @Test
    void readerValueIsCopiedToNonWriterAppendable() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuote((Character) null).get();
        final StringBuilder out = new StringBuilder();
        try (CSVPrinter printer = new CSVPrinter(out, format)) {
            printer.print(new StringReader("x,y"));
        }
        assertEquals("x,y", out.toString());
    }

    @Test
    void quotedReaderValueEscapesEscapeCharacter() {
        final CSVFormat format = CSVFormat.DEFAULT.withEscape('\\');
        assertEquals("\"a\\\\b\"", format.format(new StringReader("a\\b")));
    }

    @Test
    void newFormatToStringOmitsOptionalParts() {
        final String text = CSVFormat.newFormat('|').toString();
        assertTrue(text.startsWith("Delimiter=<|>"), text);
        assertFalse(text.contains("QuoteChar=<"), text);
        assertFalse(text.contains("RecordSeparator=<"), text);
    }

    @Test
    void withAllowDuplicateHeaderNamesTrueAllowsAllDuplicates() {
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, CSVFormat.DEFAULT.withAllowDuplicateHeaderNames(true).getDuplicateHeaderMode());
    }

    @Test
    void formatSurvivesSerializationRoundTrip() throws IOException, ClassNotFoundException {
        final CSVFormat format = CSVFormat.DEFAULT.withHeader("a", "b").withCommentMarker('#').withNullString("N");
        final CSVFormat copy = roundTrip(format);
        assertEquals(format, copy);
        assertArrayEquals(new String[] { "a", "b" }, copy.getHeader());
        assertEquals("N", copy.getNullString());
        assertEquals(Character.valueOf('#'), copy.getCommentMarker());
    }

    @Test
    void deserializationRejectsInvalidConfiguration() throws Exception {
        final CSVFormat format = CSVFormat.newFormat(',');
        final Field quote = CSVFormat.class.getDeclaredField("quoteCharacter");
        quote.setAccessible(true);
        quote.set(format, Character.valueOf(','));
        assertThrows(InvalidObjectException.class, () -> roundTrip(format));
    }

    private static CSVFormat roundTrip(final CSVFormat format) throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(format);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (CSVFormat) in.readObject();
        }
    }

    @Test
    void hashCodeIsDeterministicForNewFormat() {
        assertEquals(HASH_OF_NEW_FORMAT_COMMA, CSVFormat.newFormat(',').hashCode());
    }

    @Test
    void hashCodeChangesWhenAnyFieldChanges() {
        final CSVFormat base = CSVFormat.newFormat(',');
        final int baseHash = base.hashCode();
        assertNotEquals(baseHash, base.withDelimiter(';').hashCode());
        assertNotEquals(baseHash, base.withEscape('\\').hashCode());
        assertNotEquals(baseHash, base.withQuote('"').hashCode());
        assertNotEquals(baseHash, base.withCommentMarker('#').hashCode());
        assertNotEquals(baseHash, base.withNullString("N").hashCode());
        assertNotEquals(baseHash, base.withRecordSeparator("\n").hashCode());
        assertNotEquals(baseHash, base.withHeader("a", "b").hashCode());
        assertNotEquals(baseHash, base.withIgnoreEmptyLines(true).hashCode());
        assertNotEquals(baseHash, base.withIgnoreSurroundingSpaces(true).hashCode());
        assertNotEquals(baseHash, base.withIgnoreHeaderCase(true).hashCode());
        assertNotEquals(baseHash, base.withSkipHeaderRecord(true).hashCode());
        assertNotEquals(baseHash, base.withTrim(true).hashCode());
        assertNotEquals(baseHash, base.withTrailingDelimiter(true).hashCode());
        assertNotEquals(baseHash, base.withAutoFlush(true).hashCode());
        assertEquals(baseHash, CSVFormat.newFormat(',').hashCode());
    }

    @Test
    void toStringIncludesOptionalPartsOnlyWhenSet() {
        final CSVFormat base = CSVFormat.newFormat(',').withIgnoreEmptyLines(false);
        final String plain = base.toString();
        assertFalse(plain.contains("Escape=<"));
        assertFalse(plain.contains("QuoteChar=<"));
        assertFalse(plain.contains("QuoteMode=<"));
        assertFalse(plain.contains("CommentStart=<"));
        assertFalse(plain.contains("NullString=<"));
        assertFalse(plain.contains("RecordSeparator=<"));
        assertFalse(plain.contains("EmptyLines:ignored"));
        assertFalse(plain.contains("SurroundingSpaces:ignored"));
        assertFalse(plain.contains("IgnoreHeaderCase:ignored"));
        assertFalse(plain.contains("HeaderComments:"));
        assertFalse(plain.contains("Header:"));
        assertTrue(plain.contains("SkipHeaderRecord:false"));
        assertTrue(plain.startsWith("Delimiter=<,>"));

        assertTrue(base.withEscape('\\').toString().contains(" Escape=<\\>"));
        assertTrue(base.withQuote('"').toString().contains(" QuoteChar=<\">"));
        assertTrue(base.withQuoteMode(QuoteMode.ALL).toString().contains(" QuoteMode=<ALL>"));
        assertTrue(base.withCommentMarker('#').toString().contains(" CommentStart=<#>"));
        assertTrue(base.withNullString("N").toString().contains(" NullString=<N>"));
        assertTrue(base.withRecordSeparator("\n").toString().contains(" RecordSeparator=<\n>"));
        assertTrue(base.withIgnoreEmptyLines(true).toString().contains(" EmptyLines:ignored"));
        assertTrue(base.withIgnoreSurroundingSpaces(true).toString().contains(" SurroundingSpaces:ignored"));
        assertTrue(base.withIgnoreHeaderCase(true).toString().contains(" IgnoreHeaderCase:ignored"));
        assertTrue(base.withHeaderComments("c").toString().contains(" HeaderComments:[c]"));
        assertTrue(base.withHeader("a", "b").toString().contains(" Header:[a, b]"));
    }

    @Test
    void straddleCheckIsSkippedWhenDelimiterContainsEscapableLetter() {
        // 't' is one of the characters that cannot straddle, so a trailing 't' prefix must not be escaped.
        assertEquals("at", CSVFormat.DEFAULT.builder().setDelimiter("tt").setQuote((Character) null).setEscape('\\').get().format("at"));
    }

    @Test
    void valueEqualToDelimiterPrefixIsQuoted() {
        assertEquals("\":\"", CSVFormat.DEFAULT.builder().setDelimiter("::").get().format(":"));
    }

    @Test
    void valueStartingWithDelimiterPrefixIsEscapedFromStart() {
        assertEquals("\\:", CSVFormat.newFormat(',').builder().setDelimiter("::").setEscape('\\').get().format(":"));
    }

    @Test
    void delimiterInsideValueIsEscapedWithoutQuotes() {
        assertEquals("a\\:\\:bc", CSVFormat.newFormat(',').builder().setDelimiter("::").setEscape('\\').get().format("a::bc"));
    }

    @Test
    void hashSignAtStartIsQuotedByDefault() {
        assertEquals("\"#x\"", CSVFormat.DEFAULT.format("#x"));
    }

    @Test
    void trimReturnsSameInstanceWhenNothingToTrim() {
        final String value = "a";
        assertSame(value, CSVFormat.trim((CharSequence) value));
        assertEquals("a", CSVFormat.trim((CharSequence) " a").toString());
        assertEquals("a", CSVFormat.trim((CharSequence) "a ").toString());
        assertEquals("a", CSVFormat.trim((CharSequence) " a ").toString());
    }
}
