package net.jwsi.datahub.risk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;

class RiskRuleProviderTest {

    @Test
    void loadsDefaultRuleFileFromClasspath() {
        RiskRuleProvider provider = new RiskRuleProvider(new DefaultResourceLoader(),
                "classpath:risk/rule-rb-1.1.json", "RB-1.1");

        assertThat(provider.current().version()).isEqualTo("RB-1.1");
        assertThat(provider.current().baseScores()).isNotEmpty();
    }

    @Test
    void failsFastWhenRuleFileIsMissing() {
        assertThatThrownBy(() -> new RiskRuleProvider(new DefaultResourceLoader(), "classpath:risk/none.json", "X"))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("classpath:risk/none.json");
    }
}
