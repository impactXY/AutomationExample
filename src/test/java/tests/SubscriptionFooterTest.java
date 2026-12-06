package tests;

import base.BaseTest;
import flows.UserFlows;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;

public class SubscriptionFooterTest extends BaseTest {
    @Test
    public void subscribeFromFooter() {
        HomePage home = new HomePage(getDriver());
        Assert.assertTrue(home.isSubscriptionVisible(), "'Subscription' section not visible");

        home.subscribe(UserFlows.uniqueEmail());

        Assert.assertEquals(home.getSubscriptionMessage(),
                "You have been successfully subscribed!",
                "Wrong or missing subcription success message");
    }
}
