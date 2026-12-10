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

import org.junit.jupiter.api.Test;

class TokenTest {

    @Test
    void defaults() {
        final Token t = new Token();
        assertEquals(Token.Type.INVALID, t.type);
        assertEquals(0, t.content.length());
        assertFalse(t.isReady);
        assertFalse(t.isQuoted);
        assertFalse(t.isEscaped);
        assertEquals("INVALID []", t.toString());
    }

    @Test
    void resetClearsEverything() {
        final Token t = new Token();
        t.type = Token.Type.EOF;
        t.content.append("abc");
        t.isReady = true;
        t.isQuoted = true;
        t.isEscaped = true;
        assertEquals("EOF [abc]", t.toString());
        t.reset();
        assertEquals(Token.Type.INVALID, t.type);
        assertEquals(0, t.content.length());
        assertFalse(t.isReady);
        assertFalse(t.isQuoted);
        assertFalse(t.isEscaped);
    }

    @Test
    void typeValues() {
        assertEquals(5, Token.Type.values().length);
        assertEquals(Token.Type.COMMENT, Token.Type.valueOf("COMMENT"));
        assertEquals(Token.Type.EORECORD, Token.Type.valueOf("EORECORD"));
        assertEquals(Token.Type.TOKEN, Token.Type.valueOf("TOKEN"));
    }
}
