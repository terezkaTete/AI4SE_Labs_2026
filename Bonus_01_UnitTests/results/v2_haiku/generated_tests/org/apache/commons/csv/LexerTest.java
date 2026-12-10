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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;

import org.junit.jupiter.api.Test;

class LexerTest {

    private static Lexer lexer(final String input, final CSVFormat format) {
        return new Lexer(format, new ExtendedBufferedReader(new StringReader(input)));
    }

    private static Lexer lexer(final String input) {
        return lexer(input, CSVFormat.DEFAULT);
    }

    private static Token next(final Lexer lexer) throws IOException {
        return lexer.nextToken(new Token());
    }

    private static void assertToken(final Lexer lexer, final Token.Type type, final String content) throws IOException {
        final Token token = next(lexer);
        assertEquals(type, token.type);
        assertEquals(content, token.content.toString());
    }

    private static CSVFormat escaped() {
        return CSVFormat.DEFAULT.builder().setEscape('\\').get();
    }

    @Test
    void simpleTokensAreSeparatedByDelimiter() throws IOException {
        final Lexer lexer = lexer("a,b");
        assertToken(lexer, Token.Type.TOKEN, "a");
        assertToken(lexer, Token.Type.EOF, "b");
    }

    @Test
    void crlfEndsRecordAndSetsFirstEol() throws IOException {
        final Lexer lexer = lexer("a\r\nb");
        assertToken(lexer, Token.Type.EORECORD, "a");
        assertEquals("\r\n", lexer.getFirstEol());
        assertToken(lexer, Token.Type.EOF, "b");
    }

    @Test
    void lfEndsRecordAndSetsFirstEol() throws IOException {
        final Lexer lexer = lexer("a\nb");
        assertToken(lexer, Token.Type.EORECORD, "a");
        assertEquals("\n", lexer.getFirstEol());
    }

    @Test
    void crEndsRecordAndSetsFirstEol() throws IOException {
        final Lexer lexer = lexer("a\rb");
        assertToken(lexer, Token.Type.EORECORD, "a");
        assertEquals("\r", lexer.getFirstEol());
    }

    @Test
    void firstEolIsNullBeforeAnyLineBreak() throws IOException {
        final Lexer lexer = lexer("abc");
        assertToken(lexer, Token.Type.EOF, "abc");
        assertEquals(null, lexer.getFirstEol());
    }

    @Test
    void emptyInputGivesEof() throws IOException {
        assertToken(lexer(""), Token.Type.EOF, "");
    }

    @Test
    void emptyLinesAreSkippedWhenIgnored() throws IOException {
        assertToken(lexer("\n\na"), Token.Type.EOF, "a");
    }

    @Test
    void emptyLinesProduceEndOfRecordWhenNotIgnored() throws IOException {
        final Lexer lexer = lexer("\na", CSVFormat.DEFAULT.builder().setIgnoreEmptyLines(false).get());
        assertToken(lexer, Token.Type.EORECORD, "");
        assertToken(lexer, Token.Type.EOF, "a");
    }

    @Test
    void trailingEmptyLineAtEndOfInputGivesEofWithoutContent() throws IOException {
        final Lexer lexer = lexer("a\n\n");
        assertToken(lexer, Token.Type.EORECORD, "a");
        final Token token = next(lexer);
        assertEquals(Token.Type.EOF, token.type);
        assertFalse(token.isReady);
        assertEquals("", token.content.toString());
    }

    @Test
    void surroundingSpacesAreIgnoredAroundSimpleToken() throws IOException {
        final Lexer lexer = lexer("  a  ,  b  ", CSVFormat.DEFAULT.builder().setIgnoreSurroundingSpaces(true).get());
        assertToken(lexer, Token.Type.TOKEN, "a");
        assertToken(lexer, Token.Type.EOF, "b");
    }

    @Test
    void tabsCountAsSurroundingWhitespace() throws IOException {
        final Lexer lexer = lexer("\ta\t", CSVFormat.DEFAULT.builder().setIgnoreSurroundingSpaces(true).get());
        assertToken(lexer, Token.Type.EOF, "a");
    }

    @Test
    void delimiterAfterWhitespaceIsFoundWhenIgnoringSpaces() throws IOException {
        final Lexer lexer = lexer(" ,b", CSVFormat.DEFAULT.builder().setIgnoreSurroundingSpaces(true).get());
        assertToken(lexer, Token.Type.TOKEN, "");
        assertToken(lexer, Token.Type.EOF, "b");
    }

