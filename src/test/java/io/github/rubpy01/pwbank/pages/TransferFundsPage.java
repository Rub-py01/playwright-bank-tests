package io.github.rubpy01.pwbank.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TransferFundsPage extends BasePage {

    /** Matches e.g. "$50.00 has been transferred from account #1 to account #2." */
    public static final Pattern CONFIRMATION =
            Pattern.compile("\\$?\\s*([\\d,]+(?:\\.\\d+)?)\\s+has been transferred");

    public TransferFundsPage(Page page) {
        super(page);
    }

    public TransferFundsPage transfer(String fromAccountId, String toAccountId, String amount) {
        page.waitForFunction("document.querySelector('#fromAccountId') && document.querySelector('#fromAccountId').options.length > 0");
        page.locator("#amount").fill(amount);
        page.locator("#fromAccountId").selectOption(fromAccountId);
        page.locator("#toAccountId").selectOption(toAccountId);
        page.locator("input[value='Transfer']").click();
        return this;
    }

    public Locator result() {
        return page.locator("#showResult");
    }

    public Locator resultTitle() {
        return page.locator("#showResult h1.title");
    }

    /** Amount read from the confirmation sentence. Call after asserting that the sentence is visible. */
    public String transferredAmount() {
        Matcher matcher = CONFIRMATION.matcher(result().innerText());
        if (!matcher.find()) {
            throw new AssertionError("Confirmation sentence not found. Panel text was: [" + result().innerText() + "]");
        }
        return matcher.group(1);
    }
}
