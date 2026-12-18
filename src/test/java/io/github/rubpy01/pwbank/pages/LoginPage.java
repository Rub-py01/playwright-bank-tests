package io.github.rubpy01.pwbank.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.github.rubpy01.pwbank.support.Config;

public class LoginPage extends BasePage {

    public LoginPage(Page page) {
        super(page);
    }

    public LoginPage open() {
        page.navigate(Config.baseUrl() + "/index.htm");
        return this;
    }

    public LoginPage submit(String username, String password) {
        page.locator("#loginPanel input[name='username']").fill(username);
        page.locator("#loginPanel input[name='password']").fill(password);
        page.locator("#loginPanel input[value='Log In']").click();
        return this;
    }

    public AccountsOverviewPage loginAs(String username, String password) {
        submit(username, password);
        return new AccountsOverviewPage(page);
    }

    public Locator panelTitle() {
        return page.locator("#leftPanel h2");
    }

    public Locator error() {
        return page.locator("#rightPanel p.error");
    }
}
