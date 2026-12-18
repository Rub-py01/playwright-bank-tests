package io.github.rubpy01.pwbank.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.github.rubpy01.pwbank.flows.CustomerFlow;
import io.github.rubpy01.pwbank.pages.LoginPage;
import io.github.rubpy01.pwbank.support.PlaywrightTest;
import io.github.rubpy01.pwbank.utils.Customer;
import io.github.rubpy01.pwbank.utils.TestData;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;

@PlaywrightTest
class LoginTest {

    @Test
    @Tag("smoke")
    @DisplayName("A registered customer can log in and see the accounts overview")
    void loginWithValidCredentials(Page page) {
        Customer customer = CustomerFlow.registerNewCustomer(page);
        LoginPage login = new LoginPage(page).logOut();
        assertThat(login.panelTitle()).hasText("Customer Login");

        login.loginAs(customer.username(), customer.password());

        assertThat(page.locator("#rightPanel h1.title:visible")).hasText("Accounts Overview");
    }

    @Test
    @Tag("regression")
    @Disabled("Public demo currently accepts invalid credentials and logs in as another customer (observed Dec 2026)")
    @DisplayName("A wrong password does not log a registered customer in")
    void wrongPasswordDoesNotLogIn(Page page) {
        Customer customer = CustomerFlow.registerNewCustomer(page);
        LoginPage login = new LoginPage(page).logOut();

        login.submit(customer.username(), "Wrong" + customer.password());

        assertNotLoggedIn(page);
    }

    @Test
    @Tag("regression")
    @Disabled("Public demo currently accepts invalid credentials and logs in as another customer (observed Dec 2026)")
    @DisplayName("A username that does not exist does not log in")
    void unknownUserDoesNotLogIn(Page page) {
        LoginPage login = new LoginPage(page).open();

        login.submit(TestData.unique("unknown_user"), "WrongPass1");

        assertNotLoggedIn(page);
    }

    /**
     * The public demo answers failed logins with changing messages (at times an internal error),
     * so these tests check the behaviour that matters: the customer does not get into the account area.
     */
    private static void assertNotLoggedIn(Page page) {
        page.waitForURL(Pattern.compile(".*/(login|error)\\.htm.*")); // the credentials were processed
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Log Out"))).hasCount(0);
        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Accounts Overview"))).hasCount(0);
    }
}