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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class ExtendedBufferedReaderTest {

    private static ExtendedBufferedReader r(final String s) {
        return new ExtendedBufferedReader(new StringReader(s));
    }

    private static ExtendedBufferedReader tracking(final String s, final java.nio.charset.Charset cs) {
        return new ExtendedBufferedReader(new StringReader(s), cs, true);
    }

    /** Reader delivering at most {@code chunk} chars per call and reporting not-ready between chunks. */
    private static final class Chunky extends Reader {
        private final String s;
        private final int chunk;
        private int pos;

        Chunky(final String s, final int chunk) {
            this.s = s;
            this.chunk = chunk;
        }

        @Override
        public int read(final char[] buf, final int off, final int len) {
            if (pos >= s.length()) {
                return -1;
            }
            final int n = Math.min(Math.min(len, chunk), s.length() - pos);
            s.getChars(pos, pos + n, buf, off);
            pos += n;
            return n;
        }

        @Override
        public boolean ready() {
            return false;
        }

        @Override
        public void close() {
        }
    }

    @Test
    void initialState() throws IOException {
        final ExtendedBufferedReader in = r("");
        assertEquals(Constants.UNDEFINED, in.getLastChar());
        assertEquals(0, in.getLineNumber());
        assertEquals(0, in.getPosition());
        assertEquals(0, in.getBytesRead());
    }

    @Test
    void readTracksLastCharPositionAndLines() throws IOException {
        final ExtendedBufferedReader in = r("a\nb\r\nc\rd");
        assertEquals('a', in.read());
        assertEquals('a', in.getLastChar());
        assertEquals(1, in.getLineNumber());
        assertEquals(1, in.getPosition());
        assertEquals('\n', in.read());
        assertEquals(1, in.getLineNumber());
        assertEquals('b', in.read());
        assertEquals(2, in.getLineNumber());
        assertEquals('\r', in.read());
        assertEquals(2, in.getLineNumber());
        assertEquals('\n', in.read());
        assertEquals(2, in.getLineNumber());
        assertEquals('c', in.read());
        assertEquals('\r', in.read());
        assertEquals(3, in.getLineNumber());
        assertEquals('d', in.read());
        assertEquals(4, in.getLineNumber());
        assertEquals(-1, in.read());
        assertEquals(4, in.getLineNumber());
        assertEquals(-1, in.getLastChar());
        assertEquals(9, in.getPosition());
    }

    @Test
    void eofAfterNewlineDoesNotCountExtraLine() throws IOException {
        final ExtendedBufferedReader in = r("a\n");
        in.read();
        in.read();
        assertEquals(1, in.getLineNumber());
        assertEquals(-1, in.read());
        assertEquals(1, in.getLineNumber());
    }

    @Test
    void eofAfterCrDoesNotCountExtraLine() throws IOException {
        final ExtendedBufferedReader in = r("a\r");
        in.read();
        in.read();
        assertEquals(-1, in.read());
        assertEquals(1, in.getLineNumber());
    }

    @Test
    void eofAfterDataCountsLastLine() throws IOException {
        final ExtendedBufferedReader in = r("ab");
        in.read();
        in.read();
        assertEquals(-1, in.read());
        assertEquals(1, in.getLineNumber());
    }

    @Test
    void repeatedEofDoesNotCountLines() throws IOException {
        final ExtendedBufferedReader in = r("");
        assertEquals(-1, in.read());
        assertEquals(1, in.getLineNumber());
        assertEquals(-1, in.read());
        assertEquals(1, in.getLineNumber());
    }

    @Test
    void peekSingleChar() throws IOException {
        final ExtendedBufferedReader in = r("xy");
        assertEquals('x', in.peek());
        assertEquals('x', in.peek());
        assertEquals('x', in.read());
        assertEquals(1, in.getPosition());
    }

    @Test
    void peekArray() throws IOException {
        final ExtendedBufferedReader in = r("abc");
        final char[] buf = new char[2];
        assertEquals(2, in.peek(buf));
        assertArrayEquals(new char[] {'a', 'b'}, buf);
        assertEquals(0, in.getPosition());
        assertEquals('a', in.read());
    }

    @Test
    void peekArrayLongerThanInputReturnsAvailable() throws IOException {
        final ExtendedBufferedReader in = r("ab");
        final char[] buf = new char[5];
        assertEquals(2, in.peek(buf));
        assertEquals('a', buf[0]);
        assertEquals('b', buf[1]);
        assertEquals(0, buf[2]);
    }

    @Test
    void peekArrayAtEofReturnsEof() throws IOException {
        assertEquals(-1, r("").peek(new char[2]));
    }

    @Test
    void peekEmptyArrayReturnsZero() throws IOException {
        assertEquals(0, r("abc").peek(new char[0]));
    }

    @Test
    void peekArrayAssemblesChunkedInput() throws IOException {
        final ExtendedBufferedReader in = new ExtendedBufferedReader(new Chunky("abcdef", 1));
        final char[] buf = new char[4];
        assertEquals(4, in.peek(buf));
        assertArrayEquals(new char[] {'a', 'b', 'c', 'd'}, buf);
    }

    @Test
    void readBufferTracksStateAndLines() throws IOException {
        final ExtendedBufferedReader in = r("a\r\nb\nc");
        final char[] buf = new char[10];
        final int n = in.read(buf, 0, 10);
        assertEquals(6, n);
        assertEquals('c', in.getLastChar());
        assertEquals(6, in.getPosition());
        assertEquals(3, in.getLineNumber());
        assertEquals(-1, in.read(buf, 0, 10));
        assertEquals(-1, in.getLastChar());
        assertEquals(5, in.getPosition()); // an EOF read adds -1 to the position
    }

    @Test
    void readBufferCountsCrAndLfSeparately() throws IOException {
        final ExtendedBufferedReader in = r("a\rb\n\n");
        final char[] buf = new char[10];
        in.read(buf, 0, 10);
        assertEquals(3, in.getLineNumber());
    }

    @Test
    void readBufferLfAfterCrFromPreviousReadIsNotNewLine() throws IOException {
        final ExtendedBufferedReader in = r("a\r\nb");
        assertEquals('a', in.read());
        assertEquals('\r', in.read());
        assertEquals(1, in.getLineNumber());
        final char[] buf = new char[3];
        assertEquals(2, in.read(buf, 0, 3));
        assertEquals(1, in.getLineNumber() - 1);
        assertEquals(2, in.getLineNumber());
    }

    @Test
    void readBufferLfAtOffsetUsesPreviousBufferChar() throws IOException {
        final ExtendedBufferedReader in = r("\r\n\n");
        final char[] buf = new char[5];
        assertEquals(3, in.read(buf, 2, 3));
        assertEquals(2, in.getLineNumber());
    }

    @Test
    void readBufferZeroLengthReturnsZero() throws IOException {
        final ExtendedBufferedReader in = r("abc");
        assertEquals(0, in.read(new char[3], 0, 0));
        assertEquals(0, in.getPosition());
    }

    @Test
    void readBufferFillsFromChunkedSource() throws IOException {
        final ExtendedBufferedReader in = new ExtendedBufferedReader(new Chunky("abcdef", 2));
        final char[] buf = new char[5];
        assertEquals(5, in.read(buf, 0, 5));
        assertArrayEquals("abcde".toCharArray(), buf);
        assertEquals(5, in.getPosition());
        assertEquals('e', in.getLastChar());
    }

    @Test
    void readBufferShortWhenSourceEnds() throws IOException {
        final ExtendedBufferedReader in = new ExtendedBufferedReader(new Chunky("abc", 2));
        final char[] buf = new char[5];
        assertEquals(3, in.read(buf, 0, 5));
    }

    @Test
    void readLineVariants() throws IOException {
        final ExtendedBufferedReader in = r("one\ntwo\r\nthree\rfour\n\nlast");
        assertEquals("one", in.readLine());
        assertEquals("two", in.readLine());
        assertEquals("three", in.readLine());
        assertEquals("four", in.readLine());
        assertEquals("", in.readLine());
        assertEquals("last", in.readLine());
        assertNull(in.readLine());
    }

    @Test
    void readLineOnEmptyReturnsNull() throws IOException {
        assertNull(r("").readLine());
    }

    @Test
    void readLineAfterReadsKeepsLineNumbers() throws IOException {
        final ExtendedBufferedReader in = r("a\nb");
        in.readLine();
        assertEquals(1, in.getLineNumber());
        in.readLine();
        assertEquals(2, in.getLineNumber());
    }

    @Test
    void markAndResetRestoreAllState() throws IOException {
        final ExtendedBufferedReader in = tracking("ab\ncd", StandardCharsets.UTF_8);
        in.read();
        in.mark(10);
        in.read();
        in.read();
        in.read();
        assertEquals(4, in.getPosition());
        assertEquals(4, in.getBytesRead());
        in.reset();
        assertEquals(1, in.getPosition());
        assertEquals(1, in.getBytesRead());
        assertEquals('a', in.getLastChar());
        assertEquals(1, in.getLineNumber());
        assertEquals('b', in.read());
    }

    @Test
    void resetRestoresLineNumber() throws IOException {
        final ExtendedBufferedReader in = r("a\nb\nc");
        in.mark(10);
        in.read();
        in.read();
        in.read();
        in.read();
        assertEquals(2, in.getLineNumber());
        in.reset();
        assertEquals(0, in.getLineNumber());
        assertEquals(Constants.UNDEFINED, in.getLastChar());
    }

    @Test
    void closeSetsLastCharToEof() throws IOException {
        final ExtendedBufferedReader in = r("abc");
        in.read();
        in.close();
        assertEquals(-1, in.getLastChar());
        assertTrue(in.isClosed());
    }

    @Test
    void closeSetsLastCharEvenIfCloseFails() {
        final Reader failing = new StringReader("a") {
            @Override
            public void close() {
                throw new IllegalStateException("boom");
            }
        };
        final ExtendedBufferedReader in = new ExtendedBufferedReader(failing);
        assertThrows(IllegalStateException.class, in::close);
        assertEquals(-1, in.getLastChar());
    }

    @Test
    void bytesAreNotTrackedWithoutCharset() throws IOException {
        final ExtendedBufferedReader in = new ExtendedBufferedReader(new StringReader("abc"), null, true);
        in.read();
        assertEquals(0, in.getBytesRead());
        final ExtendedBufferedReader in2 = new ExtendedBufferedReader(new StringReader("abc"), StandardCharsets.UTF_8, false);
        in2.read();
        assertEquals(0, in2.getBytesRead());
    }

    @Test
    void bytesTrackedUtf8SingleReads() throws IOException {
        final ExtendedBufferedReader in = tracking("aé€😀", StandardCharsets.UTF_8);
        in.read();
        assertEquals(1, in.getBytesRead());
        in.read();
        assertEquals(3, in.getBytesRead());
        in.read();
        assertEquals(6, in.getBytesRead());
        in.read(); // high surrogate counts 0
        assertEquals(6, in.getBytesRead());
        in.read(); // low surrogate completes the pair
        assertEquals(10, in.getBytesRead());
        in.read(); // EOF
        assertEquals(10, in.getBytesRead());
    }

    @Test
    void bytesTrackedUtf16HasBomCorrected() throws IOException {
        final ExtendedBufferedReader in = tracking("ab", StandardCharsets.UTF_16);
        in.read();
        assertEquals(2, in.getBytesRead());
        in.read();
        assertEquals(4, in.getBytesRead());
    }

    @Test
    void bytesTrackedByBufferRead() throws IOException {
        final ExtendedBufferedReader in = tracking("aé€😀", StandardCharsets.UTF_8);
        final char[] buf = new char[10];
        assertEquals(5, in.read(buf, 0, 10));
        assertEquals(10, in.getBytesRead());
    }

    @Test
    void bytesTrackedByBufferReadUsesPreviousCharForSurrogatePair() throws IOException {
        final ExtendedBufferedReader in = tracking("😀", StandardCharsets.UTF_8);
        assertEquals('\uD83D', in.read());
        assertEquals(0, in.getBytesRead());
        final char[] buf = new char[1];
        assertEquals(1, in.read(buf, 0, 1));
        assertEquals(4, in.getBytesRead());
    }

    @Test
    void loneLowSurrogateFails() {
        final ExtendedBufferedReader in = tracking("\uDE00", StandardCharsets.UTF_8);
        assertThrows(CharacterCodingException.class, in::read);
    }

    @Test
    void lowSurrogateAfterNonHighFailsInBufferRead() {
        final ExtendedBufferedReader in = tracking("a\uDE00", StandardCharsets.UTF_8);
        assertThrows(CharacterCodingException.class, () -> in.read(new char[2], 0, 2));
    }

    @Test
    void bufferReadAtEofWithTrackingKeepsBytes() throws IOException {
        final ExtendedBufferedReader in = tracking("a", StandardCharsets.UTF_8);
        final char[] buf = new char[4];
        assertEquals(1, in.read(buf, 0, 4));
        assertEquals(-1, in.read(buf, 0, 4));
        assertEquals(1, in.getBytesRead());
    }
}