    @Test
    void whitespaceBeforeLineBreakGivesEndOfRecordWhenIgnoringSpaces() throws IOException {
        final Lexer lexer = lexer("  \r\nx", CSVFormat.DEFAULT.builder().setIgnoreSurroundingSpaces(true).get());
        assertToken(lexer, Token.Type.EORECORD, "");
        assertToken(lexer, Token.Type.EOF, "x");
    }

    @Test
    void whitespaceAtEndOfInputGivesEofWhenIgnoringSpaces() throws IOException {
        assertToken(lexer("   ", CSVFormat.DEFAULT.builder().setIgnoreSurroundingSpaces(true).get()), Token.Type.EOF, "");
    }

    @Test
    void whitespaceIsKeptWhenNotIgnoringSpaces() throws IOException {
        assertToken(lexer(" a "), Token.Type.EOF, " a ");
    }

    @Test
    void encapsulatedTokenKeepsDelimiterInside() throws IOException {
        final Lexer lexer = lexer("\"a,b\",c");
        final Token first = next(lexer);
        assertEquals(Token.Type.TOKEN, first.type);
        assertEquals("a,b", first.content.toString());
        assertTrue(first.isQuoted);
        assertToken(lexer, Token.Type.EOF, "c");
    }

    @Test
    void doubledQuoteBecomesSingleQuote() throws IOException {
        final Token token = next(lexer("\"a\"\"b\""));
        assertEquals(Token.Type.EOF, token.type);
        assertEquals("a\"b", token.content.toString());
        assertTrue(token.isReady);
    }

    @Test
    void escapedQuoteInsideEncapsulatedTokenIsUnescaped() throws IOException {
        final Token token = next(lexer("\"a\\\"b\"", escaped()));
        assertEquals(Token.Type.EOF, token.type);
        assertEquals("a\"b", token.content.toString());
        assertTrue(token.isEscaped);
    }

    @Test
    void escapedNewlineInSimpleTokenIsUnescaped() throws IOException {
        final Token token = next(lexer("a\\nb", escaped()));
        assertEquals(Token.Type.EOF, token.type);
        assertEquals("a\nb", token.content.toString());
        assertTrue(token.isEscaped);
    }

    @Test
    void unknownEscapeIsKeptVerbatim() throws IOException {
        assertToken(lexer("a\\xb", escaped()), Token.Type.EOF, "a\\xb");
    }

    @Test
    void escapeAtEndOfInputIsRejected() {
        final Lexer lexer = lexer("a\\", escaped());
        assertThrows(CSVException.class, () -> next(lexer));
    }

    @Test
    void escapedDelimiterIsKeptInsideSimpleToken() throws IOException {
        final Token token = next(lexer("a\\,b", escaped()));
        assertEquals(Token.Type.EOF, token.type);
        assertEquals("a,b", token.content.toString());
        assertTrue(token.isEscaped);
    }

    @Test
    void closingQuoteFollowedByLineBreakGivesEndOfRecord() throws IOException {
        assertToken(lexer("\"a\"\r\n"), Token.Type.EORECORD, "a");
    }

    @Test
    void closingQuoteFollowedByWhitespaceBeforeDelimiterIsAccepted() throws IOException {
        assertToken(lexer("\"a\"  ,b"), Token.Type.TOKEN, "a");
    }

    @Test
    void closingQuoteAtEndOfInputGivesEofWithData() throws IOException {
        final Token token = next(lexer("\"a\""));
        assertEquals(Token.Type.EOF, token.type);
        assertEquals("a", token.content.toString());
        assertTrue(token.isReady);
    }

    @Test
    void invalidCharacterAfterClosingQuoteIsRejected() {
        final Lexer lexer = lexer("\"a\"x,b");
        final CSVException e = assertThrows(CSVException.class, () -> next(lexer));
        assertEquals("Invalid character between encapsulated token and delimiter at line: 1, position: 4", e.getMessage());
    }

    @Test
    void trailingDataAfterClosingQuoteIsKeptWhenAllowed() throws IOException {
        final Lexer lexer = lexer("\"a\"x,b", CSVFormat.DEFAULT.builder().setTrailingData(true).get());
        assertToken(lexer, Token.Type.TOKEN, "ax");
        assertToken(lexer, Token.Type.EOF, "b");
    }

    @Test
    void unterminatedEncapsulatedTokenIsRejected() {
        final Lexer lexer = lexer("\"abc");
        final CSVException e = assertThrows(CSVException.class, () -> next(lexer));
        assertEquals("(startline 1) EOF reached before encapsulated token finished", e.getMessage());
    }

