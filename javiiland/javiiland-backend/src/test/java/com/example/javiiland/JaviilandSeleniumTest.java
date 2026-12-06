package com.example.javiiland;

import java.time.Duration;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class JaviilandSeleniumTest {

    private static final String BASE_URL = "http://localhost:4173";
    private static final String PASSWORD = "QaSel2026!";

    private static WebDriver driver;
    private static WebDriverWait wait;
    private static String username;

    @BeforeAll
    static void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        username = "qa_sel_" + System.currentTimeMillis();
    }

    @AfterAll
    static void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @Order(1)
    void cf03RegistroValido() throws InterruptedException {
        driver.get(BASE_URL + "/registro");
        driver.findElement(By.cssSelector("input[name='fullName']")).sendKeys("QA Selenium");
        driver.findElement(By.cssSelector("input[name='username']")).sendKeys(username);
        driver.findElement(By.cssSelector("input[name='email']"))
                .sendKeys(username + "@example.com");
        driver.findElement(By.cssSelector("input[name='password']")).sendKeys(PASSWORD);
        driver.findElement(By.cssSelector("input[name='confirmPassword']")).sendKeys(PASSWORD);

        pauseForScreenshot();
        driver.findElement(By.cssSelector("form.form button[type='submit']")).click();

        wait.until(ExpectedConditions.urlToBe(BASE_URL + "/"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("span.nav__user")));
        pauseForScreenshot();

        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(".nav__auth button.btn--ghost"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".nav__auth a[href='/ingresar']")));
        pauseForScreenshot();
    }

    @Test
    @Order(2)
    void cf02LoginInvalido() throws InterruptedException {
        driver.get(BASE_URL + "/ingresar");
        driver.findElement(By.cssSelector("input[name='username']")).sendKeys(username);
        driver.findElement(By.cssSelector("input[name='password']")).sendKeys("clave-incorrecta");

        pauseForScreenshot();
        driver.findElement(By.cssSelector("form.form button[type='submit']")).click();

        WebElement error = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("p.form-error")));
        assertFalse(error.getText().isBlank(), "El mensaje de error debe contener texto");
        pauseForScreenshot();
    }

    @Test
    @Order(3)
    void cf01LoginValido() throws InterruptedException {
        driver.get(BASE_URL + "/ingresar");
        driver.findElement(By.cssSelector("input[name='username']")).sendKeys(username);
        driver.findElement(By.cssSelector("input[name='password']")).sendKeys(PASSWORD);

        pauseForScreenshot();
        driver.findElement(By.cssSelector("form.form button[type='submit']")).click();

        wait.until(ExpectedConditions.urlToBe(BASE_URL + "/"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("span.nav__user")));
        Object token = ((JavascriptExecutor) driver)
                .executeScript("return window.localStorage.getItem('javiiland_token');");
        assertNotNull(token, "Debe guardarse javiiland_token en localStorage");
        assertFalse(token.toString().isBlank(), "javiiland_token no debe estar vacío");
        pauseForScreenshot();
    }

    @Test
    @Order(4)
    void cf05CrearReservaE2E() throws InterruptedException {
        driver.get(BASE_URL + "/reservar");
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector(".calendario__grid--loading")));

        WebElement firstAvailableDay = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button.calendario__day--free:not([disabled])")));
        firstAvailableDay.click();

        driver.findElement(By.cssSelector(
                "form.card input[placeholder='Cumpleaños de Camila']"))
                .sendKeys("Evento QA Selenium " + username);
        driver.findElement(By.cssSelector("form.card textarea"))
                .sendKeys("Reserva creada durante la prueba E2E.");

        pauseForScreenshot();
        driver.findElement(By.cssSelector("form.card button[type='submit']")).click();

        WebElement success = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("p.form-success")));
        assertFalse(success.getText().isBlank(), "Debe mostrarse la confirmación de reserva");
        pauseForScreenshot();

        wait.until(ExpectedConditions.urlToBe(BASE_URL + "/mis-reservas"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("article.reserva-card")));
        pauseForScreenshot();
    }

    private static void pauseForScreenshot() throws InterruptedException {
        Thread.sleep(1500);
    }
}
