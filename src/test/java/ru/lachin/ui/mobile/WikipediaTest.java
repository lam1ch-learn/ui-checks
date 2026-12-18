package ru.lachin.ui.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.annotations.*;
import ru.lachin.ui.Config;

import java.net.MalformedURLException;
import java.net.URI;

import static org.testng.Assert.assertEquals;

@Test(groups = "mobile")
public class WikipediaTest {
    private AndroidDriver driver;
    private WikipediaPage wiki;

    @BeforeMethod
    public void startWikipedia() throws MalformedURLException {
        String udid = Config.get("android.udid");
        if (!udid.matches("emulator-[0-9]+")) {
            throw new IllegalArgumentException("Для сброса данных Wikipedia нужен тестовый эмулятор");
        }
        var options = new UiAutomator2Options()
                .setUdid(udid)
                .setAppPackage(Config.get("android.package"))
                .setAppActivity(Config.get("android.activity"))
                .setAppWaitActivity(Config.get("android.package") + ".*")
                .setNoReset(false)
                .setAutoGrantPermissions(true);
        driver = new AndroidDriver(URI.create(Config.get("appium.url")).toURL(), options);
        wiki = new WikipediaPage(driver);
        wiki.openSearchTab();
    }

    @Test
    public void newUserHasNoReadingHistory() {
        assertEquals(wiki.emptyHistoryMessage(), "No recently viewed articles");
    }

    @Test
    public void searchOpensMatchingArticle() {
        wiki.search("Saturn");
        assertEquals(wiki.openArticle("Saturn"), "Saturn");
    }

    @Test
    public void unknownQueryShowsNoResults() {
        wiki.search("qxzvqzxzzqvqx");
        assertEquals(wiki.resultMessage(), "No results");
    }

    @Test
    public void clearingFieldKeepsQueryInRecentSearches() {
        wiki.search("Saturn");
        wiki.clearAfterResult("Saturn");
        assertEquals(wiki.fieldText(), "Search Wikipedia");
        assertEquals(wiki.recentQuery(), "Saturn");
    }

    @AfterMethod(alwaysRun = true)
    public void quit() {
        if (driver != null) driver.quit();
    }
}
