package test_classes;

import org.example.base.BaseClass;
import org.example.page_object.ToolQALoginPage;
import org.example.page_object.WidgetsPage;
import org.example.utilities.ReadConfig;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ToolsQAWidgetsMenuTest extends BaseClass {
    ReadConfig config;
    String userName;
    String password;
    ToolQALoginPage loginPage;
    WidgetsPage widgetsPage;


    @BeforeClass
    public void setUpMenuClass() {
        config = new ReadConfig();
        userName = config.getUserName();
        password = config.getPassword();
        setup();
        loginPage = new ToolQALoginPage(getDriver());
        loginPage.enterUsername(userName);
        loginPage.enterPassword(password);
        loginPage.clickLoginBtn();
        loginPage.waitUntilLoggedIn();
    }

    @Test
    public void testMenu() {
        System.out.println("menu Started-----");
        widgetsPage = new WidgetsPage(getDriver());
        widgetsPage.clickOnWidgetsSection();
        widgetsPage.clickOnMenu();
        Assert.assertEquals(widgetsPage.getMenuHeading(), "Menu");
    }

    @Test(dependsOnMethods = "testMenu")
    public void testAllMenuitems() {
        Map<String, List<List<String>>> menuItems = widgetsPage.printAllMenuItemsList();

        Assert.assertEquals(new ArrayList<>(menuItems.keySet()),
                List.of("Main Item 1", "Main Item 2", "Main Item 3"));

        Assert.assertTrue(menuItems.get("Main Item 1").isEmpty(), "Main Item 1 should have no sub items");
        Assert.assertTrue(menuItems.get("Main Item 3").isEmpty(), "Main Item 3 should have no sub items");

        List<List<String>> mainItem2 = menuItems.get("Main Item 2");
        Assert.assertEquals(mainItem2.size(), 2, "Main Item 2 should have sub and sub-sub levels");
        Assert.assertEquals(mainItem2.get(0).size(), 3, "Sub items under Main Item 2");
        Assert.assertEquals(mainItem2.get(1), List.of("Sub Sub Item 1", "Sub Sub Item 2"));
    }

    @Test(dependsOnMethods = "testMenu")
    public void testHoverMenuItems() {
        // Before hovering, Main Item 2's sub menu is hidden.
        Assert.assertFalse(widgetsPage.isSubMenuVisible("Main Item 2"),
                "Sub menu should be hidden before hovering");

        // Hover Main Item 2 -> level 2 becomes visible.
        List<String> subItems = widgetsPage.hoverOverMenuItemAndGetSubItems("Main Item 2");
        Assert.assertEquals(subItems, List.of("Sub Item", "Sub Item", "SUB SUB LIST »"));

        // Hover SUB SUB LIST » (inside Main Item 2's sub menu) -> level 3 becomes visible.
        List<String> subSubItems = widgetsPage.hoverOverMenuItemAndGetSubItems("SUB SUB LIST »");
        Assert.assertEquals(subSubItems, List.of("Sub Sub Item 1", "Sub Sub Item 2"));
    }

    @AfterClass(alwaysRun = true)
    public void cleanUp() {
        tearDown();
    }
}
