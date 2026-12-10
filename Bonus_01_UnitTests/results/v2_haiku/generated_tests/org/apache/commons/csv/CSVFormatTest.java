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
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CSVFormatTest {

    enum Col {
        id, name
    }

    private static String printed(final CSVFormat format, final Object... values) {
        return format.format(values);
    }

    @Test
    void defaultFormatProperties() {
        final CSVFormat f = CSVFormat.DEFAULT;
        assertEquals(',', f.getDelimiter());
        assertEquals(",", f.getDelimiterString());
        assertEquals(Character.valueOf('"'), f.getQuoteCharacter());
        assertEquals("\r\n", f.getRecordSeparator());
        assertTrue(f.getIgnoreEmptyLines());
        assertNull(f.getEscapeCharacter());
        assertNull(f.getCommentMarker());
        assertNull(f.getQuoteMode());
        assertNull(f.getNullString());
        assertNull(f.getHeader());
        assertNull(f.getHeaderComments());
        assertFalse(f.getTrim());
        assertFalse(f.getTrailingDelimiter());
        assertFalse(f.getTrailingData());
        assertFalse(f.getLenientEof());
        assertFalse(f.getIgnoreSurroundingSpaces());
        assertFalse(f.getIgnoreHeaderCase());
        assertFalse(f.getSkipHeaderRecord());
        assertFalse(f.getAllowMissingColumnNames());
        assertFalse(f.getAutoFlush());
        assertTrue(f.getAllowDuplicateHeaderNames());
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, f.getDuplicateHeaderMode());
        assertEquals(0, f.getMaxRows());
        assertFalse(f.isCommentMarkerSet());
        assertFalse(f.isEscapeCharacterSet());
        assertFalse(f.isNullStringSet());
        assertTrue(f.isQuoteCharacterSet());
    }

    @Test
    void predefinedFormatsHaveTheirDocumentedSettings() {
        assertSame(CSVFormat.DEFAULT, CSVFormat.Predefined.Default.getFormat());
        assertSame(CSVFormat.EXCEL, CSVFormat.Predefined.Excel.getFormat());
        assertSame(CSVFormat.MYSQL, CSVFormat.Predefined.MySQL.getFormat());
        assertSame(CSVFormat.RFC4180, CSVFormat.Predefined.RFC4180.getFormat());
        assertSame(CSVFormat.TDF, CSVFormat.Predefined.TDF.getFormat());

        assertFalse(CSVFormat.EXCEL.getIgnoreEmptyLines());
        assertTrue(CSVFormat.EXCEL.getTrailingData());

        assertEquals('\t', CSVFormat.MYSQL.getDelimiter());
        assertEquals(Character.valueOf('\\'), CSVFormat.MYSQL.getEscapeCharacter());
        assertNull(CSVFormat.MYSQL.getQuoteCharacter());
        assertEquals("\\N", CSVFormat.MYSQL.getNullString());
        assertEquals(QuoteMode.ALL_NON_NULL, CSVFormat.MYSQL.getQuoteMode());
        assertEquals("\n", CSVFormat.MYSQL.getRecordSeparator());

        assertSame(CSVFormat.MYSQL, CSVFormat.valueOf("MySQL"));
    }

    @Test
    void predefinedNameLookupRejectsUnknownName() {
        assertThrows(IllegalArgumentException.class, () -> CSVFormat.valueOf("NoSuchFormat"));
    }

    @Test
    void newFormatUsesGivenDelimiter() {
        assertEquals(';', CSVFormat.newFormat(';').getDelimiter());
        assertEquals("a;b", printed(CSVFormat.newFormat(';'), "a", "b"));
    }

    @Test
    void builderCopiesAndRebuildsEqualFormats() {
        assertEquals(CSVFormat.DEFAULT, CSVFormat.Builder.create().get());
        assertEquals(CSVFormat.DEFAULT, CSVFormat.Builder.create(CSVFormat.DEFAULT).build());
        assertEquals(CSVFormat.DEFAULT, CSVFormat.DEFAULT.builder().get());
        assertEquals(';', CSVFormat.Builder.create(CSVFormat.DEFAULT).setDelimiter(';').get().getDelimiter());
        assertEquals(',', CSVFormat.DEFAULT.getDelimiter());
    }

    @Test
    void builderSetsMultiCharacterDelimiter() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").get();
        assertEquals("||", format.getDelimiterString());
    }

    @Test
    void headerIsTakenFromStringsEnumAndMetaData() throws SQLException {
        assertArrayEquals(new String[] { "a", "b" }, CSVFormat.DEFAULT.withHeader("a", "b").getHeader());
        assertArrayEquals(new String[] { "id", "name" }, CSVFormat.DEFAULT.withHeader(Col.class).getHeader());

        final ResultSetMetaData metaData = mock(ResultSetMetaData.class);
        when(metaData.getColumnCount()).thenReturn(2);
        when(metaData.getColumnLabel(1)).thenReturn("c1");
        when(metaData.getColumnLabel(2)).thenReturn("c2");
        assertArrayEquals(new String[] { "c1", "c2" }, CSVFormat.DEFAULT.withHeader(metaData).getHeader());

        final ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.getMetaData()).thenReturn(metaData);
        assertArrayEquals(new String[] { "c1", "c2" }, CSVFormat.DEFAULT.withHeader(resultSet).getHeader());
    }

    @Test
    void missingResultSetProducesNoHeader() throws SQLException {
        assertNull(CSVFormat.DEFAULT.withHeader((ResultSetMetaData) null).getHeader());
        assertNull(CSVFormat.DEFAULT.withHeader((ResultSet) null).getHeader());
    }

    @Test
    void firstRecordAsHeaderSetsEmptyHeaderAndSkipsRecord() {
        final CSVFormat format = CSVFormat.DEFAULT.withFirstRecordAsHeader();
        assertEquals(0, format.getHeader().length);
        assertTrue(format.getSkipHeaderRecord());
    }

    @Test
    void headerCommentsAreStored() {
        assertArrayEquals(new String[] { "c1", "c2" }, CSVFormat.DEFAULT.withHeaderComments("c1", "c2").getHeaderComments());
    }

    @Test
    void withAllowDuplicateHeaderNamesMapsToDuplicateHeaderMode() {
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, CSVFormat.DEFAULT.withAllowDuplicateHeaderNames().getDuplicateHeaderMode());
        assertEquals(DuplicateHeaderMode.ALLOW_EMPTY, CSVFormat.DEFAULT.withAllowDuplicateHeaderNames(false).getDuplicateHeaderMode());
    }

    @Test
    void withAllowMissingColumnNamesIsStored() {
        assertTrue(CSVFormat.DEFAULT.withAllowMissingColumnNames().getAllowMissingColumnNames());
        assertFalse(CSVFormat.DEFAULT.withAllowMissingColumnNames(false).getAllowMissingColumnNames());
    }

    @Test
    void recordSeparatorOptionsAreStored() {
        assertEquals("\n", CSVFormat.DEFAULT.withRecordSeparator('\n').getRecordSeparator());
        assertEquals("|", CSVFormat.DEFAULT.withRecordSeparator("|").getRecordSeparator());
        assertEquals(System.lineSeparator(), CSVFormat.DEFAULT.withSystemRecordSeparator().getRecordSeparator());
    }

    @Test
    void commentMarkerCanBeSetAndCleared() {
        final CSVFormat format = CSVFormat.DEFAULT.withCommentMarker('#');
        assertTrue(format.isCommentMarkerSet());
        assertEquals(Character.valueOf('#'), format.getCommentMarker());
        assertFalse(format.withCommentMarker((Character) null).isCommentMarkerSet());
    }

    @Test
    void escapeCharacterCanBeSetAndCleared() {
        final CSVFormat format = CSVFormat.DEFAULT.withEscape('\\');
        assertTrue(format.isEscapeCharacterSet());
        assertEquals('\\', format.getEscapeChar());
        assertFalse(format.withEscape((Character) null).isEscapeCharacterSet());
    }

    @Test
    void quoteCharacterCanBeSetAndCleared() {
        final CSVFormat format = CSVFormat.DEFAULT.withQuote('\'');
        assertEquals(Character.valueOf('\''), format.getQuoteCharacter());
        assertFalse(format.withQuote((Character) null).isQuoteCharacterSet());
    }

    @Test
    void nullStringIsStored() {
        assertEquals("NULL", CSVFormat.DEFAULT.withNullString("NULL").getNullString());
    }

    @Test
    void booleanOptionsAreStored() {
        assertTrue(CSVFormat.DEFAULT.withTrim().getTrim());
        assertFalse(CSVFormat.DEFAULT.withTrim(false).getTrim());
        assertFalse(CSVFormat.DEFAULT.withIgnoreEmptyLines(false).getIgnoreEmptyLines());
        assertTrue(CSVFormat.DEFAULT.withIgnoreHeaderCase().getIgnoreHeaderCase());
        assertFalse(CSVFormat.DEFAULT.withIgnoreHeaderCase(false).getIgnoreHeaderCase());
        assertTrue(CSVFormat.DEFAULT.withIgnoreSurroundingSpaces().getIgnoreSurroundingSpaces());
        assertFalse(CSVFormat.DEFAULT.withIgnoreSurroundingSpaces(false).getIgnoreSurroundingSpaces());
        assertTrue(CSVFormat.DEFAULT.withSkipHeaderRecord().getSkipHeaderRecord());
        assertFalse(CSVFormat.DEFAULT.withSkipHeaderRecord(false).getSkipHeaderRecord());
        assertTrue(CSVFormat.DEFAULT.withTrailingDelimiter().getTrailingDelimiter());
        assertFalse(CSVFormat.DEFAULT.withTrailingDelimiter(false).getTrailingDelimiter());
        assertTrue(CSVFormat.DEFAULT.withAutoFlush(true).getAutoFlush());
    }

    @Test
    void quoteModeIsStored() {
        assertEquals(QuoteMode.ALL, CSVFormat.DEFAULT.withQuoteMode(QuoteMode.ALL).getQuoteMode());
    }

    @Test
    void equalsComparesEveryAttribute() {
        final CSVFormat base = CSVFormat.DEFAULT;
        assertTrue(base.equals(base));
        assertFalse(base.equals(null));
        assertFalse(base.equals("not a format"));
        assertEquals(base, CSVFormat.DEFAULT.builder().get());
        assertEquals(base.hashCode(), CSVFormat.DEFAULT.builder().get().hashCode());

        assertNotEquals(base, base.withTrim());
        assertNotEquals(base, base.withIgnoreEmptyLines(false));
        assertNotEquals(base, base.withIgnoreHeaderCase());
        assertNotEquals(base, base.withIgnoreSurroundingSpaces());
        assertNotEquals(base, base.withSkipHeaderRecord());
        assertNotEquals(base, base.withTrailingDelimiter());
        assertNotEquals(base, base.withAllowMissingColumnNames());
        assertNotEquals(base, base.withAutoFlush(true));
        assertNotEquals(base, base.withCommentMarker('#'));
        assertNotEquals(base, base.withEscape('\\'));
        assertNotEquals(base, base.withQuote('\''));
        assertNotEquals(base, base.withQuote((Character) null));
        assertNotEquals(base, base.withNullString("x"));
        assertNotEquals(base, base.withQuoteMode(QuoteMode.ALL));
        assertNotEquals(base, base.withRecordSeparator("\n"));
        assertNotEquals(base, base.withHeader("a"));
        assertNotEquals(base, base.withHeaderComments("c"));
        assertNotEquals(base, base.withAllowDuplicateHeaderNames(false));
        assertNotEquals(base, CSVFormat.newFormat(';'));
    }

    @Test
    void toStringDescribesSettings() {
        assertEquals("Delimiter=<,> QuoteChar=<\"> RecordSeparator=<" + Constants.CRLF + "> EmptyLines:ignored SkipHeaderRecord:false",
                CSVFormat.DEFAULT.toString());
        assertEquals("Delimiter=<,> Escape=<\\> QuoteChar=<\"> QuoteMode=<NONE> CommentStart=<#> NullString=<NULL> RecordSeparator=<\n> "
                + "EmptyLines:ignored SurroundingSpaces:ignored IgnoreHeaderCase:ignored SkipHeaderRecord:true HeaderComments:[c] Header:[a, b]",
                CSVFormat.DEFAULT.builder().setEscape('\\').setQuoteMode(QuoteMode.NONE).setCommentMarker('#').setNullString("NULL")
                        .setRecordSeparator('\n').setIgnoreSurroundingSpaces(true).setIgnoreHeaderCase(true).setSkipHeaderRecord(true)
                        .setHeaderComments("c").setHeader("a", "b").get().toString());
    }

    @Test
    void formatProducesMinimalQuotingByDefault() {
        assertEquals("a,\"b,c\",\"d\"\"e\"", printed(CSVFormat.DEFAULT, "a", "b,c", "d\"e"));
        assertEquals("a,,b", printed(CSVFormat.DEFAULT, "a", null, "b"));
        assertEquals("a,", printed(CSVFormat.DEFAULT, "a", ""));
        assertEquals("\"\"", printed(CSVFormat.DEFAULT, ""));
        assertEquals("x y", printed(CSVFormat.DEFAULT, "x y"));
        assertEquals("\"abc \"", printed(CSVFormat.DEFAULT, "abc "));
        assertEquals("\" x\"", printed(CSVFormat.DEFAULT, " x"));
        assertEquals("\"a\nb\"", printed(CSVFormat.DEFAULT, "a\nb"));
        assertEquals("\"a\rb\"", printed(CSVFormat.DEFAULT, "a\rb"));
        assertEquals("1,2.5", printed(CSVFormat.DEFAULT, 1, 2.5));
    }

    @Test
    void minimalQuotingQuotesValuesStartingWithLowAsciiCharacters() {
        // Any leading character up to '#' forces quoting, even when no comment marker is configured.
        assertEquals("\"#x\"", printed(CSVFormat.DEFAULT, "#x"));
        assertEquals("\"#x\"", printed(CSVFormat.DEFAULT.withCommentMarker('#'), "#x"));
        assertEquals("a#x", printed(CSVFormat.DEFAULT, "a#x"));
    }

    @Test
    void quoteModeAllQuotesEveryNonNullValue() {
        final CSVFormat format = CSVFormat.DEFAULT.withQuoteMode(QuoteMode.ALL);
        assertEquals("\"a\",,\"1\"", printed(format, "a", null, 1));
    }

    @Test
    void quoteModeAllNonNullQuotesNonNullValues() {
        final CSVFormat format = CSVFormat.DEFAULT.withQuoteMode(QuoteMode.ALL_NON_NULL);
        assertEquals("\"a\",", printed(format, "a", null));
    }

    @Test
    void quoteModeNonNumericLeavesNumbersUnquoted() {
        final CSVFormat format = CSVFormat.DEFAULT.withQuoteMode(QuoteMode.NON_NUMERIC);
        assertEquals("\"a\",1,2.5", printed(format, "a", 1, 2.5));
    }

    @Test
    void nullStringReplacesNullValues() {
        assertEquals("a,NULL", printed(CSVFormat.DEFAULT.withNullString("NULL"), "a", null));
        assertEquals("\"a\",\"NULL\"", printed(CSVFormat.DEFAULT.builder().setNullString("NULL").setQuoteMode(QuoteMode.ALL).get(), "a", null));
    }

    @Test
    void quoteModeNoneEscapesSpecialCharacters() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setEscape('\\').setQuoteMode(QuoteMode.NONE).get();
        assertEquals("a\\,b,x\\ny", printed(format, "a,b", "x\ny"));
    }

    @Test
    void escapeWithoutQuoteCharacterEscapesDelimiters() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').get();
        assertEquals("a\\,b", printed(format, "a,b"));
    }

    @Test
    void noQuoteAndNoEscapeWritesValuesVerbatim() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuote((Character) null).get();
        assertEquals("a,b", printed(format, "a", "b"));
    }

    @Test
    void escapedDelimiterStraddlingEndOfValueIsEscaped() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").setEscape('\\').setQuoteMode(QuoteMode.NONE).get();
        assertEquals("a\\|", printed(format, "a|"));
        // The fields are joined with the two-character delimiter "||".
        assertEquals("a|b||c\\|\\|d", printed(format, "a|b", "c||d"));
    }

    @Test
    void trailingDelimiterAddsDelimiterBeforeRecordSeparator() {
        final CSVFormat format = CSVFormat.DEFAULT.withTrailingDelimiter();
        assertEquals("a,b,", printed(format, "a", "b"));
    }

    @Test
    void trimRemovesSurroundingWhitespaceOnPrint() {
        assertEquals("a,b", printed(CSVFormat.DEFAULT.withTrim(), " a ", "b"));
        assertEquals("\" a \",b", printed(CSVFormat.DEFAULT, " a ", "b"));
    }

    @Test
    void trimHelperTrimsOnlyWhenEnabled() {
        assertEquals("a", CSVFormat.DEFAULT.withTrim().trim(" a "));
        assertEquals(" a ", CSVFormat.DEFAULT.trim(" a "));
    }

    @Test
    void printRecordAndPrintWriteToAppendable() throws IOException {
        final StringBuilder sb = new StringBuilder();
        CSVFormat.DEFAULT.printRecord(sb, "a", "b");
        assertEquals("a,b\r\n", sb.toString());

        final StringBuilder single = new StringBuilder();
        CSVFormat.DEFAULT.print("x", single, false);
        assertEquals(",x", single.toString());

        final StringBuilder first = new StringBuilder();
        CSVFormat.DEFAULT.print("x", first, true);
        assertEquals("x", first.toString());
    }

    @Test
    void printlnWritesTrailingDelimiterAndRecordSeparator() throws IOException {
        final StringBuilder sb = new StringBuilder();
        CSVFormat.DEFAULT.println(sb);
        assertEquals("\r\n", sb.toString());

        final StringBuilder trailing = new StringBuilder();
        CSVFormat.DEFAULT.withTrailingDelimiter().println(trailing);
        assertEquals(",\r\n", trailing.toString());

        final StringBuilder noSeparator = new StringBuilder();
        CSVFormat.DEFAULT.builder().setRecordSeparator((String) null).get().println(noSeparator);
        assertEquals("", noSeparator.toString());
    }

    @Test
    void printsReaderContentsQuotedWhenQuoting() throws IOException {
        final StringBuilder sb = new StringBuilder();
        CSVFormat.DEFAULT.print(new StringReader("a\"b"), sb, true);
        assertEquals("\"a\"\"b\"", sb.toString());
    }

    @Test
    void printsReaderContentsEscapedWhenNotQuoting() throws IOException {
        final StringBuilder sb = new StringBuilder();
        CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').get().print(new StringReader("a,b"), sb, true);
        assertEquals("a\\,b", sb.toString());
    }

    @Test
    void printsReaderContentsVerbatimWithoutQuoteOrEscape() throws IOException {
        final StringBuilder sb = new StringBuilder();
        CSVFormat.DEFAULT.builder().setQuote((Character) null).get().print(new StringReader("a,b"), sb, false);
        assertEquals(",a,b", sb.toString());
    }

    @Test
    void printsInputStreamAsBase64() throws IOException {
        final StringBuilder sb = new StringBuilder();
        CSVFormat.DEFAULT.print(new ByteArrayInputStream("hi".getBytes(StandardCharsets.UTF_8)), sb, true);
        assertEquals("\"aGk=\"", sb.toString());
    }

    @Test
    void printerWritesRecordsToAppendable() throws IOException {
        final StringBuilder sb = new StringBuilder();
        try (CSVPrinter printer = CSVFormat.DEFAULT.print(sb)) {
            printer.printRecord("a", "b");
        }
        assertEquals("a,b\r\n", sb.toString());
    }

    @Test
    void printerWritesToFileAndPath(@TempDir final Path dir) throws IOException {
        final Path file = dir.resolve("out.csv");
        try (CSVPrinter printer = CSVFormat.DEFAULT.print(file, StandardCharsets.UTF_8)) {
            printer.printRecord("a", "b");
        }
        assertEquals("a,b\r\n", new String(Files.readAllBytes(file), StandardCharsets.UTF_8));

        final Path other = dir.resolve("other.csv");
        try (CSVPrinter printer = CSVFormat.DEFAULT.print(other.toFile(), StandardCharsets.UTF_8)) {
            printer.printRecord("c");
        }
        assertEquals("c\r\n", new String(Files.readAllBytes(other), StandardCharsets.UTF_8));
    }

    @Test
    void printerWithoutArgumentsWritesToStandardOutput() throws IOException {
        final PrintStream original = System.out;
        final ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, "UTF-8"));
        try {
            final CSVPrinter printer = CSVFormat.DEFAULT.printer();
            printer.printRecord("x");
            printer.flush();
        } finally {
            System.setOut(original);
        }
        assertEquals("x\r\n", new String(captured.toByteArray(), StandardCharsets.UTF_8));
    }

    @Test
    void parseReadsRecordsFromReader() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT;
        try (CSVParser parser = format.parse(new StringReader("a,b\n"))) {
            assertEquals("a", parser.iterator().next().get(0));
        }
    }

    @Test
    void formatsCanBeSerialized() throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(CSVFormat.DEFAULT.withTrim().withHeader("a", "b"));
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            final CSVFormat copy = (CSVFormat) in.readObject();
            assertEquals(CSVFormat.DEFAULT.withTrim().withHeader("a", "b"), copy);
            assertTrue(copy.getTrim());
        }
    }

    @Test
    void copyAndCloneHelpersProduceEqualIndependentValues() {
        final CSVFormat copy = CSVFormat.copy(CSVFormat.DEFAULT);
        assertEquals(CSVFormat.DEFAULT, copy);
        assertNotSame(CSVFormat.DEFAULT, copy);
        assertNull(CSVFormat.copy(null));

        final String[] values = { "a", "b" };
        final String[] cloned = CSVFormat.clone(values);
        assertArrayEquals(values, cloned);
        assertNotSame(values, cloned);
        assertNull(CSVFormat.clone((String[]) null));
    }

    @Test
    void blankHelperTreatsNullAndWhitespaceAsBlank() {
        assertTrue(CSVFormat.isBlank(null));
        assertTrue(CSVFormat.isBlank(""));
        assertTrue(CSVFormat.isBlank(" \t"));
        assertFalse(CSVFormat.isBlank("a"));
    }

    @Test
    void toStringArrayConvertsElementsAndKeepsNulls() {
        assertNull(CSVFormat.toStringArray(null));
        assertArrayEquals(new String[] { "1", null }, CSVFormat.toStringArray(new Object[] { 1, null }));
    }

    @Test
    void trimHelperRemovesControlAndSpaceCharacters() {
        final CharSequence same = "a";
        assertSame(same, CSVFormat.trim(same));
        assertEquals("a", CSVFormat.trim(new StringBuilder(" a \t")).toString());
        assertEquals("", CSVFormat.trim(new StringBuilder("   ")).toString());
        final StringBuilder noPadding = new StringBuilder("a");
        assertSame(noPadding, CSVFormat.trim(noPadding));
    }

    @Test
    void useRowAndUseMaxRowsRespectLimit() {
        final CSVFormat limited = CSVFormat.DEFAULT.builder().setMaxRows(2).get();
        assertTrue(limited.useMaxRows());
        assertTrue(limited.useRow(2));
        assertFalse(limited.useRow(3));
        assertEquals(2, limited.getMaxRows());

        assertFalse(CSVFormat.DEFAULT.useMaxRows());
        assertTrue(CSVFormat.DEFAULT.useRow(Long.MAX_VALUE));
    }

    @Test
    void duplicateHeaderNamesAreRejectedWhenDisallowed() {
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CSVFormat.DEFAULT.builder().setHeader("a", "a").setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get());
        assertEquals("The header contains a duplicate name: \"a\" in [a, a]. If this is valid then use CSVFormat.Builder.setDuplicateHeaderMode().",
                e.getMessage());
    }

    @Test
    void repeatedBlankNamesAreAllowedOnlyWithAllowEmpty() {
        final CSVFormat allowEmpty = CSVFormat.DEFAULT.builder().setHeader("", " ").setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).get();
        assertEquals(2, allowEmpty.getHeader().length);

        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CSVFormat.DEFAULT.builder().setHeader("", "").setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get());
        assertEquals("The header contains a duplicate name: \"\" in [, ]. If this is valid then use CSVFormat.Builder.setDuplicateHeaderMode().",
                e.getMessage());
    }

    @Test
    void delimiterMayNotBeQuoteCharacter() {
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CSVFormat.DEFAULT.builder().setDelimiter(',').setQuote(',').get());
        assertEquals("The quoteChar character and the delimiter cannot be the same (',')", e.getMessage());
    }

    @Test
    void delimiterMayNotBeEscapeCharacter() {
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CSVFormat.DEFAULT.builder().setEscape(',').get());
        assertEquals("The escape character and the delimiter cannot be the same (',')", e.getMessage());
    }

    @Test
    void delimiterMayNotBeCommentMarker() {
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CSVFormat.DEFAULT.builder().setDelimiter('#').setCommentMarker('#').get());
        assertEquals("The comment start character and the delimiter cannot be the same ('#')", e.getMessage());
    }

    @Test
    void quoteCharacterMayNotBeCommentMarker() {
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CSVFormat.DEFAULT.builder().setQuote('#').setCommentMarker('#').get());
        assertEquals("The comment start character and the quoteChar cannot be the same ('#')", e.getMessage());
    }

    @Test
    void escapeCharacterMayNotBeCommentMarker() {
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CSVFormat.DEFAULT.builder().setEscape('#').setCommentMarker('#').get());
        assertEquals("The comment start and the escape character cannot be the same ('#')", e.getMessage());
    }

    @Test
    void quoteModeNoneRequiresEscapeCharacter() {
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NONE).get());
        assertEquals("Quote mode set to NONE but no escape character is set", e.getMessage());
    }

    @Test
    void valueOfReturnsNamedPredefinedFormat() {
        assertSame(CSVFormat.RFC4180, CSVFormat.valueOf("RFC4180"));
    }

    @Test
    void builderRejectsLineBreaksAndEmptyDelimiter() {
        assertEquals("The comment start marker character cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setCommentMarker('\n')).getMessage());
        assertEquals("The escape character cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setEscape('\r')).getMessage());
        assertEquals("The quoteCharacter cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setQuote('\n')).getMessage());
        assertEquals("The delimiter cannot be a line break",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setDelimiter("a\nb")).getMessage());
        assertEquals("The delimiter cannot be empty",
                assertThrows(IllegalArgumentException.class, () -> CSVFormat.DEFAULT.builder().setDelimiter("")).getMessage());
    }

    @Test
    void headerFromNullEnumClassIsNull() {
        assertNull(CSVFormat.DEFAULT.withHeader((Class<? extends Enum<?>>) null).getHeader());
    }

    @Test
    void allowDuplicateHeaderNamesFlagReflectsMode() {
        assertFalse(CSVFormat.DEFAULT.withAllowDuplicateHeaderNames(false).getAllowDuplicateHeaderNames());
        assertTrue(CSVFormat.DEFAULT.withAllowDuplicateHeaderNames(true).getAllowDuplicateHeaderNames());
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, CSVFormat.DEFAULT.withAllowDuplicateHeaderNames(true).getDuplicateHeaderMode());
    }

    @Test
    void escapeCharacterIsNulWhenUnset() {
        assertEquals(0, (int) CSVFormat.DEFAULT.getEscapeChar());
    }

    @Test
    void inputStreamIsWrittenUnquotedWhenNoQuoteCharacter() throws IOException {
        final StringBuilder sb = new StringBuilder();
        CSVFormat.DEFAULT.builder().setQuote((Character) null).get().print(new ByteArrayInputStream("hi".getBytes(StandardCharsets.UTF_8)), sb, true);
        assertEquals("aGk=", sb.toString());
    }

    @Test
    void readerIsCopiedToWriterWhenNoQuoteCharacter() throws IOException {
        final StringWriter out = new StringWriter();
        CSVFormat.DEFAULT.builder().setQuote((Character) null).get().print(new StringReader("a,b"), out, true);
        assertEquals("a,b", out.toString());
    }

    @Test
    void escapedCommentMarkerAndCarriageReturnInValues() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').setCommentMarker('#').get();
        assertEquals("\\#a", printed(format, "#a"));
        assertEquals("a\\rb", printed(format, "a\rb"));
    }

    @Test
    void escapableDelimiterIsEscapedWithoutStraddleCheck() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter('t').setQuote((Character) null).setEscape('\\').get();
        assertEquals("a\\tb", printed(format, "atb"));
    }

    @Test
    void readerValuesAreEscapedIncludingCommentMarker() throws IOException {
        final StringBuilder sb = new StringBuilder();
        CSVFormat.DEFAULT.builder().setQuote((Character) null).setEscape('\\').setCommentMarker('#').get()
                .print(new StringReader("#a,b"), sb, true);
        assertEquals("\\#a\\,b", sb.toString());
    }

    @Test
    void noneQuoteModeEscapesReaderContentAndKeepsTrailingLineBreak() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setEscape('\\').setQuoteMode(QuoteMode.NONE).get();
        final StringBuilder sb = new StringBuilder();
        format.print(new StringReader("a,b\nc\r\\d\""), sb, true);
        assertEquals("a\\,b\\nc\\r\\\\d\\\"", sb.toString());

        final StringBuilder trailing = new StringBuilder();
        format.print(new StringReader("x\n"), trailing, true);
        assertEquals("x\\n", trailing.toString());
    }

    @Test
    void readerEscapesMultiCharacterDelimiterAcrossLookAhead() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").setEscape('\\').setQuoteMode(QuoteMode.NONE).get();
        final StringBuilder sb = new StringBuilder();
        format.print(new StringReader("a||b|"), sb, true);
        assertEquals("a\\|\\|b\\|", sb.toString());
    }

    @Test
    void minimalQuotingQuotesLeadingCustomCommentMarkerAndEscapesInsideQuotes() {
        assertEquals("\"~x\"", printed(CSVFormat.DEFAULT.withCommentMarker('~'), "~x"));
        assertEquals("\"a\\\\b\"", printed(CSVFormat.DEFAULT.withEscape('\\'), "a\\b"));
    }

    @Test
    void minimalQuotingQuotesTrailingNonAsciiWhitespace() {
        assertEquals("\"abc \"", printed(CSVFormat.DEFAULT, "abc "));
    }

    @Test
    void minimalQuotingQuotesValueEndingWithPartialMultiCharacterDelimiter() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").get();
        assertEquals("\"a|\"", printed(format, "a|"));
        assertEquals("a", printed(format, "a"));
    }

    @Test
    void trimOfTrailingWhitespaceOnlyKeepsLeadingCharacters() {
        assertEquals("a", CSVFormat.trim(new StringBuilder("a  ")).toString());
    }

    @Test
    void toStringOmitsEmptyLinesWhenNotIgnored() {
        assertEquals("Delimiter=<,> QuoteChar=<\"> RecordSeparator=<" + Constants.CRLF + "> SkipHeaderRecord:false",
                CSVFormat.DEFAULT.withIgnoreEmptyLines(false).toString());
    }

    @Test
    void builderAllowDuplicateHeaderNamesSetsMode() {
        assertEquals(DuplicateHeaderMode.ALLOW_ALL, CSVFormat.DEFAULT.builder().setAllowDuplicateHeaderNames(true).get().getDuplicateHeaderMode());
        assertEquals(DuplicateHeaderMode.ALLOW_EMPTY, CSVFormat.DEFAULT.builder().setAllowDuplicateHeaderNames(false).get().getDuplicateHeaderMode());
    }

    @Test
    void withDelimiterAndIgnoreEmptyLinesReturnConfiguredFormats() {
        assertEquals(';', CSVFormat.DEFAULT.withDelimiter(';').getDelimiter());
        assertTrue(CSVFormat.DEFAULT.withIgnoreEmptyLines(false).builder().setIgnoreEmptyLines(true).get().getIgnoreEmptyLines());
        assertTrue(CSVFormat.DEFAULT.withIgnoreEmptyLines().getIgnoreEmptyLines());
    }

    @Test
    void hashCodeChangesWithSettings() {
        final int base = CSVFormat.DEFAULT.hashCode();
        assertNotEquals(base, CSVFormat.DEFAULT.withTrim().hashCode());
        assertNotEquals(base, CSVFormat.DEFAULT.withNullString("x").hashCode());
        assertNotEquals(base, CSVFormat.DEFAULT.withHeader("a").hashCode());
        assertNotEquals(base, CSVFormat.DEFAULT.withHeaderComments("c").hashCode());
        assertNotEquals(base, CSVFormat.DEFAULT.withSkipHeaderRecord().hashCode());
    }

    @Test
    void nullStringQuotedWithDoubleQuotesWhenQuoteCharacterIsUnset() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setNullString("NULL").setQuote((Character) null).setQuoteMode(QuoteMode.ALL).get();
        assertEquals("a,\"NULL\"", printed(format, "a", null));
    }

    @Test
    void leadingNullIsQuotedOnlyInMinimalMode() {
        assertEquals("\"\",a", printed(CSVFormat.DEFAULT, null, "a"));
        assertEquals(",\"a\"", printed(CSVFormat.DEFAULT.withQuoteMode(QuoteMode.ALL), null, "a"));
    }

    @Test
    void valueThatIsOnlyADelimiterPrefixIsQuotedInMinimalMode() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").get();
        assertEquals("\"|\"", printed(format, "|"));
    }

    @Test
    void escapedMultiCharacterDelimiterPrefixesInNoneMode() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").setEscape('\\').setQuoteMode(QuoteMode.NONE).get();
        assertEquals("\\|", printed(format, "|"));
        assertEquals("\\|\\|", printed(format, "||"));
    }

    @Test
    void delimiterStartingWithStraddleCharacterIsNotEscapedPrefix() {
        // 'n' cannot be escaped as a straddling delimiter prefix, so the value is written unchanged.
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("nn").setEscape('\\').setQuoteMode(QuoteMode.NONE).get();
        assertEquals("xn", printed(format, "xn"));
    }

    @Test
    void readerValueWithEscapeCharacterDoublesEscapeWhenQuoted() throws IOException {
        final StringBuilder sb = new StringBuilder();
        CSVFormat.DEFAULT.withEscape('\\').print(new StringReader("a\\b"), sb, true);
        assertEquals("\"a\\\\b\"", sb.toString());
    }

    @Test
    void noneQuoteModeEscapesQuoteAndEscapeCharactersInValues() {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setEscape('\\').setQuoteMode(QuoteMode.NONE).get();
        assertEquals("a\\\"b\\\\c", printed(format, "a\"b\\c"));
    }

    @Test
    void deserializationRejectsFormatWhoseQuoteEqualsDelimiter() throws Exception {
        // A private copy, so that tampering with its field cannot affect the shared CSVFormat.DEFAULT constant.
        final CSVFormat format = CSVFormat.DEFAULT.builder().get();
        final java.lang.reflect.Field quote = CSVFormat.class.getDeclaredField("quoteCharacter");
        quote.setAccessible(true);
        quote.set(format, Character.valueOf(','));

        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(format);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            final java.io.InvalidObjectException e = assertThrows(java.io.InvalidObjectException.class, in::readObject);
            assertEquals("The quoteChar character and the delimiter cannot be the same (',')", e.getMessage());
        }
    }

    @Test
    void equalsDetectsLenientEofMaxRowsAndTrailingData() {
        assertNotEquals(CSVFormat.DEFAULT, CSVFormat.DEFAULT.builder().setLenientEof(true).get());
        assertNotEquals(CSVFormat.DEFAULT, CSVFormat.DEFAULT.builder().setMaxRows(3).get());
        assertNotEquals(CSVFormat.DEFAULT, CSVFormat.DEFAULT.builder().setTrailingData(true).get());
    }
}
