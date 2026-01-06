package com.mnde.orbit.cli;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public final class NdefDecoder {

    private NdefDecoder() {}

    public static String decodeSingleRecord(byte[] ndef) {
        ByteBuffer buf = ByteBuffer.wrap(ndef);

        byte flags = buf.get();
        boolean sr = (flags & 0x10) != 0;

        int typeLength = Byte.toUnsignedInt(buf.get());
        int payloadLength = sr
                ? Byte.toUnsignedInt(buf.get())
                : buf.getInt();

        byte[] type = new byte[typeLength];
        buf.get(type);

        String mimeType = new String(type, StandardCharsets.US_ASCII);
        if (!"application/orbit+json".equals(mimeType)) {
            throw new IllegalStateException("Unexpected MIME type: " + mimeType);
        }

        byte[] payload = new byte[payloadLength];
        buf.get(payload);

        return new String(payload, StandardCharsets.UTF_8);
    }
}