    @Test
    void unterminatedEncapsulatedTokenIsAcceptedWhenLenient() throws IOException {
        final Lexer lexer = lexer("\"abc", CSVFormat.DEFAULT.builder().setLenientEof(true).get());
        final Token token = next(lexer);
        assertEquals(Token.Type.EOF, token.type);
        assertEquals("abc", token.content.toString());
        assertTrue(token.isReady);
    }

    @Test
    void commentLineIsReturnedTrimmed() throws IOException {
        final Lexer lexer = lexer("#  hello  \nx", CSVFormat.DEFAULT.builder().setCommentMarker('#').get());
        assertToken(lexer, Token.Type.COMMENT, "hello");
        assertToken(lexer, Token.Type.EOF, "x");
    }

    @Test
    void commentAtEndOfInputIsReturned() throws IOException {
        final Lexer lexer = lexer("#hi", CSVFormat.DEFAULT.builder().setCommentMarker('#').get());
        assertToken(lexer, Token.Type.COMMENT, "hi");
        assertEquals(Token.Type.EOF, next(lexer).type);
    }

    @Test
    void lonelyCommentMarkerGivesEof() throws IOException {
        final Token token = next(lexer("#", CSVFormat.DEFAULT.builder().setCommentMarker('#').get()));
        assertEquals(Token.Type.EOF, token.type);
        assertFalse(token.isReady);
    }

    @Test
    void commentMarkerInsideLineIsOrdinaryData() throws IOException {
        assertToken(lexer("a#b", CSVFormat.DEFAULT.builder().setCommentMarker('#').get()), Token.Type.EOF, "a#b");
    }

