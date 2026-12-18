package io.github.rubpy01.pwbank.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Fast checks of the helpers; no browser needed. */
class UtilsTest {

    @Test
    void moneyParsesSymbolsAndThousandsSeparators() {
        assertThat(Money.parse("$1,234.50")).isEqualByComparingTo(new BigDecimal("1234.50"));
        assertThat(Money.parse("-$20.00")).isEqualByComparingTo(new BigDecimal("-20.00"));
    }

    @Test
    void moneyRejectsTextWithoutNumbers() {
        assertThatThrownBy(() -> Money.parse("n/a")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void uniqueNamesDifferEveryTime() {
        assertThat(TestData.unique("user")).isNotEqualTo(TestData.unique("user")).startsWith("user_");
    }

    @Test
    void newCustomersGetDifferentUsernamesAndAValidPassword() {
        Customer a = TestData.newCustomer();
        Customer b = TestData.newCustomer();
        assertThat(a.username()).isNotEqualTo(b.username());
        assertThat(a.password()).hasSizeGreaterThanOrEqualTo(8);
    }
}
