package net.jwsi.datahub.master.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;

class ChargerInfoUpdateTest {

    @Test
    void onlyYesNoKeptForConstrainedFlags() {
        ChargerInfoUpdate u = ChargerInfoUpdate.from(Map.of("PRK_FEE_FREE_YN", "y", "USER_LMT_YN", "무료", "CNVNC_PRV_YN", " N "));
        assertThat(u.prkFeeFreeYn()).isEqualTo("Y");
        assertThat(u.userLmtYn()).isNull();
        assertThat(u.cnvncPrvYn()).isEqualTo("N");
    }
}
