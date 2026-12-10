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

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;

class LexerTest {

    private static Lexer lexer(final CSVFormat format, final String input) {
        return new Lexer(format, new ExtendedBufferedReader(new StringReader(input)));
    }

    private static Token next(final Lexer lexer) throws IOException {
        return lexer.nextToken(new Token());
    }

    @Test
    void isDelimiterMatchesSingleCharacterDelimiter() throws IOException {
        final Lexer lexer = lexer(CSVFormat.DEFAULT, ",x");
        assertFalse(lexer.isDelimiter('x'));
        assertTrue(lexer.isDelimiter(','));
    }

    @Test
    void isDelimiterConsumesRemainderOfMultiCharacterDelimiter() throws IOException {
        final ExtendedBufferedReader reader = new ExtendedBufferedReader(new StringReader("::z"));
        final Lexer lexer = new Lexer(CSVFormat.DEFAULT.builder().setDelimiter("::").get(), reader);
        assertTrue(lexer.isDelimiter(reader.read()));
        assertEquals('z', reader.read());
    }

    @Test
    void isDelimiterRejectsPartialMultiCharacterMatchWithoutConsuming() throws IOException {
        final ExtendedBufferedReader reader = new ExtendedBufferedReader(new StringReader(":a"));
        final Lexer lexer = new Lexer(CSVFormat.DEFAULT.builder().setDelimiter("::").get(), reader);
        assertFalse(lexer.isDelimiter(reader.read()));
        assertEquals('a', reader.read());
    }

    @Test
    void isDelimiterRejectsMultiCharacterDelimiterAtEndOfInput() throws IOException {
        final ExtendedBufferedReader reader = new ExtendedBufferedReader(new StringReader(":"));
        final Lexer lexer = new Lexer(CSVFormat.DEFAULT.builder().setDelimiter("::").get(), reader);
        assertFalse(lexer.isDelimiter(reader.read()));
    }

    @Test
    void isDelimiterRejectsOtherCharacter() throws IOException {
        assertFalse(lexer(CSVFormat.DEFAULT, "").isDelimiter('a'));
    }

