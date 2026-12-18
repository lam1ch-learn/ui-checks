package ru.lachin.ui.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.lachin.ui.Config;

import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

final class CatalogPage {
    private static final By TITLES = By.cssSelector(".product_pod h3 a");
    private static final By HEADING = By.tagName("h1");
    private static final By CURRENT = By.cssSelector(".pager .current");
    private static final By NEXT = By.cssSelector(".next a");
    private static final By PREVIOUS = By.cssSelector(".previous a");
    private static final By COUNT = By.cssSelector("form strong:first-of-type");
    private static final By PRICE = By.cssSelector(".product_pod .price_color");

    private final WebDriver driver;
    private final WebDriverWait wait;

    CatalogPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Config.timeout());
        wait.until(visibilityOfElementLocated(TITLES));
    }

    static CatalogPage open(WebDriver driver) {
        driver.get(Config.get("catalog.url"));
        return new CatalogPage(driver);
    }

    String heading() {
        return driver.findElement(HEADING).getText();
    }

    List<String> titles() {
        return driver.findElements(TITLES).stream().map(a -> a.getDomAttribute("title")).toList();
    }

    int total() {
        return Integer.parseInt(driver.findElement(COUNT).getText());
    }

    String position() {
        return driver.findElement(CURRENT).getText();
    }

    String firstPrice() {
        return driver.findElement(PRICE).getText();
    }

    BookPage openFirst() {
        wait.until(elementToBeClickable(TITLES)).click();
        return new BookPage(driver);
    }

    CatalogPage category(String name) {
        return follow(By.linkText(name));
    }

    CatalogPage next() {
        return follow(NEXT);
    }

    CatalogPage previous() {
        return follow(PREVIOUS);
    }

    private CatalogPage follow(By link) {
        WebElement oldHeading = driver.findElement(HEADING);
        wait.until(elementToBeClickable(link)).click();
        wait.until(stalenessOf(oldHeading));
        return new CatalogPage(driver);
    }
}
