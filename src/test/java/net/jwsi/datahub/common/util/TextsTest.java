package net.jwsi.datahub.common.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TextsTest {

    @Test
    void singleLineRemovesLineBreaksAndLimitsLength() {
        assertThat(Texts.singleLine("invalid_token\r\n2026-11-11 INFO forged\tline", 300))
                .isEqualTo("invalid_token 2026-11-11 INFO forged line");
        assertThat(Texts.singleLine("abcdef", 3)).isEqualTo("abc");
        assertThat(Texts.singleLine(null, 3)).isNull();
    }
}