    @Test
    void isEscapeDelimiterSingleCharacterDelimiter() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withEscape('\\');
        assertTrue(lexer(format, ",x").isEscapeDelimiter());
        assertFalse(lexer(format, "x").isEscapeDelimiter());
    }

    @Test
    void isEscapeDelimiterMatchesEscapedMultiCharacterDelimiter() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("::").setEscape('\\').get();
        final ExtendedBufferedReader reader = new ExtendedBufferedReader(new StringReader(":\\:r"));
        final Lexer lexer = new Lexer(format, reader);
        assertTrue(lexer.isEscapeDelimiter());
        assertEquals('r', reader.read());
    }

    @Test
    void isEscapeDelimiterRejectsWrongPattern() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("::").setEscape('\\').get();
        assertFalse(lexer(format, "::").isEscapeDelimiter());
        assertFalse(lexer(format, ":x:").isEscapeDelimiter());
        assertFalse(lexer(format, "x\\:").isEscapeDelimiter());
    }

    @Test
    void readEscapeMapsControlLetters() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withEscape('\\');
        assertEquals('\r', lexer(format, "r").readEscape());
        assertEquals('\n', lexer(format, "n").readEscape());
        assertEquals('\t', lexer(format, "t").readEscape());
        assertEquals('\b', lexer(format, "b").readEscape());
        assertEquals('\f', lexer(format, "f").readEscape());
    }

    @Test
    void readEscapeReturnsLineAndTabCharactersUnchanged() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.withEscape('\\');
        assertEquals('\r', lexer(format, "\r").readEscape());
        assertEquals('\n', lexer(format, "\n").readEscape());
        assertEquals('\f', lexer(format, "\f").readEscape());
        assertEquals('\t', lexer(format, "\t").readEscape());
        assertEquals('\b', lexer(format, "\b").readEscape());
    }

    @Test
    void readEscapeReturnsMetaCharactersAndDelimiterUnchanged() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setEscape('\\').setQuote('"').setCommentMarker('#').get();
        assertEquals('\\', lexer(format, "\\").readEscape());
        assertEquals('"', lexer(format, "\"").readEscape());
        assertEquals('#', lexer(format, "#").readEscape());
        assertEquals(',', lexer(format, ",").readEscape());
    }

    @Test
    void readEscapeReturnsEofForUnknownCharacter() throws IOException {
        assertEquals(IOUtils.EOF, lexer(CSVFormat.DEFAULT.withEscape('\\'), "x").readEscape());
    }

    @Test
    void readEscapeAtEndOfInputThrows() {
        final Lexer lexer = lexer(CSVFormat.DEFAULT.withEscape('\\'), "");
        final CSVException e = assertThrows(CSVException.class, lexer::readEscape);
        assertEquals("EOF while processing escape sequence", e.getMessage());
    }

    @Test
    void readEndOfLineHandlesCrLfAsOneBreak() throws IOException {
        final ExtendedBufferedReader reader = new ExtendedBufferedReader(new StringReader("\r\nx"));
        final Lexer lexer = new Lexer(CSVFormat.DEFAULT, reader);
        assertTrue(lexer.readEndOfLine(reader.read()));
        assertEquals("\r\n", lexer.getFirstEol());
        assertEquals('x', reader.read());
    }

    @Test
    void readEndOfLineRecordsFirstEolOnly() throws IOException {
        final Lexer lexer = lexer(CSVFormat.DEFAULT, "");
        assertTrue(lexer.readEndOfLine('\n'));
        assertEquals("\n", lexer.getFirstEol());
        assertTrue(lexer.readEndOfLine('\r'));
        assertEquals("\n", lexer.getFirstEol());
    }

    @Test
    void readEndOfLineRecordsBareCr() throws IOException {
        final Lexer lexer = lexer(CSVFormat.DEFAULT, "");
        assertTrue(lexer.readEndOfLine('\r'));
        assertEquals("\r", lexer.getFirstEol());
    }

    @Test
    void readEndOfLineIsFalseForOrdinaryCharacter() throws IOException {
        final Lexer lexer = lexer(CSVFormat.DEFAULT, "");
        assertFalse(lexer.readEndOfLine('a'));
        assertNull(lexer.getFirstEol());
    }

    @Test
    void trimTrailingSpacesRemovesOnlyTrailingWhitespace() {
        final Lexer lexer = lexer(CSVFormat.DEFAULT, "");
        final StringBuilder sb = new StringBuilder("  a b \t ");
        lexer.trimTrailingSpaces(sb);
        assertEquals("  a b", sb.toString());
    }

    @Test
    void trimTrailingSpacesOnAllWhitespaceEmptiesBuffer() {
        final Lexer lexer = lexer(CSVFormat.DEFAULT, "");
        final StringBuilder sb = new StringBuilder(" \t ");
        lexer.trimTrailingSpaces(sb);
        assertEquals("", sb.toString());
    }

    @Test
    void trimTrailingSpacesLeavesCleanBufferUnchanged() {
        final Lexer lexer = lexer(CSVFormat.DEFAULT, "");
        final StringBuilder sb = new StringBuilder("ab");
        lexer.trimTrailingSpaces(sb);
        assertEquals("ab", sb.toString());
    }

    @Test
    void startOfLineIsTrueForLineBreaksAndBeginning() {
        final Lexer lexer = lexer(CSVFormat.DEFAULT, "");
        assertTrue(lexer.isStartOfLine('\n'));
        assertTrue(lexer.isStartOfLine('\r'));
        assertTrue(lexer.isStartOfLine(-2));
        assertFalse(lexer.isStartOfLine('a'));
        assertFalse(lexer.isStartOfLine(IOUtils.EOF));
    }

    @Test
    void characterPredicatesMatchFormatSettings() {
        final Lexer lexer = lexer(CSVFormat.DEFAULT.builder().setEscape('\\').setQuote('"').setCommentMarker('#').get(), "");
        assertTrue(lexer.isEscape('\\'));
        assertFalse(lexer.isEscape('a'));
        assertTrue(lexer.isQuoteChar('"'));
        assertFalse(lexer.isQuoteChar('a'));
        assertTrue(lexer.isCommentStart('#'));
        assertFalse(lexer.isCommentStart('a'));
        assertTrue(lexer.isEndOfFile(IOUtils.EOF));
        assertFalse(lexer.isEndOfFile('a'));
    }

    @Test
    void disabledCharacterSettingsNeverMatch() {
        final Lexer lexer = lexer(CSVFormat.DEFAULT.builder().setQuote((Character) null).get(), "");
        assertFalse(lexer.isEscape('\\'));
        assertFalse(lexer.isCommentStart('#'));
        assertFalse(lexer.isQuoteChar('"'));
    }

    @Test
    void nextTokenReadsSimpleTokenAndLineEnd() throws IOException {
        final Lexer lexer = lexer(CSVFormat.DEFAULT, "a\n");
        final Token token = next(lexer);
        assertEquals(Token.Type.EORECORD, token.type);
        assertEquals("a", token.content.toString());
    }

    @Test
    void nextTokenAtEndOfInputIsReadyEof() throws IOException {
        final Token token = next(lexer(CSVFormat.DEFAULT, "a"));
        assertEquals(Token.Type.EOF, token.type);
        assertEquals("a", token.content.toString());
        assertTrue(token.isReady);
    }

    @Test
    void nextTokenOnEmptyInputIsEofWithoutContent() throws IOException {
        final Token token = next(lexer(CSVFormat.DEFAULT, ""));
        assertEquals(Token.Type.EOF, token.type);
        assertFalse(token.isReady);
        assertEquals(0, token.content.length());
    }

    @Test
    void nextTokenAfterTrailingDelimiterYieldsEmptyEof() throws IOException {
        final Lexer lexer = lexer(CSVFormat.DEFAULT, "a,");
        assertEquals(Token.Type.TOKEN, next(lexer).type);
        final Token last = next(lexer);
        assertEquals(Token.Type.EOF, last.type);
        assertTrue(last.isReady);
        assertEquals(0, last.content.length());
    }

    @Test
    void nextTokenReadsCommentLineTrimmed() throws IOException {
        final Lexer lexer = lexer(CSVFormat.DEFAULT.withCommentMarker('#'), "#  hi  \n");
        final Token token = next(lexer);
        assertEquals(Token.Type.COMMENT, token.type);
        assertEquals("hi", token.content.toString());
    }

    @Test
    void nextTokenCommentMarkerAloneAtEndOfInputIsEof() throws IOException {
        final Token token = next(lexer(CSVFormat.DEFAULT.withCommentMarker('#'), "#"));
        assertEquals(Token.Type.EOF, token.type);
    }

    @Test
    void nextTokenSkipsSurroundingWhitespaceWhenConfigured() throws IOException {
        final Lexer lexer = lexer(CSVFormat.DEFAULT.withIgnoreSurroundingSpaces(), "  x  ,");
        final Token token = next(lexer);
        assertEquals(Token.Type.TOKEN, token.type);
        assertEquals("x", token.content.toString());
    }

    @Test
    void nextTokenWhitespaceBeforeDelimiterGivesEmptyToken() throws IOException {
        final Lexer lexer = lexer(CSVFormat.DEFAULT.withIgnoreSurroundingSpaces(), "  ,");
        final Token token = next(lexer);
        assertEquals(Token.Type.TOKEN, token.type);
        assertEquals(0, token.content.length());
    }

    @Test
    void nextTokenWhitespaceBeforeLineEndGivesEmptyRecordEnd() throws IOException {
        final Lexer lexer = lexer(CSVFormat.DEFAULT.withIgnoreSurroundingSpaces(), "  \n");
        final Token token = next(lexer);
        assertEquals(Token.Type.EORECORD, token.type);
        assertEquals(0, token.content.length());
    }

    @Test
    void nextTokenWithQuotedContentIsMarkedQuoted() throws IOException {
        final Token token = next(lexer(CSVFormat.DEFAULT, "\"q\"\n"));
        assertEquals(Token.Type.EORECORD, token.type);
        assertTrue(token.isQuoted);
        assertEquals("q", token.content.toString());
    }

    @Test
    void lexerExposesReaderStateAndCloses() throws IOException {
        final Lexer lexer = lexer(CSVFormat.DEFAULT, "ab\n");
        next(lexer);
        assertEquals(3, lexer.getCharacterPosition());
        assertEquals(1, lexer.getCurrentLineNumber());
        assertEquals(0, lexer.getBytesRead());
        assertFalse(lexer.isClosed());
        lexer.close();
        assertTrue(lexer.isClosed());
    }

    @Test
    void lexerTracksBytesWhenReaderTracksThem() throws IOException {
        final Lexer lexer = new Lexer(CSVFormat.DEFAULT, new ExtendedBufferedReader(new StringReader("é"), StandardCharsets.UTF_8, true));
        next(lexer);
        assertEquals(2, lexer.getBytesRead());
    }

    @Test
    void nextTokenSkipsTrailingBlankLinesToEof() throws IOException {
        final Token token = next(lexer(CSVFormat.DEFAULT, "\n"));
        assertEquals(Token.Type.EOF, token.type);
        assertFalse(token.isReady);
    }

    @Test
    void whitespaceDelimiterFoundWhileSkippingSurroundingSpaces() throws IOException {
        final Lexer lexer = lexer(CSVFormat.TDF.withIgnoreSurroundingSpaces(), " \tb\n");
        final Token empty = next(lexer);
        assertEquals(Token.Type.TOKEN, empty.type);
        assertEquals(0, empty.content.length());
        final Token last = next(lexer);
        assertEquals(Token.Type.EORECORD, last.type);
        assertEquals("b", last.content.toString());
    }

    @Test
    void isDelimiterDoesNotReuseStalePeekedCharacters() throws IOException {
        // After the first match consumes "::", only one ':' remains. The peek for the second check finds too few
        // characters, so the buffer must be cleared rather than keep the earlier match.
        final ExtendedBufferedReader reader = new ExtendedBufferedReader(new StringReader("::::"));
        final Lexer lexer = new Lexer(CSVFormat.DEFAULT.builder().setDelimiter(":::").get(), reader);
        assertTrue(lexer.isDelimiter(reader.read()));
        assertFalse(lexer.isDelimiter(reader.read()));
    }

    @Test
    void isEscapeDelimiterDoesNotReuseStalePeekedCharacters() throws IOException {
        final ExtendedBufferedReader reader = new ExtendedBufferedReader(new StringReader(":\\:\\:"));
        final Lexer lexer = new Lexer(CSVFormat.DEFAULT.builder().setDelimiter(":::").setEscape('\\').get(), reader);
        assertTrue(lexer.isEscapeDelimiter());
        assertFalse(lexer.isEscapeDelimiter());
    }
}
