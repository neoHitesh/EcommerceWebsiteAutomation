package com.nopcommerce.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;


public class ScreenshotUtil {

    private static final String SCREENSHOTS_DIR = System.getProperty("user.dir") + "/screenshots/";

   
    public static String capture(WebDriver driver, String testName) {
        new File(SCREENSHOTS_DIR).mkdirs();

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName = testName + "_" + timestamp + ".png";
        String filePath = SCREENSHOTS_DIR + fileName;

        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(src.toPath(), Paths.get(filePath));
        } catch (IOException e) {
            System.err.println("Screenshot capture failed: " + e.getMessage());
        }

        return filePath;
    }
}
