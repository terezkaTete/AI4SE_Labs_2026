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

import org.junit.jupiter.api.Test;

class CloseableUtilsTest {

    private static final class Res implements Closeable {
        int closes;
        final Throwable onClose;

        Res(final Throwable onClose) {
            this.onClose = onClose;
        }

        @Override
        public void close() throws IOException {
            closes++;
            if (onClose instanceof IOException) {
                throw (IOException) onClose;
            }
            if (onClose instanceof RuntimeException) {
                throw (RuntimeException) onClose;
            }
            if (onClose instanceof Error) {
                throw (Error) onClose;
            }
        }
    }

    @Test
    void closeSuppressingRequiresFailure() {
        assertThrows(NullPointerException.class, () -> CloseableUtils.closeSuppressing(new Res(null), null));
    }

    @Test
    void closeSuppressingClosesAndAddsNothingOnSuccess() {
        final Res r = new Res(null);
        final Exception failure = new Exception("f");
        CloseableUtils.closeSuppressing(r, failure);
        assertEquals(1, r.closes);
        assertEquals(0, failure.getSuppressed().length);
    }

    @Test
    void closeSuppressingAddsIoException() {
        final IOException c = new IOException("c");
        final Exception failure = new Exception("f");
        CloseableUtils.closeSuppressing(new Res(c), failure);
        assertArrayEquals(new Throwable[] {c}, failure.getSuppressed());
    }

    @Test
    void closeSuppressingAddsRuntimeAndError() {
        final RuntimeException c = new IllegalStateException("c");
        final Exception failure = new Exception("f");
        CloseableUtils.closeSuppressing(new Res(c), failure);
        assertArrayEquals(new Throwable[] {c}, failure.getSuppressed());
        final Error e = new AssertionError("e");
        final Exception failure2 = new Exception("f2");
        CloseableUtils.closeSuppressing(new Res(e), failure2);
        assertArrayEquals(new Throwable[] {e}, failure2.getSuppressed());
    }

    @Test
    void closeSuppressingIgnoresSameThrowable() {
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
    void useRequiresAction() {
        assertThrows(NullPointerException.class, () -> CloseableUtils.use(new Res(null), null));
    }

    @Test
    void useRunsActionThenCloses() throws IOException {
        final Res r = new Res(null);
        final int[] seen = {-1};
        CloseableUtils.use(r, x -> seen[0] = x.closes);
        assertEquals(0, seen[0]);
        assertEquals(1, r.closes);
    }

    @Test
    void useWithNullCloseable() throws IOException {
        final boolean[] ran = {false};
        CloseableUtils.use(null, x -> ran[0] = true);
        assertTrue(ran[0]);
    }

    @Test
    void useClosesAndRethrowsOnFailure() {
        final Res r = new Res(new IOException("close"));
        final IOException fail = new IOException("action");
        final IOException thrown = assertThrows(IOException.class, () -> CloseableUtils.use(r, x -> {
            throw fail;
        }));
        assertSame(fail, thrown);
        assertEquals(1, r.closes);
        assertEquals(1, fail.getSuppressed().length);
    }

    @Test
    void useRethrowsRuntimeAndError() {
        final Res r = new Res(null);
        final RuntimeException re = new IllegalStateException("x");
        assertSame(re, assertThrows(IllegalStateException.class, () -> CloseableUtils.use(r, x -> {
            throw re;
        })));
        assertEquals(1, r.closes);
        final Error er = new AssertionError("y");
        assertSame(er, assertThrows(AssertionError.class, () -> CloseableUtils.use(r, x -> {
            throw er;
        })));
        assertEquals(2, r.closes);
    }

    @Test
    void useThrowsCloseFailureAfterSuccessfulAction() {
        final IOException c = new IOException("c");
        final Res r = new Res(c);
        assertSame(c, assertThrows(IOException.class, () -> CloseableUtils.use(r, x -> { })));
        assertEquals(1, r.closes);
    }
}
