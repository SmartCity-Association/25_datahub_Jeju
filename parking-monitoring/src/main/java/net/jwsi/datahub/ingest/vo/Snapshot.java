package net.jwsi.datahub.ingest.vo;

import java.util.Base64;

import org.springframework.http.MediaType;

public record Snapshot(MediaType type, byte[] bytes) {

    public static Snapshot fromBase64(String value) {
        if (value == null) {
            return null;
        }
        String s = value.trim();
        int comma = s.indexOf(',');
        if (s.startsWith("data:") && comma > 0) {
            s = s.substring(comma + 1);
        }
        if (s.isEmpty()) {
            return null;
        }
        byte[] bytes;
        try {
            bytes = Base64.getMimeDecoder().decode(s);
        } catch (IllegalArgumentException e) {
            return null;
        }
        MediaType type = typeOf(bytes);
        return type == null ? null : new Snapshot(type, bytes);
    }

    private static MediaType typeOf(byte[] b) {
        if (b.length > 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return MediaType.IMAGE_JPEG;
        }
        if (b.length > 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return MediaType.IMAGE_PNG;
        }
        return null;
    }
}
