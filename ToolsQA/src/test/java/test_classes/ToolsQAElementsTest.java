package test_classes;

import org.example.base.BaseClass;
import org.example.page_object.ElementsPage;
import org.example.page_object.ToolQALoginPage;
import org.example.utilities.ReadConfig;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Random;

public class ToolsQAElementsTest extends BaseClass {
    ReadConfig config;
    String userName;
    String password;
    ToolQALoginPage loginPage;
    ElementsPage elementsPage;
    Random random;


    @BeforeClass
    public void setUp() {
        config = new ReadConfig();
        userName = config.getUserName();
        password = config.getPassword();
        setup();
        loginPage = new ToolQALoginPage(getDriver());
        loginPage.enterUsername(userName);
        loginPage.enterPassword(password);
        loginPage.clickLoginBtn();
        loginPage.waitUntilLoggedIn();
        random = new Random();

    }

    @Test
    public void textBoxTest() {
        System.out.println("test started ");
        elementsPage = new ElementsPage(getDriver());
        elementsPage.clickOnElements();
        elementsPage.clickOnTextBox();
        Assert.assertEquals(elementsPage.getTextBoxHeading(), "Text Box");
        String name = "Test user" + random.nextInt(100);
        String email = "Test_User-" + random.nextInt(100) + "@ymail.com";
        System.out.println(name + "  >>>>>  " + email);
        elementsPage.enterFullName(name);
        elementsPage.enterEmail(email);
        elementsPage.enterCurrentAddress("house-no #50- bangalore");
        elementsPage.enterPermanentAddress("house-no #50- bangalore-permanent ");
        elementsPage.clickOnSubmitButton();

        elementsPage.clickOnCheckBoxPage();
        Assert.assertEquals(elementsPage.getCheckBoxHeading(), "Check Box");
        elementsPage.selectCheckBox("React", "Home", "Documents", "WorkSpace");
        Assert.assertTrue(elementsPage.getCheckBoxResult().contains("react"), "React check box is not selected");

        //Radio button
        elementsPage.clickOnRadioButtonPage();
        Assert.assertEquals(elementsPage.getRadioButtonHeading(), "Radio Button");
        elementsPage.selectRadioButton("Impressive");
        Assert.assertEquals(elementsPage.getSelectedRadioButtonValue(), "Impressive");

    }


    @Test
    public void validateWebTableInsideElementPage() {
        System.out.println("2nd test started ");
        elementsPage = new ElementsPage(getDriver());
        List<String> input = List.of("John", "Millar", "John@gmail.com", "18", "18000", "QA");
        elementsPage.clickOnElements();
        elementsPage.clickOnWebTablePage();
        Assert.assertEquals(elementsPage.getWebTableHeading(), "Web Tables");
        elementsPage.addValuesToWebTable(input);

        // The form asks for email before age, but the table shows age before email
        List<String> row = elementsPage.getWebTableRow("John");
        Assert.assertEquals(row.subList(0, 6), List.of("John", "Millar", "18", "John@gmail.com", "18000", "QA"),
                "Web table values do not match expected values.");

    }

    @Test
    public void validateActionOperationOnButton() {
        //Double click and right click
        System.out.println("3rd test started ");
        elementsPage = new ElementsPage(getDriver());
        elementsPage.clickOnElements();
        elementsPage.clickOnButtonPage();
        Assert.assertEquals(elementsPage.getButtonPageHeading(), "Buttons");
        Assert.assertEquals(elementsPage.doubleClickAndGetMessage(), "You have done a double click");
        Assert.assertEquals(elementsPage.rightClickAndGetMessage(), "You have done a right click");
        Assert.assertEquals(elementsPage.clickAndGetMessage(), "You have done a dynamic click");

    }

    @Test
    public void validateLinksPage() {
        System.out.println("3rd test started ");
        elementsPage = new ElementsPage(getDriver());
        elementsPage.clickOnElements();
        elementsPage.clickOnLinksPage();
        Assert.assertEquals(elementsPage.getLinksHeading(), "Links");

        List<String> responses = elementsPage.clickApiLinksAndGetResponses();
        Assert.assertFalse(responses.isEmpty(), "No link response was shown");
        for (String response : responses) {
            Assert.assertTrue(response.contains("Link has responded with staus"), "Unexpected response: " + response);
        }

        // The Home link opens in a new tab //vvi
        Assert.assertEquals(elementsPage.openSimpleLinkAndGetUrl(), "https://demoqa.com/");
        Assert.assertEquals(getDriver().getCurrentUrl(), "https://demoqa.com/links");
    }


    @AfterClass(alwaysRun = true)
    public void cleanUp() {
        tearDown();
    }


}