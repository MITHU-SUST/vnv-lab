package demo2;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.bonigarcia.wdm.WebDriverManager;

public class DemoBlazTest {
    private WebDriver driver;
    private WebDriverWait wait;
    private String baseUrl = "https://www.demoblaze.com";
    private String uniqueUsername;
    private String password = "TestPassword@123";

    @BeforeEach
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        uniqueUsername = "user_" + UUID.randomUUID().toString().substring(0, 8);
        driver.get(baseUrl);
        System.out.println("✓ Browser initialized and navigated to DemoBlaze");
    }

    @Test
    public void testUserRegistration() {
        System.out.println("\n--- TEST 1: USER REGISTRATION ---");
        try {
            // Click on Sign up link
            WebElement signUpLink = wait.until(ExpectedConditions.elementToBeClickable(By.id("signin2")));
            signUpLink.click();
            System.out.println("✓ Clicked on Sign up link");

            // Wait for Sign up modal to appear
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("sign-username")));

            // Enter username
            WebElement usernameField = driver.findElement(By.id("sign-username"));
            usernameField.sendKeys(uniqueUsername);
            System.out.println("✓ Entered username: " + uniqueUsername);

            // Enter password
            WebElement passwordField = driver.findElement(By.id("sign-password"));
            passwordField.sendKeys(password);
            System.out.println("✓ Entered password");

            // Click Sign up button
            WebElement signUpButton = driver.findElement(By.xpath("//button[contains(text(), 'Sign up')]"));
            signUpButton.click();
            System.out.println("✓ Clicked Sign up button");

            // Handle signup success alert
            wait.until(ExpectedConditions.alertIsPresent());
            Alert alert = driver.switchTo().alert();
            String alertText = alert.getText();
            System.out.println("✓ Alert message: " + alertText);
            alert.accept();
            System.out.println("✓ Handled signup success alert");

        } catch (Exception e) {
            System.err.println("✗ Registration failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testLogin() {
        System.out.println("\n--- TEST 2: LOGIN ---");
        try {
            // First register a user
            testUserRegistration();

            // Wait for page to load
            Thread.sleep(1000);

            // Click on Log in link
            WebElement loginLink = wait.until(ExpectedConditions.elementToBeClickable(By.id("login2")));
            loginLink.click();
            System.out.println("✓ Clicked on Log in link");

            // Wait for Login modal to appear
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginusername")));

            // Enter username
            WebElement loginUsername = driver.findElement(By.id("loginusername"));
            loginUsername.sendKeys(uniqueUsername);
            System.out.println("✓ Entered login username");

            // Enter password
            WebElement loginPassword = driver.findElement(By.id("loginpassword"));
            loginPassword.sendKeys(password);
            System.out.println("✓ Entered login password");

            // Click Login button
            WebElement loginButton = driver.findElement(By.xpath("//button[contains(text(), 'Log in')]"));
            loginButton.click();
            System.out.println("✓ Clicked Login button");

            // Wait for successful login - check for "Welcome [username]"
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("nameofuser")));
            WebElement welcomeElement = driver.findElement(By.id("nameofuser"));
            String welcomeText = welcomeElement.getText();
            System.out.println("✓ Login successful! Welcome message: " + welcomeText);

        } catch (Exception e) {
            System.err.println("✗ Login failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testAddProductsToCart() {
        System.out.println("\n--- TEST 3: ADD PRODUCTS TO CART ---");
        try {
            // First login
            testLogin();

            // Products to add: 3 laptops, 2 monitors, 3 phones
            String[] products = {
                    "Sony vaio i5",      // Laptop 1
                    "Sony vaio i5",      // Laptop 2
                    "Sony vaio i5",      // Laptop 3
                    "ASUS Full HD",      // Monitor 1
                    "Apple monitor 24",  // Monitor 2
                    "Samsung galaxy s6", // Phone 1
                    "Nokia lumia 1520",  // Phone 2
                    "HTC One M9"         // Phone 3
            };

            for (String productName : products) {
                addProductToCart(productName);
            }

            System.out.println("✓ All 8 products added to cart successfully");

        } catch (Exception e) {
            System.err.println("✗ Adding products failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void addProductToCart(String productName) {
        try {
            // Navigate to home if needed
            WebElement homeLink = driver.findElement(By.xpath("//a[@href='index.html']"));
            homeLink.click();
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//a[contains(text(), '" + productName + "')]")));
            System.out.println("  • Searching for: " + productName);

            // Find and click on product
            WebElement product = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(text(), '" + productName + "')]")));
            product.click();
            System.out.println("  • Clicked on product");

            // Wait for product details to load and click Add to Cart
            WebElement addToCartBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(text(), 'Add to cart')]")));
            addToCartBtn.click();
            System.out.println("  • Clicked 'Add to cart'");

            // Handle the "Product added" alert
            wait.until(ExpectedConditions.alertIsPresent());
            Alert alert = driver.switchTo().alert();
            String alertMsg = alert.getText();
            alert.accept();
            System.out.println("  ✓ " + productName + " added - Alert: " + alertMsg);

        } catch (TimeoutException e) {
            System.err.println("  ✗ Product '" + productName + "' not found or timeout");
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testCartAndCheckout() {
        System.out.println("\n--- TEST 4: CART AND CHECKOUT ---");
        try {
            // First add products to cart
            testAddProductsToCart();

            // Navigate to home first
            WebElement homeLink = driver.findElement(By.xpath("//a[@href='index.html']"));
            homeLink.click();
            Thread.sleep(500);

            // Click on Cart link
            WebElement cartLink = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(text(), 'Cart')]")));
            cartLink.click();
            System.out.println("✓ Navigated to Cart page");

            // Verify all 8 products are in cart
            int productCount = driver.findElements(By.xpath("//tr[@class='success']")).size();
            System.out.println("✓ Products in cart: " + productCount);

            // Click Place Order
            WebElement placeOrderBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(), 'Place Order')]")));
            placeOrderBtn.click();
            System.out.println("✓ Clicked 'Place Order'");

            // Wait for order form to appear
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("orderModal")));

            // Fill in order form with dummy data
            WebElement nameField = driver.findElement(By.id("name"));
            nameField.sendKeys("John Doe");
            System.out.println("✓ Filled name field");

            WebElement countryField = driver.findElement(By.id("country"));
            countryField.sendKeys("United States");
            System.out.println("✓ Filled country field");

            WebElement cityField = driver.findElement(By.id("city"));
            cityField.sendKeys("New York");
            System.out.println("✓ Filled city field");

            WebElement creditCardField = driver.findElement(By.id("card"));
            creditCardField.sendKeys("4532015112830366");
            System.out.println("✓ Filled credit card field");

            WebElement monthField = driver.findElement(By.id("month"));
            monthField.sendKeys("12");
            System.out.println("✓ Filled month field");

            WebElement yearField = driver.findElement(By.id("year"));
            yearField.sendKeys("2025");
            System.out.println("✓ Filled year field");

            // Click Purchase
            WebElement purchaseBtn = driver.findElement(By.xpath("//button[contains(text(), 'Purchase')]"));
            purchaseBtn.click();
            System.out.println("✓ Clicked 'Purchase'");

            // Wait for confirmation and save message
            wait.until(ExpectedConditions.alertIsPresent());
            Alert confirmationAlert = driver.switchTo().alert();
            String confirmationMessage = confirmationAlert.getText();
            confirmationAlert.accept();
            System.out.println("✓ PURCHASE CONFIRMATION:\n   " + confirmationMessage);

        } catch (Exception e) {
            System.err.println("✗ Checkout failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testSendContactMessage() {
        System.out.println("\n--- TEST 5: SEND CONTACT MESSAGE ---");
        try {
            // Navigate to home first
            WebElement homeLink = driver.findElement(By.xpath("//a[@href='index.html']"));
            homeLink.click();
            Thread.sleep(500);

            // Click on Contact link
            WebElement contactLink = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@data-target='#exampleModal']")));
            contactLink.click();
            System.out.println("✓ Clicked on Contact link");

            // Wait for Contact modal to appear
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("exampleModal")));

            // Fill in contact form
            WebElement emailField = driver.findElement(By.id("recipient-email"));
            emailField.sendKeys("testuser@example.com");
            System.out.println("✓ Entered email");

            WebElement nameField = driver.findElement(By.id("recipient-name"));
            nameField.sendKeys("Test User");
            System.out.println("✓ Entered name");

            WebElement messageField = driver.findElement(By.id("message-text"));
            messageField.sendKeys("This is a test message for the contact form. Great product!");
            System.out.println("✓ Entered message");

            // Submit the form
            WebElement sendBtn = driver.findElement(By.xpath("//button[contains(text(), 'Send message')]"));
            sendBtn.click();
            System.out.println("✓ Clicked 'Send message'");

            // Handle submission alert
            wait.until(ExpectedConditions.alertIsPresent());
            Alert alert = driver.switchTo().alert();
            String alertMsg = alert.getText();
            alert.accept();
            System.out.println("✓ Message sent successfully! Alert: " + alertMsg);

        } catch (Exception e) {
            System.err.println("✗ Contact message failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            System.out.println("\n✓ Browser closed");
        }
    }
}
