package ru.lachin.ui.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.lachin.ui.Config;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

final class WikipediaPage {
    private static final By FORWARD = AppiumBy.accessibilityId("Forward");
    private static final By CLOSE = AppiumBy.accessibilityId("Close");
    private static final By SEARCH_CARD = AppiumBy.id("search_card");
    private static final By FIELD = AppiumBy.id("search_src_text");
    private static final By ARTICLE = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.webkit.WebView\").textMatches(\".+\")");

    private final WebDriverWait wait;

    WikipediaPage(AndroidDriver driver) {
        wait = new WebDriverWait(driver, Config.timeout());
        wait.ignoring(StaleElementReferenceException.class);
    }

    private static By text(String label) {
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + label + "\")");
    }

    private void tap(By locator) {
        wait.until(elementToBeClickable(locator)).click();
    }

    void openSearchTab() {
        tap(FORWARD);
        wait.until(visibilityOfElementLocated(text("Data & Privacy")));
        tap(FORWARD);
        wait.until(visibilityOfElementLocated(text("Read in more than 300 languages")));
        tap(FORWARD);
        tap(text("Skip"));
        tap(text("Search"));
        dismissSuggestionAndWaitFor(SEARCH_CARD);
    }

    // Подсказка про виджет и итоги года появляются не на всех запусках.
    private WebElement dismissSuggestionAndWaitFor(By target) {
        return wait.until(driver -> {
            var buttons = driver.findElements(CLOSE);
            if (!buttons.isEmpty()) {
                buttons.get(0).click();
                return null;
            }
            return visibilityOfElementLocated(target).apply(driver);
        });
    }

    String emptyHistoryMessage() {
        return wait.until(visibilityOfElementLocated(AppiumBy.id("history_empty_title"))).getText();
    }

    void search(String query) {
        tap(SEARCH_CARD);
        wait.until(elementToBeClickable(FIELD)).sendKeys(query);
    }

    private WebElement result(String title) {
        By match = AppiumBy.androidUIAutomator(
                "new UiSelector().className(\"android.widget.TextView\").text(\"" + title + "\")");
        return wait.until(elementToBeClickable(match));
    }

    String openArticle(String title) {
        result(title).click();
        return dismissSuggestionAndWaitFor(ARTICLE).getText();
    }

    String resultMessage() {
        By message = By.xpath("//*[ends-with(@resource-id, ':id/fragment_search_results')]//android.widget.TextView");
        return wait.until(visibilityOfElementLocated(message)).getText();
    }

    void clearAfterResult(String title) {
        result(title);
        tap(AppiumBy.id("search_close_btn"));
        wait.until(visibilityOfElementLocated(AppiumBy.id("recent_searches_recycler")));
    }

    String fieldText() {
        return wait.until(visibilityOfElementLocated(FIELD)).getText();
    }

    String recentQuery() {
        By query = By.xpath("//*[ends-with(@resource-id, ':id/recent_searches_recycler')]//android.widget.TextView");
        return wait.until(visibilityOfElementLocated(query)).getText();
    }
}