    @Test
    void multiCharacterDelimiterSplitsTokens() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").get();
        final Lexer lexer = lexer("a||b", format);
        assertToken(lexer, Token.Type.TOKEN, "a");
        assertToken(lexer, Token.Type.EOF, "b");
    }

    @Test
    void singleBarInsideMultiCharacterDelimiterIsOrdinaryData() throws IOException {
        assertToken(lexer("a|b", CSVFormat.DEFAULT.builder().setDelimiter("||").get()), Token.Type.EOF, "a|b");
    }

    @Test
    void multiCharacterDelimiterAtEndOfInputGivesEmptyLastToken() throws IOException {
        final Lexer lexer = lexer("a||", CSVFormat.DEFAULT.builder().setDelimiter("||").get());
        assertToken(lexer, Token.Type.TOKEN, "a");
        assertToken(lexer, Token.Type.EOF, "");
    }

    @Test
    void escapedMultiCharacterDelimiterIsKeptAsData() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").setEscape('\\').get();
        assertToken(lexer("a\\|\\|b", format), Token.Type.EOF, "a||b");
    }

    @Test
    void escapeSequencesAreTranslated() throws IOException {
        assertEquals("\r", readEscape("r"));
        assertEquals("\n", readEscape("n"));
        assertEquals("\t", readEscape("t"));
        assertEquals("\b", readEscape("b"));
        assertEquals("\f", readEscape("f"));
    }

    @Test
    void escapedControlCharactersAreReturnedAsIs() throws IOException {
        assertEquals("\r", readEscape("\r"));
        assertEquals("\n", readEscape("\n"));
        assertEquals("\f", readEscape("\f"));
        assertEquals("\t", readEscape("\t"));
        assertEquals("\b", readEscape("\b"));
    }

    @Test
    void escapedMetaCharactersAreReturnedAsIs() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setEscape('\\').setCommentMarker('#').get();
        assertEquals("\\", readEscape("\\", format));
        assertEquals("\"", readEscape("\"", format));
        assertEquals("#", readEscape("#", format));
        assertEquals(",", readEscape(",", format));
    }

    @Test
    void escapedDelimiterCharacterIsReturnedAsIs() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").get();
        assertEquals("|", readEscape("|", format));
    }

    @Test
    void escapeOfOrdinaryCharacterSignalsInvalidInput() throws IOException {
        final Lexer lexer = lexer(";");
        assertEquals(-1, lexer.readEscape());
        // The offending character was consumed.
        assertEquals(1, lexer.getCharacterPosition());
    }

    @Test
    void readEscapeAtEndOfInputIsRejected() {
        final Lexer lexer = lexer("");
        final CSVException e = assertThrows(CSVException.class, lexer::readEscape);
        assertEquals("EOF while processing escape sequence", e.getMessage());
    }

    @Test
    void crlfIsConsumedAsOneLineBreak() throws IOException {
        final Lexer lexer = lexer("\r\nx", CSVFormat.DEFAULT.builder().setIgnoreEmptyLines(false).get());
        assertToken(lexer, Token.Type.EORECORD, "");
        assertEquals("\r\n", lexer.getFirstEol());
        // Both the CR and the LF of the pair have been consumed; only 'x' remains.
        assertEquals(2, lexer.getCharacterPosition());
        assertToken(lexer, Token.Type.EOF, "x");
    }

    @Test
    void tabDelimiterIsFoundBeforeWhitespaceSkipping() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter('\t').setIgnoreSurroundingSpaces(true).get();
        final Lexer lexer = lexer("\tb", format);
        assertToken(lexer, Token.Type.TOKEN, "");
        assertToken(lexer, Token.Type.EOF, "b");
    }

    @Test
    void readEndOfLineRecognisesLfAndCrWithoutFollowingLf() throws IOException {
        assertTrue(lexer("x").readEndOfLine('\n'));
        assertFalse(lexer("x").readEndOfLine('x'));
    }

    @Test
    void isDelimiterMatchesSingleCharacterDelimiter() throws IOException {
        final Lexer lexer = lexer("");
        assertTrue(lexer.isDelimiter(','));
        assertFalse(lexer.isDelimiter('a'));
    }

    @Test
    void isEscapeDelimiterChecksNextCharactersAfterEscape() throws IOException {
        // isEscapeDelimiter() is called once the escape character has been consumed.
        final CSVFormat format = CSVFormat.DEFAULT.builder().setEscape('\\').get();
        assertTrue(lexer(",", format).isEscapeDelimiter());
        assertFalse(lexer("x", format).isEscapeDelimiter());
    }

    @Test
    void trimTrailingSpacesRemovesOnlyTrailingWhitespace() {
        final Lexer lexer = lexer("");
        final StringBuilder withTrailing = new StringBuilder("ab \t ");
        lexer.trimTrailingSpaces(withTrailing);
        assertEquals("ab", withTrailing.toString());

        final StringBuilder allSpaces = new StringBuilder("   ");
        lexer.trimTrailingSpaces(allSpaces);
        assertEquals("", allSpaces.toString());

        final StringBuilder noTrailing = new StringBuilder(" a b");
        lexer.trimTrailingSpaces(noTrailing);
        assertEquals(" a b", noTrailing.toString());
    }

    @Test
    void characterClassificationFollowsFormat() {
        final Lexer lexer = lexer("", CSVFormat.DEFAULT.builder().setEscape('\\').setCommentMarker('#').get());
        assertTrue(lexer.isQuoteChar('"'));
        assertFalse(lexer.isQuoteChar('\''));
        assertTrue(lexer.isEscape('\\'));
        assertFalse(lexer.isEscape('"'));
        assertTrue(lexer.isCommentStart('#'));
        assertFalse(lexer.isCommentStart('"'));
        assertTrue(lexer.isEndOfFile(-1));
        assertFalse(lexer.isEndOfFile('a'));
        assertTrue(lexer.isStartOfLine('\n'));
        assertTrue(lexer.isStartOfLine('\r'));
        assertTrue(lexer.isStartOfLine(-2));
        assertFalse(lexer.isStartOfLine('a'));
    }

    @Test
    void closeClosesUnderlyingReader() throws IOException {
        final Lexer lexer = lexer("a,b");
        assertFalse(lexer.isClosed());
        lexer.close();
        assertTrue(lexer.isClosed());
    }

    @Test
    void positionAndLineNumberTrackConsumedInput() throws IOException {
        final Lexer lexer = lexer("ab\ncd");
        assertToken(lexer, Token.Type.EORECORD, "ab");
        assertEquals(3, lexer.getCharacterPosition());
        assertEquals(1, lexer.getCurrentLineNumber());
        assertEquals(0, lexer.getBytesRead());
    }

    @Test
    void escapedFirstDelimiterCharacterIsNotAFullDelimiter() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").setEscape('\\').get();
        assertToken(lexer("a\\|x", format), Token.Type.EOF, "a|x");
    }

    @Test
    void escapeCharacterBetweenDelimiterCharactersMustMatch() throws IOException {
        final CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter("||").setEscape('\\').get();
        assertToken(lexer("a\\|a|b", format), Token.Type.EOF, "a|a|b");
    }

    private static String readEscape(final String input) throws IOException {
        return readEscape(input, CSVFormat.DEFAULT.builder().setEscape('\\').get());
    }

    private static String readEscape(final String input, final CSVFormat format) throws IOException {
        return String.valueOf((char) lexer(input, format).readEscape());
    }
}
