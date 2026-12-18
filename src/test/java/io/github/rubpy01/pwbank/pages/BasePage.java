package io.github.rubpy01.pwbank.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/**
 * Base class for page objects. Playwright waits for elements by itself (auto-waiting),
 * so there are no explicit waits or sleeps anywhere in the page classes.
 */
public abstract class BasePage {

    protected final Page page;

    protected BasePage(Page page) {
        this.page = page;
    }

    protected Locator menuLink(String name) {
        return page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(name).setExact(true));
    }

    public Locator title() {
        return page.locator("#rightPanel h1.title:visible");
    }

    public AccountsOverviewPage goToAccountsOverview() {
        menuLink("Accounts Overview").click();
        return new AccountsOverviewPage(page);
    }

    public OpenAccountPage goToOpenNewAccount() {
        menuLink("Open New Account").click();
        return new OpenAccountPage(page);
    }

    public TransferFundsPage goToTransferFunds() {
        menuLink("Transfer Funds").click();
        return new TransferFundsPage(page);
    }

    public LoginPage logOut() {
        menuLink("Log Out").click();
        return new LoginPage(page);
    }
}
