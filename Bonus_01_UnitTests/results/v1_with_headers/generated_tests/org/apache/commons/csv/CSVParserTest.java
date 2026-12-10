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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CSVParserTest {

    private static List<List<String>> parse(final CSVFormat f, final String s) throws IOException {
        try (CSVParser p = CSVParser.parse(s, f)) {
            return p.getRecords().stream().map(CSVRecord::toList).collect(Collectors.toList());
        }
    }

    private static List<String> l(final String... s) {
        return Arrays.asList(s);
    }

    @TempDir
    Path tmp;

    @Test
    void parsesSimpleRecords() throws IOException {
        assertEquals(Arrays.asList(l("a", "b"), l("c", "d")), parse(CSVFormat.DEFAULT, "a,b\nc,d\n"));
    }

    @Test
    void parsesEmptyInput() throws IOException {
        assertTrue(parse(CSVFormat.DEFAULT, "").isEmpty());
    }

    @Test
    void parsesEmptyFields() throws IOException {
        assertEquals(Collections.singletonList(l("", "", "")), parse(CSVFormat.DEFAULT, ",,\n"));
    }

    @Test
    void parsesQuotedFields() throws IOException {
        assertEquals(Collections.singletonList(l("a,b", "c\"d", "")), parse(CSVFormat.DEFAULT, "\"a,b\",\"c\"\"d\",\"\"\n"));
    }

    @Test
    void trailingDelimiterDropsLastEmptyValue() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setTrailingDelimiter(true).get();
        assertEquals(Arrays.asList(l("a", "b"), l("c", "d")), parse(f, "a,b,\nc,d,\n"));
        assertEquals(Collections.singletonList(l("a", "b")), parse(f, "a,b,"));
    }

    @Test
    void trailingDelimiterKeepsQuotedEmptyValue() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setTrailingDelimiter(true).get();
        assertEquals(Collections.singletonList(l("a", "")), parse(f, "a,\"\"\n"));
    }

    @Test
    void withoutTrailingDelimiterSettingKeepsEmptyValue() throws IOException {
        assertEquals(Collections.singletonList(l("a", "b", "")), parse(CSVFormat.DEFAULT, "a,b,\n"));
    }

    @Test
    void trimOption() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setTrim(true).get();
        assertEquals(Collections.singletonList(l("a", "b c", "")), parse(f, "  a , b c ,   \n"));
        assertEquals(Collections.singletonList(l("  a ")), parse(CSVFormat.DEFAULT, "  a \n"));
    }

    @Test
    void nullStringConversion() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setNullString("NULL").get();
        final List<CSVRecord> recs = CSVParser.parse("a,NULL,\"NULL\",\n", f).getRecords();
        assertEquals(1, recs.size());
        assertArrayEquals(new String[] {"a", null, null, ""}, recs.get(0).values());
    }

    @Test
    void nullStringWithStrictQuoteModeKeepsQuoted() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setNullString("NULL").setQuoteMode(QuoteMode.ALL_NON_NULL).get();
        final CSVRecord r = CSVParser.parse("NULL,\"NULL\"\n", f).getRecords().get(0);
        assertArrayEquals(new String[] {null, "NULL"}, r.values());
        final CSVFormat f2 = CSVFormat.DEFAULT.builder().setNullString("NULL").setQuoteMode(QuoteMode.NON_NUMERIC).get();
        assertArrayEquals(new String[] {null, "NULL"}, CSVParser.parse("NULL,\"NULL\"\n", f2).getRecords().get(0).values());
    }

    @Test
    void escapedNullStringIsNotNull() throws IOException {
        final CSVFormat f = CSVFormat.MYSQL;
        final CSVRecord r = CSVParser.parse("\\N\t\\\\N\n", f).getRecords().get(0);
        assertArrayEquals(new String[] {null, "\\N"}, r.values());
    }

    @Test
    void strictQuoteModeWithoutNullStringMapsEmptyToNull() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.ALL_NON_NULL).get();
        final CSVRecord r = CSVParser.parse("a,,\"\"\n", f).getRecords().get(0);
        assertArrayEquals(new String[] {"a", null, ""}, r.values());
        final CSVFormat f2 = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NON_NUMERIC).get();
        assertArrayEquals(new String[] {"a", null, ""}, CSVParser.parse("a,,\"\"\n", f2).getRecords().get(0).values());
        final CSVFormat f3 = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.MINIMAL).get();
        assertArrayEquals(new String[] {"a", "", ""}, CSVParser.parse("a,,\"\"\n", f3).getRecords().get(0).values());
    }

    @Test
    void emptyNullStringMatchesEmptyValues() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setNullString("").get();
        assertArrayEquals(new String[] {"a", null}, CSVParser.parse("a,\n", f).getRecords().get(0).values());
    }

    @Test
    void headerFromFirstRecord() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().get();
        try (CSVParser p = CSVParser.parse("x,y\n1,2\n", f)) {
            assertEquals(Arrays.asList("x", "y"), p.getHeaderNames());
            assertEquals(1, p.getHeaderMap().get("y").intValue());
            final List<CSVRecord> recs = p.getRecords();
            assertEquals(1, recs.size());
            assertEquals("2", recs.get(0).get("y"));
            assertEquals(2, p.getHeaderCount());
        }
    }

    @Test
    void headerFromFormatKeepsFirstRecordAsData() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a", "b").get();
        try (CSVParser p = CSVParser.parse("1,2\n", f)) {
            assertEquals(1, p.getRecords().size());
        }
    }

    @Test
    void skipHeaderRecordSkipsFirstLine() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a", "b").setSkipHeaderRecord(true).get();
        try (CSVParser p = CSVParser.parse("x,y\n1,2\n", f)) {
            final List<CSVRecord> recs = p.getRecords();
            assertEquals(1, recs.size());
            assertEquals("1", recs.get(0).get("a"));
            assertEquals(1, recs.get(0).getRecordNumber());
        }
    }

    @Test
    void headerOnEmptyInputGivesNoRecords() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().get();
        try (CSVParser p = CSVParser.parse("", f)) {
            assertTrue(p.getHeaderNames().isEmpty());
            assertNotNull(p.getHeaderMap());
            assertTrue(p.getHeaderMap().isEmpty());
            assertEquals(0, p.getHeaderCount());
            assertTrue(p.getRecords().isEmpty());
        }
    }

    @Test
    void noHeaderMeansNullMap() throws IOException {
        try (CSVParser p = CSVParser.parse("a", CSVFormat.DEFAULT)) {
            assertNull(p.getHeaderMap());
            assertNull(p.getHeaderMapRaw());
            assertTrue(p.getHeaderNames().isEmpty());
            assertEquals(0, p.getHeaderCount());
        }
    }

    @Test
    void headerNamesAreUnmodifiable() throws IOException {
        try (CSVParser p = CSVParser.parse("x\n", CSVFormat.DEFAULT.builder().setHeader().get())) {
            assertThrows(UnsupportedOperationException.class, () -> p.getHeaderNames().add("z"));
        }
    }

    @Test
    void headerMapIsACopy() throws IOException {
        try (CSVParser p = CSVParser.parse("x\n", CSVFormat.DEFAULT.builder().setHeader().get())) {
            p.getHeaderMap().put("z", 5);
            assertEquals(1, p.getHeaderMap().size());
        }
    }

    @Test
    void ignoreHeaderCase() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setIgnoreHeaderCase(true).get();
        try (CSVParser p = CSVParser.parse("Name,AGE\nbob,3\n", f)) {
            assertEquals("bob", p.getRecords().get(0).get("NAME"));
            assertEquals(2, p.getHeaderMap().size());
            assertTrue(p.getHeaderMap().containsKey("age"));
        }
    }

    @Test
    void headerCaseSensitiveByDefault() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().get();
        try (CSVParser p = CSVParser.parse("Name\nbob\n", f)) {
            assertFalse(p.getHeaderMap().containsKey("name"));
        }
    }

    @Test
    void missingHeaderNameFails() {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().get();
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a,,c\n", f));
        assertEquals("A header name is missing in [a, , c]", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a, ,c\n", f));
    }

    @Test
    void missingHeaderNameAllowed() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setAllowMissingColumnNames(true).get();
        try (CSVParser p = CSVParser.parse("a,,c\n1,2,3\n", f)) {
            assertEquals(Arrays.asList("a", "", "c"), p.getHeaderNames());
            assertEquals(3, p.getHeaderCount());
            assertTrue(p.getRecords().get(0).isConsistent());
        }
    }

    @Test
    void duplicateBlankHeadersNeedAllowEmpty() throws IOException {
        final CSVFormat disallow = CSVFormat.DEFAULT.builder().setHeader().setAllowMissingColumnNames(true)
                .setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a,,\n", disallow));
        final CSVFormat allowEmpty = CSVFormat.DEFAULT.builder().setHeader().setAllowMissingColumnNames(true)
                .setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).get();
        try (CSVParser p = CSVParser.parse("a,,\n1,2,3\n", allowEmpty)) {
            assertEquals(3, p.getHeaderCount());
            assertEquals(1, p.getHeaderMap().size() - 1);
        }
    }

    @Test
    void duplicateNamedHeaders() throws IOException {
        final CSVFormat allowAll = CSVFormat.DEFAULT.builder().setHeader().get();
        try (CSVParser p = CSVParser.parse("a,a\n1,2\n", allowAll)) {
            assertEquals(2, p.getHeaderCount());
            assertEquals(1, p.getHeaderMap().get("a").intValue());
            assertEquals(Arrays.asList("a", "a"), p.getHeaderNames());
        }
        final CSVFormat allowEmpty = CSVFormat.DEFAULT.builder().setHeader().setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).get();
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a,a\n", allowEmpty));
        assertTrue(e.getMessage().startsWith("The header contains a duplicate name: \"a\" in [a, a]."));
        final CSVFormat disallow = CSVFormat.DEFAULT.builder().setHeader().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a,a\n", disallow));
    }

    @Test
    void headerComment() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setCommentMarker('#').get();
        try (CSVParser p = CSVParser.parse("# hdr\nx,y\n1,2\n", f)) {
            assertTrue(p.hasHeaderComment());
            assertEquals("hdr", p.getHeaderComment());
            assertFalse(p.hasTrailerComment());
            assertNull(p.getTrailerComment());
        }
    }

    @Test
    void headerCommentWithSkippedExplicitHeader() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a", "b").setSkipHeaderRecord(true).setCommentMarker('#').get();
        try (CSVParser p = CSVParser.parse("#c1\n#c2\nx,y\n1,2\n", f)) {
            assertEquals("c1\nc2", p.getHeaderComment());
        }
    }

    @Test
    void noHeaderCommentWhenAbsent() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setCommentMarker('#').get();
        try (CSVParser p = CSVParser.parse("x,y\n", f)) {
            assertFalse(p.hasHeaderComment());
            assertNull(p.getHeaderComment());
        }
    }

    @Test
    void recordCommentsAndTrailerComment() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setCommentMarker('#').get();
        try (CSVParser p = CSVParser.parse("a\n#c1\n#c2\nb\n#end\n", f)) {
            final List<CSVRecord> recs = p.getRecords();
            assertEquals(2, recs.size());
            assertFalse(recs.get(0).hasComment());
            assertEquals("c1\nc2", recs.get(1).getComment());
            assertTrue(p.hasTrailerComment());
            assertEquals("end", p.getTrailerComment());
        }
    }

    @Test
    void recordNumbersAndPositions() throws IOException {
        try (CSVParser p = CSVParser.parse("ab,c\nd,e\nf,g\n", CSVFormat.DEFAULT)) {
            assertEquals(0, p.getRecordNumber());
            final List<CSVRecord> recs = p.getRecords();
            assertEquals(3, p.getRecordNumber());
            assertEquals(1, recs.get(0).getRecordNumber());
            assertEquals(3, recs.get(2).getRecordNumber());
            assertEquals(0, recs.get(0).getCharacterPosition());
            assertEquals(5, recs.get(1).getCharacterPosition());
            assertEquals(9, recs.get(2).getCharacterPosition());
        }
    }

    @Test
    void builderOffsetsAndRecordNumber() throws IOException {
        try (CSVParser p = CSVParser.builder().setReader(new StringReader("a\nb\n")).setFormat(CSVFormat.DEFAULT).setCharacterOffset(100)
                .setRecordNumber(10).get()) {
            final List<CSVRecord> recs = p.getRecords();
            assertEquals(10, recs.get(0).getRecordNumber());
            assertEquals(11, recs.get(1).getRecordNumber());
            assertEquals(100, recs.get(0).getCharacterPosition());
            assertEquals(102, recs.get(1).getCharacterPosition());
            assertEquals(100, recs.get(0).getBytePosition());
        }
    }

    @Test
    void builderByteOffsetOverridesCharacterOffset() throws IOException {
        try (CSVParser p = CSVParser.builder().setReader(new StringReader("a\n")).setCharacterOffset(5).setByteOffset(9).get()) {
            final CSVRecord r = p.getRecords().get(0);
            assertEquals(5, r.getCharacterPosition());
            assertEquals(9, r.getBytePosition());
        }
    }

    @Test
    void builderDefaultsToDefaultFormat() throws IOException {
        try (CSVParser p = CSVParser.builder().setReader(new StringReader("a,b\n")).get()) {
            assertEquals(l("a", "b"), p.getRecords().get(0).toList());
        }
    }

    @Test
    void bytePositionsTracked() throws IOException {
        try (CSVParser p = CSVParser.builder().setReader(new StringReader("\u00e9,a\nb\n")).setCharset(StandardCharsets.UTF_8).setTrackBytes(true)
                .get()) {
            final List<CSVRecord> recs = p.getRecords();
            assertEquals(0, recs.get(0).getBytePosition());
            assertEquals(5, recs.get(1).getBytePosition());
        }
    }

    @Test
    void bytePositionsNotTrackedByDefault() throws IOException {
        try (CSVParser p = CSVParser.builder().setReader(new StringReader("\u00e9,a\nb\n")).setCharset(StandardCharsets.UTF_8).get()) {
            final List<CSVRecord> recs = p.getRecords();
            assertEquals(0, recs.get(1).getBytePosition());
        }
    }

    @Test
    void lineNumberAndFirstEol() throws IOException {
        try (CSVParser p = CSVParser.parse("a\r\nb\r\n", CSVFormat.DEFAULT)) {
            assertNull(p.getFirstEndOfLine());
            assertEquals(0, p.getCurrentLineNumber());
            p.nextRecord();
            assertEquals("\r\n", p.getFirstEndOfLine());
            assertEquals(1, p.getCurrentLineNumber());
        }
    }

    @Test
    void iteratorSemantics() throws IOException {
        try (CSVParser p = CSVParser.parse("a\nb\n", CSVFormat.DEFAULT)) {
            final Iterator<CSVRecord> it = p.iterator();
            assertEquals("a", it.next().get(0)); // next without hasNext
            assertTrue(it.hasNext());
            assertTrue(it.hasNext());
            assertEquals("b", it.next().get(0));
            assertFalse(it.hasNext());
            assertThrows(NoSuchElementException.class, it::next);
            assertThrows(UnsupportedOperationException.class, it::remove);
        }
    }

    @Test
    void iteratorAfterCloseDoesNothing() throws IOException {
        final CSVParser p = CSVParser.parse("a\nb\n", CSVFormat.DEFAULT);
        final Iterator<CSVRecord> it = p.iterator();
        assertFalse(p.isClosed());
        p.close();
        assertTrue(p.isClosed());
        assertFalse(it.hasNext());
        final NoSuchElementException e = assertThrows(NoSuchElementException.class, it::next);
        assertEquals("CSVParser has been closed", e.getMessage());
    }

    @Test
    void nextWithoutRecordsMessage() throws IOException {
        try (CSVParser p = CSVParser.parse("", CSVFormat.DEFAULT)) {
            final NoSuchElementException e = assertThrows(NoSuchElementException.class, () -> p.iterator().next());
            assertEquals("No more CSV records available", e.getMessage());
        }
    }

    @Test
    void maxRowsLimitsRecords() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setMaxRows(2).get();
        assertEquals(Arrays.asList(l("a"), l("b")), parse(f, "a\nb\nc\nd\n"));
        assertEquals(Arrays.asList(l("a"), l("b"), l("c")), parse(CSVFormat.DEFAULT.builder().setMaxRows(3).get(), "a\nb\nc\n"));
        assertEquals(4, parse(CSVFormat.DEFAULT.builder().setMaxRows(0).get(), "a\nb\nc\nd\n").size());
    }

    @Test
    void streamAndGetRecords() throws IOException {
        try (CSVParser p = CSVParser.parse("a\nb\nc\n", CSVFormat.DEFAULT)) {
            assertEquals(3, p.stream().count());
        }
    }

    @Test
    void invalidParseSequenceAndUnexpectedToken() throws IOException {
        // exercised via the Lexer: a quote error surfaces as CSVException through the iterator wrapper
        try (CSVParser p = CSVParser.parse("\"a\"x\n", CSVFormat.DEFAULT)) {
            assertThrows(CSVException.class, p::nextRecord);
        }
    }

    @Test
    void iteratorWrapsIoFailureInUncheckedException() throws IOException {
        try (CSVParser p = CSVParser.parse("\"a\"x\n", CSVFormat.DEFAULT)) {
            assertThrows(java.io.UncheckedIOException.class, () -> p.iterator().hasNext());
        }
    }

    @Test
    void parseNullArgumentsFail() {
        assertThrows(NullPointerException.class, () -> CSVParser.parse((String) null, CSVFormat.DEFAULT));
        assertThrows(NullPointerException.class, () -> CSVParser.parse((File) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT));
        assertThrows(NullPointerException.class, () -> CSVParser.parse((Path) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT));
        assertThrows(NullPointerException.class, () -> CSVParser.parse((java.net.URL) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT));
    }

    @Test
    void parseInputStream() throws IOException {
        final InputStream in = new ByteArrayInputStream("\u00e9,b\n".getBytes(StandardCharsets.UTF_8));
        try (CSVParser p = CSVParser.parse(in, StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(l("\u00e9", "b"), p.getRecords().get(0).toList());
        }
    }

    @Test
    void parseFileAndPath() throws IOException {
        final Path path = tmp.resolve("f.csv");
        Files.write(path, "a,b\n1,2\n".getBytes(StandardCharsets.UTF_8));
        try (CSVParser p = CSVParser.parse(path, StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(2, p.getRecords().size());
        }
        try (CSVParser p = CSVParser.parse(path.toFile(), StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(2, p.getRecords().size());
        }
        try (CSVParser p = CSVParser.parse(path.toUri().toURL(), StandardCharsets.UTF_8, CSVFormat.DEFAULT)) {
            assertEquals(2, p.getRecords().size());
        }
    }

    @Test
    void parseMissingFileFails() {
        assertThrows(IOException.class, () -> CSVParser.parse(tmp.resolve("missing.csv"), StandardCharsets.UTF_8, CSVFormat.DEFAULT));
    }

    @Test
    void parseClosesStreamWhenHeaderInvalid() throws IOException {
        final Path path = tmp.resolve("bad.csv");
        Files.write(path, "a,a\n".getBytes(StandardCharsets.UTF_8));
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse(path, StandardCharsets.UTF_8, f));
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse(path.toFile(), StandardCharsets.UTF_8, f));
    }

    @Test
    void builderClosesOwnedReaderOnFailure() throws IOException {
        final Path path = tmp.resolve("bad2.csv");
        Files.write(path, "a,a\n".getBytes(StandardCharsets.UTF_8));
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.builder().setPath(path).setFormat(f).get());
        assertThrows(IllegalArgumentException.class, () -> CSVParser.builder().setFile(path.toFile()).setFormat(f).get());
        assertThrows(IllegalArgumentException.class, () -> CSVParser.builder().setURI(path.toUri()).setFormat(f).get());
    }

    @Test
    void builderDoesNotCloseCallerReaderOnFailure() throws IOException {
        final AtomicBoolean closed = new AtomicBoolean();
        final Reader reader = new StringReader("a,a\n") {
            @Override
            public void close() {
                closed.set(true);
            }
        };
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.builder().setReader(reader).setFormat(f).get());
        assertFalse(closed.get());
    }

    @SuppressWarnings("deprecation")
    @Test
    void deprecatedConstructors() throws IOException {
        try (CSVParser p = new CSVParser(new StringReader("a\nb\n"), CSVFormat.DEFAULT)) {
            assertEquals(2, p.getRecords().size());
            assertEquals(1, p.getRecords().size() + 1);
        }
        try (CSVParser p = new CSVParser(new StringReader("a\nb\n"), CSVFormat.DEFAULT, 50, 7)) {
            final List<CSVRecord> recs = p.getRecords();
            assertEquals(7, recs.get(0).getRecordNumber());
            assertEquals(50, recs.get(0).getCharacterPosition());
        }
        assertThrows(NullPointerException.class, () -> new CSVParser(new StringReader("a"), null));
    }

    @Test
    void formatParseShortcut() throws IOException {
        try (CSVParser p = CSVFormat.DEFAULT.parse(new StringReader("a,b"))) {
            assertEquals(l("a", "b"), p.getRecords().get(0).toList());
        }
    }

    @Test
    void customDelimiterAndEscape() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setDelimiter(';').setEscape('\\').setQuote((Character) null).get();
        assertEquals(Collections.singletonList(l("a;b", "c\nd")), parse(f, "a\\;b;c\\nd\n"));
    }

    @Test
    void excelFormatAcceptsMissingHeadersAndKeepsEmptyLines() throws IOException {
        assertEquals(Arrays.asList(l("a"), l(""), l("b")), parse(CSVFormat.EXCEL, "a\n\nb\n"));
    }

    @Test
    void closeIsIdempotent() throws IOException {
        final CSVParser p = CSVParser.parse("a", CSVFormat.DEFAULT);
        p.close();
        p.close();
        assertTrue(p.isClosed());
    }

    @Test
    void getHeaderMapOnIgnoreCaseIsCaseInsensitive() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("A").setIgnoreHeaderCase(true).get();
        try (CSVParser p = CSVParser.parse("1\n", f)) {
            final Map<String, Integer> m = p.getHeaderMap();
            assertEquals(0, m.get("a").intValue());
        }
    }

    @Test
    void skippedHeaderOnEmptyInput() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a").setSkipHeaderRecord(true).get();
        try (CSVParser p = CSVParser.parse("", f)) {
            assertNull(p.getHeaderComment());
            assertTrue(p.getRecords().isEmpty());
        }
    }

    @Test
    void nullHeaderNameIsNotMapped() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a", null, "c").setAllowMissingColumnNames(true).get();
        try (CSVParser p = CSVParser.parse("1,2,3\n", f)) {
            assertEquals(Arrays.asList("a", "c"), p.getHeaderNames());
            assertEquals(3, p.getHeaderCount());
            assertEquals(2, p.getHeaderMap().size());
            assertEquals("3", p.getRecords().get(0).get("c"));
        }
    }
}
