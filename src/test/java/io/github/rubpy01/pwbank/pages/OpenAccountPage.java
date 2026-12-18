package io.github.rubpy01.pwbank.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;

public class OpenAccountPage extends BasePage {

    public OpenAccountPage(Page page) {
        super(page);
    }

    /** @param type CHECKING or SAVINGS */
    public OpenAccountPage openAccount(String type) {
        // The "from account" list is filled by an AJAX call; wait until it has options.
        page.waitForFunction("document.querySelector('#fromAccountId') && document.querySelector('#fromAccountId').options.length > 0");
        page.locator("#type").selectOption(new SelectOption().setLabel(type.toUpperCase()));
        page.locator("input[value='Open New Account']").click();
        return this;
    }

    public Locator resultTitle() {
        return page.locator("#openAccountResult h1.title");
    }

    public Locator newAccountId() {
        return page.locator("#newAccountId");
    }
}
