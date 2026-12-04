package net.jwsi.datahub.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LoginControllerTest {

    @Test
    void dhubDenialsAreShownInKorean() {
        assertThat(LoginController.localized("User not registered")).startsWith("D.Hub2에 등록되지 않은 사용자");
        assertThat(LoginController.localized("User is inactive")).isEqualTo("D.Hub2에서 사용이 중지된 사용자입니다.");
        assertThat(LoginController.localized("사용이 중지된 사용자입니다.")).isEqualTo("사용이 중지된 사용자입니다.");
    }
}
