package io.github.rubpy01.pwbank.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;
import org.assertj.core.api.Assertions;
import io.github.rubpy01.pwbank.flows.CustomerFlow;
import io.github.rubpy01.pwbank.pages.AccountsOverviewPage;
import io.github.rubpy01.pwbank.pages.TransferFundsPage;
import io.github.rubpy01.pwbank.support.PlaywrightTest;
import io.github.rubpy01.pwbank.utils.Money;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@PlaywrightTest
class TransferTest {

    @Test
    @Tag("smoke")
    @DisplayName("Transfer between two accounts is confirmed and both balances change")
    void transferBetweenOwnAccounts(Page page) {
        transferAndVerify("50", page);
    }

    @ParameterizedTest(name = "amount {0}")
    @Tag("regression")
    @ValueSource(strings = {"1", "25", "100"})
    @DisplayName("Balances stay consistent for different amounts")
    void balancesStayConsistent(String amount, Page page) {
        transferAndVerify(amount, page);
    }

    private static void transferAndVerify(String amount, Page page) {
        CustomerFlow.registerNewCustomer(page);
        List<String> ids = CustomerFlow.ensureTwoAccounts(page);
        String source = ids.get(0);
        String target = ids.get(1);

        AccountsOverviewPage overview = new AccountsOverviewPage(page).goToAccountsOverview();
        overview.accountIds();
        BigDecimal sourceBefore = overview.balanceOf(source);
        BigDecimal targetBefore = overview.balanceOf(target);

        TransferFundsPage transfer = overview.goToTransferFunds().transfer(source, target, amount);

        assertThat(transfer.resultTitle()).hasText("Transfer Complete!");
        assertThat(transfer.result()).containsText(TransferFundsPage.CONFIRMATION);
        Assertions.assertThat(Money.parse(transfer.transferredAmount())).isEqualByComparingTo(new BigDecimal(amount));

        AccountsOverviewPage after = transfer.goToAccountsOverview();
        after.accountIds();
        Assertions.assertThat(after.balanceOf(source)).isEqualByComparingTo(sourceBefore.subtract(new BigDecimal(amount)));
        Assertions.assertThat(after.balanceOf(target)).isEqualByComparingTo(targetBefore.add(new BigDecimal(amount)));
    }
}
