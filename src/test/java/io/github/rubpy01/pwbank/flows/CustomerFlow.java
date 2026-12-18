package io.github.rubpy01.pwbank.flows;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;
import io.github.rubpy01.pwbank.pages.AccountsOverviewPage;
import io.github.rubpy01.pwbank.pages.RegistrationPage;
import io.github.rubpy01.pwbank.utils.Customer;
import io.github.rubpy01.pwbank.utils.TestData;
import java.util.List;

/** Reusable set-up steps, so each test starts from a known state without depending on other tests. */
public final class CustomerFlow {

    private CustomerFlow() {
    }

    /** Registers a brand new customer through the UI. The bank logs the new customer in automatically. */
    public static Customer registerNewCustomer(Page page) {
        Customer customer = TestData.newCustomer();
        new RegistrationPage(page).open().register(customer);
        assertThat(page.locator("#rightPanel h1.title:visible")).hasText("Welcome " + customer.username());
        return customer;
    }

    /** Makes sure the logged-in customer has at least two accounts and returns their numbers. */
    public static List<String> ensureTwoAccounts(Page page) {
        AccountsOverviewPage overview = new AccountsOverviewPage(page).goToAccountsOverview();
        List<String> ids = overview.accountIds();
        if (ids.size() < 2) {
            overview.goToOpenNewAccount().openAccount("SAVINGS");
            assertThat(page.locator("#openAccountResult h1.title")).hasText("Account Opened!");
            ids = new AccountsOverviewPage(page).goToAccountsOverview().accountIds();
        }
        return ids;
    }
}
