package ru.lachin.ui.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.lachin.ui.Config;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

final class BookPage {
    private static final By TITLE = By.cssSelector(".product_main h1");
    private static final By PRICE = By.cssSelector(".product_main .price_color");
    private static final By CATEGORY = By.cssSelector(".breadcrumb li:nth-last-child(2) a");

    private final WebDriver driver;
    private final WebDriverWait wait;

    BookPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Config.timeout());
        wait.until(visibilityOfElementLocated(TITLE));
    }

    String title() {
        return driver.findElement(TITLE).getText();
    }

    String price() {
        return driver.findElement(PRICE).getText();
    }

    CatalogPage backToCategory() {
        wait.until(elementToBeClickable(CATEGORY)).click();
        return new CatalogPage(driver);
    }
}
