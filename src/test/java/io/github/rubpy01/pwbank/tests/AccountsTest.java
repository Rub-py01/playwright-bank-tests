package io.github.rubpy01.pwbank.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;
import org.assertj.core.api.Assertions;
import io.github.rubpy01.pwbank.flows.CustomerFlow;
import io.github.rubpy01.pwbank.pages.AccountsOverviewPage;
import io.github.rubpy01.pwbank.pages.OpenAccountPage;
import io.github.rubpy01.pwbank.support.PlaywrightTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@PlaywrightTest
class AccountsTest {

    @ParameterizedTest(name = "{0} account")
    @Tag("smoke")
    @ValueSource(strings = {"SAVINGS", "CHECKING"})
    @DisplayName("A customer can open a new account and see it in the overview")
    void openNewAccount(String type, Page page) {
        CustomerFlow.registerNewCustomer(page);

        OpenAccountPage result = new AccountsOverviewPage(page).goToOpenNewAccount().openAccount(type);

        assertThat(result.resultTitle()).hasText("Account Opened!");
        assertThat(result.newAccountId()).hasText(java.util.regex.Pattern.compile("\\d+"));
        String newId = result.newAccountId().innerText().trim();

        Assertions.assertThat(result.goToAccountsOverview().accountIds()).contains(newId);
    }
}
