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

    private static ExtendedBufferedReader reader(final String s) {
        return new ExtendedBufferedReader(new StringReader(s));
    }

    @Test
    void initialState() {
        final ExtendedBufferedReader r = reader("ab");
        assertEquals(Constants.UNDEFINED, r.getLastChar());
        assertEquals(0, r.getLineNumber());
        assertEquals(0, r.getPosition());
        assertEquals(0, r.getBytesRead());
    }

    @Test
    void readTracksLastCharPositionAndLines() throws IOException {
        final ExtendedBufferedReader r = reader("a\nb\r\nc\rd");
        assertEquals('a', r.read());
        assertEquals('a', r.getLastChar());
        assertEquals(1, r.getLineNumber());
        assertEquals(1, r.getPosition());
        assertEquals('\n', r.read());
        assertEquals(1, r.getLineNumber());
        assertEquals('b', r.read());
        assertEquals(2, r.getLineNumber());
        assertEquals('\r', r.read());
        assertEquals(2, r.getLineNumber());
        assertEquals('\n', r.read());
        assertEquals(2, r.getLineNumber());
        assertEquals('c', r.read());
        assertEquals(3, r.getLineNumber());
        assertEquals('\r', r.read());
        assertEquals(3, r.getLineNumber());
        assertEquals('d', r.read());
        assertEquals(4, r.getLineNumber());
        assertEquals(-1, r.read());
        assertEquals(4, r.getLineNumber());
        assertEquals(-1, r.getLastChar());
        assertEquals(9, r.getPosition());
        assertEquals(-1, r.read());
        assertEquals(4, r.getLineNumber());
    }

    @Test
    void eofAfterNewlineDoesNotAddLine() throws IOException {
        final ExtendedBufferedReader r = reader("a\n");
        r.read();
        r.read();
        assertEquals(-1, r.read());
        assertEquals(1, r.getLineNumber());
        final ExtendedBufferedReader r2 = reader("a\r");
        r2.read();
        r2.read();
        assertEquals(-1, r2.read());
        assertEquals(1, r2.getLineNumber());
    }

    @Test
    void emptyInputHasZeroLines() throws IOException {
        final ExtendedBufferedReader r = reader("");
        assertEquals(-1, r.read());
        assertEquals(1, r.getLineNumber());
    }

    @Test
    void peekDoesNotConsume() throws IOException {
        final ExtendedBufferedReader r = reader("abc");
        assertEquals('a', r.peek());
        assertEquals(0, r.getPosition());
        final char[] buf = new char[2];
        assertEquals(2, r.peek(buf));
        assertEquals('a', buf[0]);
        assertEquals('b', buf[1]);
        assertEquals('a', r.read());
    }

    @Test
    void peekArrayShortAndEmpty() throws IOException {
        final ExtendedBufferedReader r = reader("ab");
        final char[] buf = new char[5];
        assertEquals(2, r.peek(buf));
        assertEquals('a', buf[0]);
        assertEquals('b', buf[1]);
        assertEquals(0, r.peek(new char[0]));
        r.read();
        r.read();
        assertEquals(-1, r.peek(new char[1]));
    }

    @Test
    void readArrayCountsLines() throws IOException {
        final ExtendedBufferedReader r = reader("a\r\nb\nc\rd");
        final char[] buf = new char[20];
        assertEquals(0, r.read(buf, 0, 0));
        assertEquals(8, r.read(buf, 0, 20));
        assertEquals('d', r.getLastChar());
        assertEquals(8, r.getPosition());
        assertEquals(4, r.getLineNumber());
        assertEquals(-1, r.read(buf, 0, 20));
        assertEquals(-1, r.getLastChar());
        assertEquals(7, r.getPosition());
    }

    @Test
    void readArrayLfAfterCrAcrossCalls() throws IOException {
        final ExtendedBufferedReader r = reader("a\r\nb");
        final char[] buf = new char[2];
        assertEquals(2, r.read(buf, 0, 2));
        assertEquals(1, r.getLineNumber());
        assertEquals(1, r.read(buf, 0, 1));
        assertEquals('\n', buf[0]);
        assertEquals(1, r.getLineNumber());
    }

    @Test
    void readArrayLfWithoutCrCounts() throws IOException {
        final ExtendedBufferedReader r = reader("\n\n");
        final char[] buf = new char[2];
        assertEquals(2, r.read(buf, 0, 2));
        assertEquals(2, r.getLineNumber());
    }

    @Test
    void readArrayWithOffset() throws IOException {
        final ExtendedBufferedReader r = reader("xyz");
        final char[] buf = new char[5];
        assertEquals(2, r.read(buf, 1, 2));
        assertEquals('x', buf[1]);
        assertEquals('y', buf[2]);
    }

    @Test
    void readLine() throws IOException {
        final ExtendedBufferedReader r = reader("one\ntwo\r\nthree\rfour");
        assertEquals("one", r.readLine());
        assertEquals("two", r.readLine());
        assertEquals("three", r.readLine());
        assertEquals("four", r.readLine());
        assertNull(r.readLine());
    }

    @Test
    void readLineEmptyLines() throws IOException {
        final ExtendedBufferedReader r = reader("\n\r\nx");
        assertEquals("", r.readLine());
        assertEquals("", r.readLine());
        assertEquals("x", r.readLine());
        assertNull(r.readLine());
    }

    @Test
    void markAndReset() throws IOException {
        final ExtendedBufferedReader r = reader("ab\ncd");
        r.read();
        r.mark(10);
        r.read();
        r.read();
        r.read();
        assertEquals(2, r.getLineNumber());
        assertEquals(4, r.getPosition());
        r.reset();
        assertEquals('a', r.getLastChar());
        assertEquals(1, r.getPosition());
        assertEquals(1, r.getLineNumber());
        assertEquals(0, r.getBytesRead());
        assertEquals('b', r.read());
    }

    @Test
    void markAndResetRestoresBytes() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("abcd"), StandardCharsets.UTF_8, true);
        r.read();
        r.mark(10);
        r.read();
        r.read();
        assertEquals(3, r.getBytesRead());
        r.reset();
        assertEquals(1, r.getBytesRead());
    }

    @Test
    void closeSetsEof() throws IOException {
        final ExtendedBufferedReader r = reader("ab");
        r.read();
        assertTrue(!r.isClosed());
        r.close();
        assertTrue(r.isClosed());
        assertEquals(-1, r.getLastChar());
    }

    @Test
    void closeSetsLastCharEvenIfCloseThrows() {
        final Reader failing = new Reader() {
            @Override
            public int read(final char[] cbuf, final int off, final int len) {
                return -1;
            }

            @Override
            public void close() throws IOException {
                throw new IOException("boom");
            }
        };
        final ExtendedBufferedReader r = new ExtendedBufferedReader(failing);
        assertThrows(IOException.class, r::close);
        assertEquals(-1, r.getLastChar());
    }

    @Test
    void bytesTrackedUtf8() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("aé€😀"), StandardCharsets.UTF_8, true);
        assertEquals('a', r.read());
        assertEquals(1, r.getBytesRead());
        r.read();
        assertEquals(3, r.getBytesRead());
        r.read();
        assertEquals(6, r.getBytesRead());
        r.read();
        assertEquals(6, r.getBytesRead());
        r.read();
        assertEquals(10, r.getBytesRead());
        assertEquals(-1, r.read());
        assertEquals(10, r.getBytesRead());
    }

    @Test
    void bytesTrackedUtf16HasBomExcluded() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("ab"), StandardCharsets.UTF_16, true);
        r.read();
        assertEquals(2, r.getBytesRead());
        r.read();
        assertEquals(4, r.getBytesRead());
    }

    @Test
    void bytesTrackedWithArrayRead() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("aé😀z"), StandardCharsets.UTF_8, true);
        final char[] buf = new char[10];
        assertEquals(5, r.read(buf, 0, 10));
        assertEquals(1 + 2 + 4 + 1, r.getBytesRead());
        assertEquals(-1, r.read(buf, 0, 10));
        assertEquals(8, r.getBytesRead());
    }

    @Test
    void bytesNotTrackedWithoutFlag() throws IOException {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("ab"), StandardCharsets.UTF_8, false);
        r.read();
        assertEquals(0, r.getBytesRead());
        final ExtendedBufferedReader r2 = new ExtendedBufferedReader(new StringReader("ab"), null, true);
        r2.read();
        assertEquals(0, r2.getBytesRead());
    }

    @Test
    void loneLowSurrogateFails() {
        final ExtendedBufferedReader r = new ExtendedBufferedReader(new StringReader("\ude00"), StandardCharsets.UTF_8, true);
        assertThrows(CharacterCodingException.class, r::read);
    }

    @Test
    void shortReadsAreCompleted() throws IOException {
        final Reader chunked = new Reader() {
            private final String data = "abcdef";
            private int pos;

            @Override
            public int read(final char[] cbuf, final int off, final int len) {
                if (pos >= data.length()) {
                    return -1;
                }
                cbuf[off] = data.charAt(pos++);
                return 1;
            }

            @Override
            public boolean ready() {
                return false;
            }

            @Override
            public void close() {
                // empty
            }
        };
        final ExtendedBufferedReader r = new ExtendedBufferedReader(chunked);
        final char[] buf = new char[4];
        assertEquals(4, r.read(buf, 0, 4));
        assertEquals("abcd", new String(buf));
        assertEquals(2, r.read(buf, 0, 4));
        assertEquals("ef", new String(buf, 0, 2));
    }
}
