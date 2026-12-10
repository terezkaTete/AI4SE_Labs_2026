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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.Closeable;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

class CloseableUtilsTest {

    private static final class Res implements Closeable {
        int closed;
        final Throwable toThrow;

        Res(final Throwable toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public void close() throws IOException {
            closed++;
            if (toThrow instanceof IOException) {
                throw (IOException) toThrow;
            }
            if (toThrow instanceof RuntimeException) {
                throw (RuntimeException) toThrow;
            }
            if (toThrow instanceof Error) {
                throw (Error) toThrow;
            }
        }
    }

    @Test
    void closeSuppressingRequiresFailure() {
        final Res r = new Res(null);
        final NullPointerException e = assertThrows(NullPointerException.class, () -> CloseableUtils.closeSuppressing(r, null));
        assertEquals("failure", e.getMessage());
        assertEquals(0, r.closed);
    }

    @Test
    void closeSuppressingClosesWithoutSuppressed() {
        final Res r = new Res(null);
        final Exception failure = new Exception("f");
        CloseableUtils.closeSuppressing(r, failure);
        assertEquals(1, r.closed);
        assertEquals(0, failure.getSuppressed().length);
    }

    @Test
    void closeSuppressingAddsIoCloseFailure() {
        final IOException closeFailure = new IOException("c");
        final Exception failure = new Exception("f");
        CloseableUtils.closeSuppressing(new Res(closeFailure), failure);
        assertArrayEquals(new Throwable[] {closeFailure}, failure.getSuppressed());
    }

    @Test
    void closeSuppressingAddsRuntimeAndErrorFailures() {
        final RuntimeException rt = new IllegalStateException("rt");
        final Exception f1 = new Exception("f");
        CloseableUtils.closeSuppressing(new Res(rt), f1);
        assertArrayEquals(new Throwable[] {rt}, f1.getSuppressed());
        final Error err = new AssertionError("err");
        final Exception f2 = new Exception("f");
        CloseableUtils.closeSuppressing(new Res(err), f2);
        assertArrayEquals(new Throwable[] {err}, f2.getSuppressed());
    }

    @Test
    void closeSuppressingDoesNotSuppressItself() {
        final IOException same = new IOException("same");
        CloseableUtils.closeSuppressing(new Res(same), same);
        assertEquals(0, same.getSuppressed().length);
    }

    @Test
    void closeSuppressingAcceptsNullCloseable() {
        final Exception failure = new Exception("f");
        CloseableUtils.closeSuppressing(null, failure);
        assertEquals(0, failure.getSuppressed().length);
    }

    @Test
    void useRunsActionThenCloses() throws IOException {
        final Res r = new Res(null);
        final AtomicInteger calls = new AtomicInteger();
        CloseableUtils.use(r, c -> {
            assertSame(r, c);
            assertEquals(0, r.closed);
            calls.incrementAndGet();
        });
        assertEquals(1, calls.get());
        assertEquals(1, r.closed);
    }

    @Test
    void useRequiresAction() {
        final Res r = new Res(null);
        final NullPointerException e = assertThrows(NullPointerException.class, () -> CloseableUtils.use(r, null));
        assertEquals("action", e.getMessage());
        assertEquals(0, r.closed);
    }

    @Test
    void useClosesAndRethrowsActionFailure() {
        final IOException closeFailure = new IOException("close");
        final Res r = new Res(closeFailure);
        final IOException actionFailure = new IOException("action");
        final IOException thrown = assertThrows(IOException.class, () -> CloseableUtils.use(r, c -> {
            throw actionFailure;
        }));
        assertSame(actionFailure, thrown);
        assertEquals(1, r.closed);
        assertArrayEquals(new Throwable[] {closeFailure}, thrown.getSuppressed());
    }

    @Test
    void useRethrowsRuntimeAndErrorFailures() {
        final Res r1 = new Res(null);
        final IllegalStateException rt = new IllegalStateException("rt");
        assertSame(rt, assertThrows(IllegalStateException.class, () -> CloseableUtils.use(r1, c -> {
            throw rt;
        })));
        assertEquals(1, r1.closed);
        final Res r2 = new Res(null);
        final AssertionError err = new AssertionError("e");
        assertSame(err, assertThrows(AssertionError.class, () -> CloseableUtils.use(r2, c -> {
            throw err;
        })));
        assertEquals(1, r2.closed);
    }

    @Test
    void useThrowsCloseFailureAfterSuccessfulAction() {
        final IOException closeFailure = new IOException("close");
        final Res r = new Res(closeFailure);
        assertSame(closeFailure, assertThrows(IOException.class, () -> CloseableUtils.use(r, c -> { })));
        assertTrue(r.closed == 1);
    }
}
