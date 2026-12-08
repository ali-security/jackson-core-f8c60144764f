package com.fasterxml.jackson.core.read;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;

import com.fasterxml.jackson.core.*;
import com.fasterxml.jackson.core.base.ParserMinimalBase;

/**
 * Verifies that {@link ParserMinimalBase#getValueAsDouble(double)} enforces
 * {@link StreamReadConstraints#getMaxNumberLength()} on textual values, both for
 * parsers outside of {@code ParserBase} (default constraints) and for regular
 * parsers (constraints configured on the factory).
 */
public class MinimalParserNumberLengthTest
    extends com.fasterxml.jackson.core.BaseTest
{
    private final static int DEFAULT_MAX_NUM_LEN = 1000;

    public void testMinimalParserTooLongStringAsDouble() throws Exception
    {
        JsonParser p = new StringValueParser(_digits(DEFAULT_MAX_NUM_LEN + 1));
        try {
            p.getValueAsDouble();
            fail("Should not pass: number length exceeds the default maximum");
        } catch (NumberFormatException e) {
            verifyException(e, "max number length of " + DEFAULT_MAX_NUM_LEN);
        }
        try {
            p.getValueAsDouble(1.25);
            fail("Should not pass: number length exceeds the default maximum");
        } catch (NumberFormatException e) {
            verifyException(e, "max number length of " + DEFAULT_MAX_NUM_LEN);
        }
    }

    public void testMinimalParserMaxLengthStringAsDouble() throws Exception
    {
        JsonParser p = new StringValueParser(_digits(DEFAULT_MAX_NUM_LEN));
        assertEquals(1.0, p.getValueAsDouble(), 0.0);
    }

    public void testFactoryParserStringAsDoubleUsesFactoryConstraints() throws Exception
    {
        final String doc = quote(_digits(DEFAULT_MAX_NUM_LEN + 1));

        JsonParser p = createParser(newStreamFactory(), MODE_READER, doc);
        assertToken(JsonToken.VALUE_STRING, p.nextToken());
        try {
            p.getValueAsDouble();
            fail("Should not pass: number length exceeds the default maximum");
        } catch (NumberFormatException e) {
            verifyException(e, "max number length of " + DEFAULT_MAX_NUM_LEN);
        }
        p.close();

        JsonFactory f = JsonFactory.builder()
                .streamReadConstraints(StreamReadConstraints.builder()
                        .withMaxNumberLength(DEFAULT_MAX_NUM_LEN * 2).build())
                .build();
        p = createParser(f, MODE_READER, doc);
        assertToken(JsonToken.VALUE_STRING, p.nextToken());
        assertEquals(1.0, p.getValueAsDouble(), 0.0);
        p.close();
    }

    // "00...01": numeric value 1.0, textual length 'len'
    private static String _digits(int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 1; i < len; ++i) {
            sb.append('0');
        }
        return sb.append('1').toString();
    }

    /**
     * Minimal parser (not extending {@code ParserBase}) positioned on a
     * {@code VALUE_STRING} token, so it uses the default constraints.
     */
    static class StringValueParser extends ParserMinimalBase
    {
        private final String _text;

        StringValueParser(String text) {
            _text = text;
            _currToken = JsonToken.VALUE_STRING;
        }

        @Override public JsonToken nextToken() { return null; }
        @Override protected void _handleEOF() { }
        @Override public String getCurrentName() { return null; }
        @Override public void close() { }
        @Override public boolean isClosed() { return false; }
        @Override public JsonStreamContext getParsingContext() { return null; }
        @Override public void overrideCurrentName(String name) { }
        @Override public String getText() { return _text; }
        @Override public char[] getTextCharacters() { return _text.toCharArray(); }
        @Override public boolean hasTextCharacters() { return false; }
        @Override public int getTextLength() { return _text.length(); }
        @Override public int getTextOffset() { return 0; }
        @Override public byte[] getBinaryValue(Base64Variant b64variant) { return null; }
        @Override public ObjectCodec getCodec() { return null; }
        @Override public void setCodec(ObjectCodec c) { }
        @Override public Version version() { return Version.unknownVersion(); }
        @Override public JsonLocation getCurrentLocation() { return null; }
        @Override public JsonLocation getTokenLocation() { return null; }
        @Override public Number getNumberValue() { return null; }
        @Override public NumberType getNumberType() { return null; }
        @Override public int getIntValue() { return 0; }
        @Override public long getLongValue() { return 0L; }
        @Override public BigInteger getBigIntegerValue() { return null; }
        @Override public float getFloatValue() { return 0.0f; }
        @Override public double getDoubleValue() { return 0.0; }
        @Override public BigDecimal getDecimalValue() { return null; }
    }
}
