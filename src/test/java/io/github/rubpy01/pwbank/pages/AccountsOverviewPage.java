package io.github.rubpy01.pwbank.pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.github.rubpy01.pwbank.utils.Money;
import java.math.BigDecimal;
import java.util.List;

public class AccountsOverviewPage extends BasePage {

    public AccountsOverviewPage(Page page) {
        super(page);
    }

    private Locator accountLinks() {
        return page.locator("#accountTable tbody tr td:first-child a");
    }

    /** Account numbers listed in the table. The assertion waits until the table is rendered. */
    public List<String> accountIds() {
        assertThat(accountLinks().first()).isVisible();
        return accountLinks().allInnerTexts().stream().map(String::trim).toList();
    }

    public BigDecimal balanceOf(String accountId) {
        Locator row = page.locator("#accountTable tbody tr").filter(new Locator.FilterOptions()
                .setHas(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(accountId).setExact(true))));
        return Money.parse(row.locator("td").nth(1).innerText());
    }
}
