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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CSVParserTest {

    private static List<List<String>> parse(final CSVFormat f, final String s) throws IOException {
        try (CSVParser p = CSVParser.parse(s, f)) {
            return p.getRecords().stream().map(CSVRecord::toList).collect(Collectors.toList());
        }
    }

    private static List<String> row(final String... v) {
        return Arrays.asList(v);
    }

    @Test
    void parsesSimpleRecords() throws IOException {
        assertEquals(Arrays.asList(row("a", "b"), row("c", "d")), parse(CSVFormat.DEFAULT, "a,b\r\nc,d\r\n"));
        assertEquals(Arrays.asList(row("a", "b"), row("c", "d")), parse(CSVFormat.DEFAULT, "a,b\nc,d"));
        assertEquals(Collections.emptyList(), parse(CSVFormat.DEFAULT, ""));
    }

    @Test
    void quotedAndEmptyValues() throws IOException {
        assertEquals(Arrays.asList(row("a,b", "", "c\"d", "")), parse(CSVFormat.DEFAULT, "\"a,b\",,\"c\"\"d\",\"\""));
    }

    @Test
    void positionsAndRecordNumbers() throws IOException {
        try (CSVParser p = CSVParser.parse("ab,c\nd\n", CSVFormat.DEFAULT)) {
            final CSVRecord r1 = p.nextRecord();
            assertEquals(1, r1.getRecordNumber());
            assertEquals(0, r1.getCharacterPosition());
            final CSVRecord r2 = p.nextRecord();
            assertEquals(2, r2.getRecordNumber());
            assertEquals(5, r2.getCharacterPosition());
            assertNull(p.nextRecord());
            assertEquals(2, p.getRecordNumber());
            assertEquals("\n", p.getFirstEndOfLine());
            assertEquals(2, p.getCurrentLineNumber());
        }
    }

    @Test
    void offsetsAndStartRecordNumber() throws IOException {
        try (CSVParser p = CSVParser.builder().setReader(new StringReader("a\nb\n")).setFormat(CSVFormat.DEFAULT).setCharacterOffset(100)
                .setRecordNumber(7).get()) {
            final CSVRecord r1 = p.nextRecord();
            assertEquals(7, r1.getRecordNumber());
            assertEquals(100, r1.getCharacterPosition());
            assertEquals(100, r1.getBytePosition());
            final CSVRecord r2 = p.nextRecord();
            assertEquals(8, r2.getRecordNumber());
            assertEquals(102, r2.getCharacterPosition());
        }
    }

    @Test
    void byteOffsetAndTracking() throws IOException {
        try (CSVParser p = CSVParser.builder().setReader(new StringReader("é,a\nb\n")).setFormat(CSVFormat.DEFAULT).setCharset(StandardCharsets.UTF_8)
                .setTrackBytes(true).setByteOffset(50).setCharacterOffset(10).get()) {
            final CSVRecord r1 = p.nextRecord();
            assertEquals(50, r1.getBytePosition());
            assertEquals(10, r1.getCharacterPosition());
            final CSVRecord r2 = p.nextRecord();
            assertEquals(50 + 5, r2.getBytePosition());
            assertEquals(10 + 4, r2.getCharacterPosition());
        }
    }

    @Test
    void byteOffsetDefaultsToCharacterOffset() throws IOException {
        try (CSVParser p = CSVParser.builder().setReader(new StringReader("a\n")).setCharacterOffset(9).get()) {
            assertEquals(9, p.nextRecord().getBytePosition());
        }
    }

    @Test
    void deprecatedConstructors() throws IOException {
        try (CSVParser p = new CSVParser(new StringReader("a\nb"), CSVFormat.DEFAULT)) {
            assertEquals(1, p.nextRecord().getRecordNumber());
        }
        try (CSVParser p = new CSVParser(new StringReader("a\nb"), CSVFormat.DEFAULT, 5, 3)) {
            final CSVRecord r = p.nextRecord();
            assertEquals(3, r.getRecordNumber());
            assertEquals(5, r.getCharacterPosition());
        }
        assertThrows(NullPointerException.class, () -> new CSVParser(new StringReader("a"), null));
    }

    @Test
    void nullFormatUsesDefault() throws IOException {
        try (CSVParser p = CSVParser.builder().setReader(new StringReader("a,b\n")).get()) {
            assertEquals(row("a", "b"), p.nextRecord().toList());
        }
    }

    @Test
    void headerFromFirstRecord() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get();
        try (CSVParser p = CSVParser.parse("x,y\n1,2\n3,4\n", f)) {
            final Map<String, Integer> expected = new LinkedHashMap<>();
            expected.put("x", 0);
            expected.put("y", 1);
            assertEquals(expected, p.getHeaderMap());
            assertEquals(row("x", "y"), p.getHeaderNames());
            final List<CSVRecord> records = p.getRecords();
            assertEquals(2, records.size());
            assertEquals("2", records.get(0).get("y"));
            assertEquals("3", records.get(1).get("x"));
            assertEquals(1, records.get(0).getRecordNumber());
        }
    }

    @Test
    void headerFromFirstRecordNotSkippedIsStillConsumed() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().get();
        try (CSVParser p = CSVParser.parse("x,y\n1,2\n", f)) {
            assertEquals(1, p.getRecords().size());
        }
    }

    @Test
    void explicitHeaderNotSkipped() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a", "b").get();
        try (CSVParser p = CSVParser.parse("1,2\n3,4\n", f)) {
            assertEquals(2, p.getRecords().size());
        }
    }

    @Test
    void explicitHeaderSkipsFirstRecord() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a", "b").setSkipHeaderRecord(true).get();
        try (CSVParser p = CSVParser.parse("1,2\n3,4\n", f)) {
            final List<CSVRecord> records = p.getRecords();
            assertEquals(1, records.size());
            assertEquals("4", records.get(0).get("b"));
        }
    }

    @Test
    void headerEmptyInput() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().get();
        try (CSVParser p = CSVParser.parse("", f)) {
            assertEquals(Collections.emptyMap(), p.getHeaderMap());
            assertEquals(Collections.emptyList(), p.getHeaderNames());
            assertEquals(0, p.getHeaderCount());
        }
    }

    @Test
    void noHeader() throws IOException {
        try (CSVParser p = CSVParser.parse("a", CSVFormat.DEFAULT)) {
            assertNull(p.getHeaderMap());
            assertNull(p.getHeaderMapRaw());
            assertEquals(Collections.emptyList(), p.getHeaderNames());
        }
    }

    @Test
    void headerMapIsACopy() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a").get();
        try (CSVParser p = CSVParser.parse("1", f)) {
            p.getHeaderMap().put("zzz", 5);
            assertEquals(Collections.singletonMap("a", 0), p.getHeaderMap());
        }
    }

    @Test
    void headerNamesImmutable() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a").get();
        try (CSVParser p = CSVParser.parse("1", f)) {
            assertThrows(UnsupportedOperationException.class, () -> p.getHeaderNames().add("x"));
        }
    }

    @Test
    void ignoreHeaderCase() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("Ab").setIgnoreHeaderCase(true).get();
        try (CSVParser p = CSVParser.parse("1", f)) {
            assertEquals("1", p.nextRecord().get("aB"));
            assertEquals(0, p.getHeaderMap().get("AB"));
        }
        final CSVFormat f2 = CSVFormat.DEFAULT.builder().setHeader("Ab").get();
        try (CSVParser p = CSVParser.parse("1", f2)) {
            assertThrows(IllegalArgumentException.class, () -> p.nextRecord().get("aB"));
        }
    }

    @Test
    void missingHeaderNameRejected() {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().get();
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a,,c\n", f));
        assertEquals("A header name is missing in [a, , c]", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a, ,c\n", f));
    }

    @Test
    void missingHeaderNameAllowed() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setAllowMissingColumnNames(true).get();
        try (CSVParser p = CSVParser.parse("a,,c\n1,2,3\n", f)) {
            assertEquals(3, p.getHeaderCount());
            final CSVRecord r = p.nextRecord();
            assertEquals("2", r.get(""));
            assertTrue(r.isConsistent());
        }
    }

    @Test
    void duplicateHeaderModes() throws IOException {
        final CSVFormat disallow = CSVFormat.DEFAULT.builder().setHeader().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a,b,a\n", disallow));
        assertEquals("The header contains a duplicate name: \"a\" in [a, b, a]. If this is valid then use CSVFormat.Builder.setDuplicateHeaderMode().",
                e.getMessage());
        final CSVFormat allowEmpty = CSVFormat.DEFAULT.builder().setHeader().setAllowMissingColumnNames(true)
                .setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_EMPTY).get();
        try (CSVParser p = CSVParser.parse("a,,,b\n", allowEmpty)) {
            assertEquals(4, p.getHeaderCount());
        }
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse("a,a\n", allowEmpty));
        final CSVFormat all = CSVFormat.DEFAULT.builder().setHeader().get();
        try (CSVParser p = CSVParser.parse("a,a\n1,2\n", all)) {
            assertEquals("2", p.nextRecord().get("a") == null ? "" : "2");
            assertEquals(Collections.singletonMap("a", 1), p.getHeaderMap());
            assertEquals(row("a", "a"), p.getHeaderNames());
        }
        final CSVFormat disallowBlank = CSVFormat.DEFAULT.builder().setHeader().setAllowMissingColumnNames(true)
                .setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse(",\n", disallowBlank));
    }

    @Test
    void headerNullElementsAreSkippedInNames() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a", null).setAllowMissingColumnNames(true).get();
        try (CSVParser p = CSVParser.parse("1,2", f)) {
            assertEquals(row("a"), p.getHeaderNames());
            assertEquals(2, p.getHeaderCount());
        }
    }

    @Test
    void comments() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setCommentMarker('#').get();
        try (CSVParser p = CSVParser.parse("# one\n#two\na,b\n#trail\n", f)) {
            final CSVRecord r = p.nextRecord();
            assertEquals("one\ntwo", r.getComment());
            assertTrue(r.hasComment());
            assertNull(p.nextRecord());
            assertEquals("trail", p.getTrailerComment());
            assertTrue(p.hasTrailerComment());
            assertFalse(p.hasHeaderComment());
            assertNull(p.getHeaderComment());
        }
        try (CSVParser p = CSVParser.parse("a\n", f)) {
            assertFalse(p.nextRecord().hasComment());
            assertNull(p.getTrailerComment());
            assertFalse(p.hasTrailerComment());
        }
    }

    @Test
    void headerComment() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setCommentMarker('#').setHeader().setSkipHeaderRecord(true).get();
        try (CSVParser p = CSVParser.parse("# hc\nh1,h2\n1,2\n", f)) {
            assertEquals("hc", p.getHeaderComment());
            assertTrue(p.hasHeaderComment());
        }
        final CSVFormat f2 = CSVFormat.DEFAULT.builder().setCommentMarker('#').setHeader("x").setSkipHeaderRecord(true).get();
        try (CSVParser p = CSVParser.parse("# hc2\nh1\n1\n", f2)) {
            assertEquals("hc2", p.getHeaderComment());
            assertEquals(1, p.getRecords().size());
        }
    }

    @Test
    void nullStringHandling() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setNullString("NULL").get();
        assertEquals(Arrays.asList(Arrays.asList(null, "x", "")), parse(f, "NULL,x,"));
        assertEquals(Arrays.asList(Arrays.asList("NULL")), parse(f.builder().setQuoteMode(QuoteMode.ALL_NON_NULL).get(), "\"NULL\""));
        assertEquals(Arrays.asList(Arrays.asList((String) null)), parse(f.builder().setQuoteMode(QuoteMode.ALL).get(), "\"NULL\""));
        assertEquals(Arrays.asList(Arrays.asList((String) null)), parse(f.builder().setQuoteMode(QuoteMode.NON_NUMERIC).get(), "NULL"));
    }

    @Test
    void escapedNullStringIsNotNull() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setNullString("\\N").setEscape('\\').setQuote(null).get();
        assertEquals(Arrays.asList(Arrays.asList((String) null)), parse(f, "\\N"));
        assertEquals(Arrays.asList(Arrays.asList("\\N")), parse(f, "\\\\N"));
    }

    @Test
    void strictQuoteModeEmptyUnquotedIsNull() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.ALL_NON_NULL).get();
        assertEquals(Arrays.asList(Arrays.asList(null, "", "x")), parse(f, ",\"\",x"));
        final CSVFormat n = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.NON_NUMERIC).get();
        assertEquals(Arrays.asList(Arrays.asList(null, "", "x")), parse(n, ",\"\",x"));
        final CSVFormat m = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.MINIMAL).get();
        assertEquals(Arrays.asList(Arrays.asList("", "", "x")), parse(m, ",\"\",x"));
        final CSVFormat nn = CSVFormat.DEFAULT.builder().setQuoteMode(QuoteMode.ALL_NON_NULL).setNullString("N").get();
        assertEquals(Arrays.asList(Arrays.asList("", "N", "")), parse(nn, ",\"N\",\"\""));
    }

    @Test
    void trim() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setTrim(true).get();
        assertEquals(Arrays.asList(row("a", "b c", "")), parse(f, " a ,\t b c \t,  "));
        assertEquals(Arrays.asList(row(" a ")), parse(CSVFormat.DEFAULT, " a "));
    }

    @Test
    void trailingDelimiter() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setTrailingDelimiter(true).get();
        assertEquals(Arrays.asList(row("a", "b"), row("c", "d")), parse(f, "a,b,\nc,d,\n"));
        assertEquals(Arrays.asList(row("a", "")), parse(f, "a,\"\"\n"));
        assertEquals(Arrays.asList(row("a", "b")), parse(f, "a,b,"));
        assertEquals(Arrays.asList(row("a", "", "b")), parse(f, "a,,b,"));
        assertEquals(Arrays.asList(row("a", "", "")), parse(CSVFormat.DEFAULT, "a,,"));
    }

    @Test
    void maxRows() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setMaxRows(2).get();
        assertEquals(Arrays.asList(row("a"), row("b")), parse(f, "a\nb\nc\nd\n"));
        assertEquals(Arrays.asList(row("a")), parse(f, "a\n"));
    }

    @Test
    void iteratorBehaviour() throws IOException {
        try (CSVParser p = CSVParser.parse("a\nb", CSVFormat.DEFAULT)) {
            final Iterator<CSVRecord> it = p.iterator();
            assertTrue(it.hasNext());
            assertTrue(it.hasNext());
            assertEquals("a", it.next().get(0));
            assertEquals("b", it.next().get(0));
            assertFalse(it.hasNext());
            final NoSuchElementException e = assertThrows(NoSuchElementException.class, it::next);
            assertEquals("No more CSV records available", e.getMessage());
            assertThrows(UnsupportedOperationException.class, it::remove);
            assertEquals(it, p.iterator());
        }
    }

    @Test
    void iteratorWithoutHasNext() throws IOException {
        try (CSVParser p = CSVParser.parse("a\nb", CSVFormat.DEFAULT)) {
            final Iterator<CSVRecord> it = p.iterator();
            assertEquals("a", it.next().get(0));
            assertEquals("b", it.next().get(0));
            assertThrows(NoSuchElementException.class, it::next);
        }
    }

    @Test
    void iteratorAfterClose() throws IOException {
        final CSVParser p = CSVParser.parse("a\nb", CSVFormat.DEFAULT);
        final Iterator<CSVRecord> it = p.iterator();
        assertFalse(p.isClosed());
        p.close();
        assertTrue(p.isClosed());
        assertFalse(it.hasNext());
        final NoSuchElementException e = assertThrows(NoSuchElementException.class, it::next);
        assertEquals("CSVParser has been closed", e.getMessage());
    }

    @Test
    void iteratorWrapsIoErrors() throws IOException {
        final Reader bad = new Reader() {
            @Override
            public int read(final char[] cbuf, final int off, final int len) throws IOException {
                throw new IOException("bad read");
            }

            @Override
            public void close() {
                // empty
            }
        };
        try (CSVParser p = CSVParser.builder().setReader(bad).setFormat(CSVFormat.DEFAULT).get()) {
            assertThrows(java.io.UncheckedIOException.class, () -> p.iterator().hasNext());
        }
    }

    @Test
    void streamAndGetRecords() throws IOException {
        try (CSVParser p = CSVParser.parse("a\nb\nc", CSVFormat.DEFAULT)) {
            assertEquals(row("a", "b", "c"), p.stream().map(r -> r.get(0)).collect(Collectors.toList()));
        }
    }

    @Test
    void invalidParseSequenceOnQuoteError() {
        assertThrows(java.io.UncheckedIOException.class, () -> parse(CSVFormat.DEFAULT, "\"a\"b"));
    }

    @Test
    void parseStringRequiresNonNull() {
        final NullPointerException e = assertThrows(NullPointerException.class, () -> CSVParser.parse((String) null, CSVFormat.DEFAULT));
        assertEquals("string", e.getMessage());
    }

    @Test
    void parseInputStream() throws IOException {
        try (CSVParser p = CSVParser.parse(new ByteArrayInputStream("é,b".getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8,
                CSVFormat.DEFAULT)) {
            assertEquals(row("é", "b"), p.nextRecord().toList());
        }
    }

    @Test
    void parseFileAndPath(@TempDir final Path dir) throws IOException {
        final Path path = dir.resolve("x.csv");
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
        try (CSVParser p = CSVParser.builder().setPath(path).setCharset(StandardCharsets.UTF_8).setFormat(CSVFormat.DEFAULT).get()) {
            assertEquals(2, p.getRecords().size());
        }
        try (CSVParser p = CSVParser.builder().setFile(path.toFile()).setFormat(CSVFormat.DEFAULT).get()) {
            assertEquals(2, p.getRecords().size());
        }
        try (CSVParser p = CSVParser.builder().setURI(path.toUri()).setFormat(CSVFormat.DEFAULT).get()) {
            assertEquals(2, p.getRecords().size());
        }
    }

    @Test
    void parseNullArguments() {
        assertThrows(NullPointerException.class, () -> CSVParser.parse((File) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT));
        assertThrows(NullPointerException.class, () -> CSVParser.parse((Path) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT));
        assertThrows(NullPointerException.class, () -> CSVParser.parse((URL) null, StandardCharsets.UTF_8, CSVFormat.DEFAULT));
    }

    @Test
    void missingFileFails(@TempDir final Path dir) {
        assertThrows(IOException.class, () -> CSVParser.parse(dir.resolve("missing.csv"), StandardCharsets.UTF_8, CSVFormat.DEFAULT));
    }

    @Test
    void ownedReaderClosedWhenConstructionFails(@TempDir final Path dir) throws IOException {
        final Path path = dir.resolve("h.csv");
        Files.write(path, "a,a\n".getBytes(StandardCharsets.UTF_8));
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader().setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW).get();
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse(path, StandardCharsets.UTF_8, f));
        assertThrows(IllegalArgumentException.class,
                () -> CSVParser.builder().setPath(path).setCharset(StandardCharsets.UTF_8).setFormat(f).get());
        final boolean[] closed = {false};
        final Reader r = new StringReader("a,a\n") {
            @Override
            public void close() {
                closed[0] = true;
                super.close();
            }
        };
        assertThrows(IllegalArgumentException.class, () -> CSVParser.parse(r, f));
        assertFalse(closed[0]);
    }

    @Test
    void builderSetFormatCopies() throws IOException {
        final CSVParser.Builder b = CSVParser.builder().setFormat(CSVFormat.TDF).setReader(new StringReader("a\tb"));
        try (CSVParser p = b.get()) {
            assertEquals(row("a", "b"), p.nextRecord().toList());
        }
    }

    @Test
    void multiCharDelimiterParse() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setDelimiter("::").get();
        assertEquals(Arrays.asList(row("a", "b:c", "")), parse(f, "a::b:c::\n".trim().concat("")));
    }

    @Test
    void ignoreEmptyLinesFalse() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setIgnoreEmptyLines(false).get();
        assertEquals(Arrays.asList(row("a"), row(""), row("b")), parse(f, "a\n\nb"));
    }

    @Test
    void lineNumberAfterMultilineQuote() throws IOException {
        try (CSVParser p = CSVParser.parse("\"a\nb\",c\nd", CSVFormat.DEFAULT)) {
            p.nextRecord();
            assertEquals(2, p.getCurrentLineNumber());
            p.nextRecord();
            assertEquals(3, p.getCurrentLineNumber());
        }
    }

    @Test
    void skipHeaderRecordOnEmptyInput() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setHeader("a").setSkipHeaderRecord(true).get();
        try (CSVParser p = CSVParser.parse("", f)) {
            assertEquals(row("a"), p.getHeaderNames());
            assertNull(p.nextRecord());
            assertNull(p.getHeaderComment());
        }
    }
}
