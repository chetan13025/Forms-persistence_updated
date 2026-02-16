package form_persistence;
import com.aventstack.extentreports.ExtentTest;
import java.io.ByteArrayInputStream;
import io.cucumber.java.en.When;
import reports.ExtentCucumberListener;
import ru.yandex.qatools.ashot.AShot;
import ru.yandex.qatools.ashot.Screenshot;
import ru.yandex.qatools.ashot.shooting.ShootingStrategies;
import utils.ConfigReader;
import utils.DriverManager;
//import utils.EmailReportSender;

// adjust as needed
import org.openqa.selenium.*;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import javax.imageio.ImageIO;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.Duration;
import java.util.Base64;

//public class VersionSteps {
//
//	@When("I open the Fusion_Persistence_Builder URL and capture version")
//	public void captureAndAttachScreenshotDirectly() {
//
//	    ExtentTest t = ExtentCucumberListener.getCurrentScenario();
//	    WebDriver driver = DriverManager.getDriver();

//	    try {
//	        String url = ConfigReader.getProperty("baseurl");
//	        t.info("🌐 Navigating to: " + url);
//
//	        driver.get(url);
//
//	        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
//
//	        // Locate version element
//	        WebElement versionEl = wait.until(
//	                ExpectedConditions.visibilityOfElementLocated(
//	                        By.xpath("(//pre[@class='version'])[1]")
//	                )
//	        );
//
//	        // Extract version text
//	        String versionText = versionEl.getText().trim();
//
//	        // Add version to Extent in BLACK (normal text)
//	        t.info("Version: " + versionText);
//
//	        // Scroll into view
//	        ((JavascriptExecutor) driver).executeScript(
//	                "arguments[0].scrollIntoView({behavior:'instant',block:'center'});",
//	                versionEl
//	        );
//
//	        Thread.sleep(600);
//
//	        // Take screenshot as base64
//	        TakesScreenshot ts = (TakesScreenshot) driver;
//	        String base64 = ts.getScreenshotAs(OutputType.BASE64);
//
//	        // Convert to BufferedImage
//	        byte[] decoded = Base64.getDecoder().decode(base64);
//	        BufferedImage img = ImageIO.read(new ByteArrayInputStream(decoded));
//
//	        // Element coordinates
//	        Point p = versionEl.getLocation();
//	        Dimension d = versionEl.getSize();
//
//	        // Draw rectangle
//	        Graphics2D g = img.createGraphics();
//	        g.setColor(Color.RED);
//	        g.setStroke(new BasicStroke(4));
//	        g.drawRect(p.getX(), p.getY(), d.getWidth(), d.getHeight());
//	        g.dispose();
//
//	        // Convert back to Base64
//	        ByteArrayOutputStream baos = new ByteArrayOutputStream();
//	        ImageIO.write(img, "png", baos);
//	        String highlightedBase64 = Base64.getEncoder().encodeToString(baos.toByteArray());
//
//	        // Attach to Extent
//	        t.addScreenCaptureFromBase64String(highlightedBase64, "Highlighted Version Screenshot");
//
//	        t.pass("✅ Version highlighted & captured successfully.");
//
//	    } catch (Exception e) {
//	        if (t != null)
//	            t.fail("❌ Failed to capture screenshot: " + e.getMessage());
//	        throw new RuntimeException(e);
//	    }
//	}
//}
//public class VersionSteps {
//
//    @When("I open the Fusion_Persistence_Builder URL and capture version")
//    public void captureAndAttachScreenshotDirectly() {
//        ExtentTest t = ExtentCucumberListener.getCurrentScenario();
//        WebDriver driver = DriverManager.getDriver();
//
//        String versionText = "";
//
//        try {
//            String url = ConfigReader.getProperty("baseurl");
//            if (t != null) t.info("🌐 Navigating to: " + url);
//
//            driver.get(url);
//
//            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
//
//            // wait for the version element
//            WebElement versionEl = wait.until(
//                    ExpectedConditions.visibilityOfElementLocated(By.xpath("(//pre[@class='version'])[1]"))
//            );
//
//            // extract version text
//            try {
//                versionText = versionEl.getText();
//                if (versionText == null) versionText = "";
//                versionText = versionText.trim();
//            } catch (Throwable ignored) {
//                versionText = "";
//            }
//
//            // Log version as plain black text in Extent
//            if (t != null) {
//                t.info("Version: " + (versionText.isEmpty() ? "<unknown>" : versionText));
//            }
//
//            // Best-effort: set Extent test title/name to include version
//            try {
//                if (t != null && versionText != null && !versionText.isEmpty()) {
//                    t.getModel().setName("Version: " + abbreviate(versionText, 120));
//                }
//            } catch (Throwable ignoreRename) {
//                // ignore if not supported by Extent version
//            }
//
//            // Bring element into viewport (center)
//            try {
//                ((JavascriptExecutor) driver).executeScript(
//                        "arguments[0].scrollIntoView({behavior:'instant', block:'center'});",
//                        versionEl
//                );
//                Thread.sleep(400);
//            } catch (InterruptedException ie) {
//                Thread.currentThread().interrupt();
//            } catch (Throwable ignored) {}
//
//            // capture screenshot as base64
//            String base64 = null;
//            try {
//                TakesScreenshot ts = (TakesScreenshot) driver;
//                base64 = ts.getScreenshotAs(OutputType.BASE64);
//            } catch (Throwable e) {
//                if (t != null) t.warning("⚠️ Screenshot capture failed: " + e.getMessage());
//            }
//
//            if (base64 != null && !base64.isEmpty()) {
//                try {
//                    byte[] decoded = Base64.getDecoder().decode(base64);
//                    BufferedImage img = ImageIO.read(new ByteArrayInputStream(decoded));
//                    if (img == null) throw new RuntimeException("BufferedImage is null after decoding screenshot.");
//
//                    // obtain element rect
//                    int ex = 0, ey = 0, ew = 1, eh = 1;
//                    try {
//                        org.openqa.selenium.Rectangle rect = versionEl.getRect();
//                        ex = rect.getX(); ey = rect.getY(); ew = rect.getWidth(); eh = rect.getHeight();
//                    } catch (Throwable tRect) {
//                        // fallback via JS boundingClientRect
//                        try {
//                            @SuppressWarnings("unchecked")
//                            java.util.Map<String, Object> m = (java.util.Map<String, Object>) ((JavascriptExecutor) driver)
//                                    .executeScript(
//                                            "var r = arguments[0].getBoundingClientRect(); " +
//                                                    "return {x: Math.round(r.left), y: Math.round(r.top), w: Math.round(r.width), h: Math.round(r.height)};",
//                                            versionEl
//                                    );
//                            if (m != null) {
//                                ex = m.get("x") == null ? 0 : ((Number) m.get("x")).intValue();
//                                ey = m.get("y") == null ? 0 : ((Number) m.get("y")).intValue();
//                                ew = m.get("w") == null ? 1 : ((Number) m.get("w")).intValue();
//                                eh = m.get("h") == null ? 1 : ((Number) m.get("h")).intValue();
//                            }
//                        } catch (Throwable ignored) {}
//                    }
//
//                    // clamp values
//                    ex = Math.max(0, Math.min(ex, img.getWidth() - 1));
//                    ey = Math.max(0, Math.min(ey, img.getHeight() - 1));
//                    ew = Math.max(1, Math.min(ew, img.getWidth() - ex));
//                    eh = Math.max(1, Math.min(eh, img.getHeight() - ey));
//
//                    // draw rectangle
//                    Graphics2D g = img.createGraphics();
//                    try {
//                        g.setColor(new Color(255, 0, 0, 200));
//                        g.setStroke(new BasicStroke(4));
//                        g.drawRect(ex, ey, ew - 1, eh - 1);
//                    } finally {
//                        g.dispose();
//                    }
//
//                    // encode back to base64 and attach
//                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
//                    ImageIO.write(img, "png", baos);
//                    String highlightedBase64 = Base64.getEncoder().encodeToString(baos.toByteArray());
//
//                    if (t != null) {
//                        try {
//                            t.addScreenCaptureFromBase64String(highlightedBase64, "Highlighted Version Screenshot");
//                        } catch (Throwable attachEx) {
//                            t.info("<a href='data:image/png;base64," + highlightedBase64 + "' target='_blank'>"
//                                    + "<img src='data:image/png;base64," + highlightedBase64
//                                    + "' style='max-width:90%;border:1px solid #ccc;border-radius:6px;cursor:pointer;'/>"
//                                    + "</a>");
//                        }
//                        t.pass("✅ Version captured and highlighted: " + (versionText.isEmpty() ? "<unknown>" : versionText));
//                        
//                    }
//
//                } catch (Throwable imgEx) {
//                    if (t != null) t.warning("⚠️ Failed to draw highlight or attach image: " + imgEx.getMessage());
//                }
//            } else {
//                if (t != null) t.warning("⚠️ Screenshot not available to highlight.");
//            }
//
//        } catch (TimeoutException te) {
//            if (t != null) t.fail("⏱ Timeout waiting for version element: " + te.getMessage());
//            throw te;
//        } catch (Exception e) {
//            if (t != null) t.fail("❌ Failed to capture version/screenshot: " + e.getMessage());
//            throw new RuntimeException(e);
//        }
//
//        // If you want to email the report now and include version, you can call:
//        // EmailReportSender.sendReportWithVersion("recipient@domain.com", "/path/to/report.html", versionText);
//        // (see the optional EmailReportSender update below)
//    }
//
//    private String abbreviate(String s, int max) {
//        if (s == null) return "";
//        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
//    }
//    
//}
public class VersionSteps {

