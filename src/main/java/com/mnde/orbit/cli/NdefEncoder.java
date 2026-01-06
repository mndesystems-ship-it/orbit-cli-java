package com.mnde.orbit.cli;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public final class NdefEncoder {

    private NdefEncoder() {}

    /**
     * Encode a single-record NDEF message with a MIME record:
     * Type: application/orbit+json
     * Payload: UTF-8 JSON bytes
     */
    public static byte[] encodeOrbitJson(String json) {
        byte[] type = "application/orbit+json".getBytes(StandardCharsets.US_ASCII);
        byte[] payload = json.getBytes(StandardCharsets.UTF_8);

        boolean mb = true; // message begin
        boolean me = true; // message end
        boolean cf = false;
        boolean sr = payload.length < 256;
        boolean il = false;

        byte tnf = 0x02; // MIME_MEDIA

        byte flags = 0;
        if (mb) flags |= 0x80;
        if (me) flags |= 0x40;
        if (cf) flags |= 0x20;
        if (sr) flags |= 0x10;
        if (il) flags |= 0x08;
        flags |= tnf;

        int headerSize =
                1 + // flags
                1 + // type length
                (sr ? 1 : 4) + // payload length
                type.length;

        ByteBuffer buffer = ByteBuffer.allocate(headerSize + payload.length);

        buffer.put(flags);
        buffer.put((byte) type.length);

        if (sr) {
            buffer.put((byte) payload.length);
        } else {
            buffer.putInt(payload.length);
        }

        buffer.put(type);
        buffer.put(payload);

        return buffer.array();
    }
}
