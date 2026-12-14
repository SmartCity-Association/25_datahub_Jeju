package net.jwsi.datahub.ingest.vo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class SnapshotTest {
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16, 'J', 'F', 'I', 'F'};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10, 0, 0};

    @Test
    void jpegBase64() {
        Snapshot s = Snapshot.fromBase64(Base64.getEncoder().encodeToString(JPEG));

        assertThat(s.type()).isEqualTo(MediaType.IMAGE_JPEG);
        assertThat(s.bytes()).isEqualTo(JPEG);
    }

    @Test
    void dataUriAndLineBreaks() {
        String b64 = Base64.getMimeEncoder(4, "\r\n".getBytes()).encodeToString(PNG);

        Snapshot s = Snapshot.fromBase64("data:image/png;base64," + b64);

        assertThat(s.type()).isEqualTo(MediaType.IMAGE_PNG);
        assertThat(s.bytes()).isEqualTo(PNG);
    }

    @Test
    void notAnImage() {
        assertThat(Snapshot.fromBase64(Base64.getEncoder().encodeToString("<script>".getBytes()))).isNull();
        assertThat(Snapshot.fromBase64("not base64 !!")).isNull();
        assertThat(Snapshot.fromBase64("  ")).isNull();
        assertThat(Snapshot.fromBase64(null)).isNull();
    }
}