	@When("I open the Fusion_Persistence_Builder URL and capture version")
    public void captureAndAttachScreenshotDirectly() {
        ExtentTest t = ExtentCucumberListener.getCurrentScenario();
        WebDriver driver = DriverManager.getDriver();

        String versionText = "";

        try {
            String url = ConfigReader.getProperty("baseurl");
            if (t != null) t.info("🌐 Navigating to: " + url);

            driver.get(url);

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            WebElement versionEl = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("(//pre[@class='version'])[1]"))
            );

            // extract version text
            versionText = versionEl.getText() == null ? "" : versionEl.getText().trim();
            if (t != null) t.info("Version: " + (versionText.isEmpty() ? "<unknown>" : versionText));

            // store for later (runner will pick this up)
            if (versionText != null && !versionText.isBlank()) {
                System.setProperty("detected.version", versionText);
            }

            // optional: rename extent test name (best-effort)
            try {
                if (t != null && !versionText.isEmpty()) {
                    t.getModel().setName("Version: " + abbreviate(versionText, 120));
                }
            } catch (Throwable ignored) {}

            // scroll element into view
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({behavior:'instant', block:'center'});",
                    versionEl
            );
            Thread.sleep(350);

            // take screenshot as base64
            TakesScreenshot ts = (TakesScreenshot) driver;
            String base64 = ts.getScreenshotAs(OutputType.BASE64);

            // decode -> BufferedImage
            byte[] decoded = Base64.getDecoder().decode(base64);
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(decoded));
            if (img == null) {
                if (t != null) t.warning("⚠️ Screenshot decode returned null image.");
                return;
            }

            // get element rect (preferred)
            int ex = 0, ey = 0, ew = 1, eh = 1;
            try {
                org.openqa.selenium.Rectangle rect = versionEl.getRect();
                ex = rect.getX();
                ey = rect.getY();
                ew = rect.getWidth();
                eh = rect.getHeight();
            } catch (Throwable rectEx) {
                // fallback to boundingClientRect via JS
                try {
                    @SuppressWarnings("unchecked")
                    java.util.Map<String, Object> m = (java.util.Map<String, Object>)
                            ((JavascriptExecutor) driver).executeScript(
                                    "var r = arguments[0].getBoundingClientRect();"
                                            + "return {x: Math.round(r.left), y: Math.round(r.top), w: Math.round(r.width), h: Math.round(r.height)};",
                                    versionEl
                            );
                    if (m != null) {
                        ex = ((Number) m.getOrDefault("x", 0)).intValue();
                        ey = ((Number) m.getOrDefault("y", 0)).intValue();
                        ew = ((Number) m.getOrDefault("w", 1)).intValue();
                        eh = ((Number) m.getOrDefault("h", 1)).intValue();
                    }
                } catch (Throwable ignored) {}
            }

            // clamp
            ex = Math.max(0, Math.min(ex, img.getWidth() - 1));
            ey = Math.max(0, Math.min(ey, img.getHeight() - 1));
            ew = Math.max(1, Math.min(ew, img.getWidth() - ex));
            eh = Math.max(1, Math.min(eh, img.getHeight() - ey));

            // draw rectangle
            Graphics2D g = img.createGraphics();
            try {
                g.setColor(new Color(255, 0, 0, 200));
                g.setStroke(new BasicStroke(4));
                g.drawRect(ex, ey, ew - 1, eh - 1);
            } finally {
                g.dispose();
            }

            // encode and attach
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "png", baos);
            String highlightedBase64 = Base64.getEncoder().encodeToString(baos.toByteArray());

            if (t != null) {
                t.addScreenCaptureFromBase64String(highlightedBase64, "Highlighted Version Screenshot");
                t.pass("✅ Version highlighted & captured successfully.");
            }

        } catch (TimeoutException te) {
            if (t != null) t.fail("⏱ Timeout waiting for version element: " + te.getMessage());
            throw te;
        } catch (Exception e) {
            if (t != null) t.fail("❌ Failed capturing version: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private String abbreviate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
    
    

}
