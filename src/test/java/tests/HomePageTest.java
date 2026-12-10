package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;

public class HomePageTest extends BaseTest {

    @Test(groups = "smoke")
    public void homePageLoad() {
        HomePage home = new HomePage(getDriver()).open(BASE_URL);
        Assert.assertEquals(home.getTitle(), "Automation Exercise");
    }
}
