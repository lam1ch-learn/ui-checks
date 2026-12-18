package ru.lachin.ui.web;

import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.*;
import ru.lachin.ui.Config;

import static org.testng.Assert.*;

@Test(groups = "web")
public class CatalogTest {
    private ChromeDriver driver;
    private CatalogPage catalog;

    @BeforeClass
    public void startBrowser() {
        var options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments("--window-size=1440,1000");
        if (Boolean.parseBoolean(Config.get("headless"))) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
    }

    @BeforeMethod
    public void openCatalog() {
        catalog = CatalogPage.open(driver);
    }

    @Test
    public void firstPageListsTwentyDifferentBooks() {
        assertEquals(catalog.heading(), "All products");
        var titles = catalog.titles();
        assertEquals(titles.size(), 20);
        assertEquals(titles.stream().distinct().count(), 20L);
        assertTrue(titles.stream().noneMatch(String::isBlank));
    }

    @DataProvider
    public Object[][] categories() {
        return new Object[][] {
            {"Travel", 11, "It's Only the Himalayas"},
            {"Poetry", 19, "A Light in the Attic"}
        };
    }

    @Test(dataProvider = "categories")
    public void categoryShowsMatchingBooks(String name, int count, String expectedBook) {
        var section = catalog.category(name);
        assertEquals(section.heading(), name);
        assertEquals(section.total(), count);
        assertEquals(section.titles().size(), count);
        assertTrue(section.titles().contains(expectedBook), expectedBook);
    }

    @Test
    public void nextPageChangesBooksAndPreviousRestoresOrder() {
        var original = catalog.titles();
        var second = catalog.next();
        assertTrue(second.position().startsWith("Page 2 of "));
        assertTrue(java.util.Collections.disjoint(original, second.titles()));
        assertEquals(second.previous().titles(), original);
    }

    @Test
    public void detailsMatchFullTitleAndPriceFromCatalog() {
        var title = catalog.titles().get(0);
        var price = catalog.firstPrice();
        assertTrue(price.matches("£[0-9]+[.][0-9]{2}"), price);
        var book = catalog.openFirst();
        assertEquals(book.title(), title);
        assertEquals(book.price(), price);
    }

    @Test
    public void breadcrumbReturnsToBookCategory() {
        var travel = catalog.category("Travel");
        var titles = travel.titles();
        var back = travel.openFirst().backToCategory();
        assertEquals(back.heading(), "Travel");
        assertEquals(back.titles(), titles);
    }

    @AfterClass(alwaysRun = true)
    public void quit() {
        if (driver != null) driver.quit();
    }
}
