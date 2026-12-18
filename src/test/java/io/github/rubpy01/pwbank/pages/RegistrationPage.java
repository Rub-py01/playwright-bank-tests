package io.github.rubpy01.pwbank.pages;

import com.microsoft.playwright.Page;
import io.github.rubpy01.pwbank.support.Config;
import io.github.rubpy01.pwbank.utils.Customer;

public class RegistrationPage extends BasePage {

    public RegistrationPage(Page page) {
        super(page);
    }

    public RegistrationPage open() {
        page.navigate(Config.baseUrl() + "/register.htm");
        return this;
    }

    public RegistrationPage register(Customer customer) {
        fill("customer.firstName", customer.firstName());
        fill("customer.lastName", customer.lastName());
        fill("customer.address.street", customer.street());
        fill("customer.address.city", customer.city());
        fill("customer.address.state", customer.state());
        fill("customer.address.zipCode", customer.zipCode());
        fill("customer.phoneNumber", customer.phone());
        fill("customer.ssn", customer.ssn());
        fill("customer.username", customer.username());
        fill("customer.password", customer.password());
        fill("repeatedPassword", customer.password());
        page.locator("input[value='Register']").click();
        return this;
    }

    private void fill(String id, String value) {
        page.locator("input[id='" + id + "']").fill(value);
    }
}
