package hansa.tests;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;

import org.openqa.selenium.Pdf;
import org.openqa.selenium.PrintsPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.print.PrintOptions;

final class ResumeFile {

    private ResumeFile() {
    }

    static File pdf(WebDriver driver, String template, String name, String email, String phone) throws IOException {
        String body;
        try (InputStream in = ResumeFile.class.getResourceAsStream("/testdata/" + template)) {
            body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        String header = name + "\nEmail: " + email + "\nPhone: +91 " + phone + "\n";
        File page = File.createTempFile("resume", ".html");
        Files.writeString(page.toPath(), "<meta charset=\"utf-8\"><pre style=\"font:13px Arial;white-space:pre-wrap\">"
                + body.replaceFirst("^.*\\R", header) + "</pre>");

        String application = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB);
        driver.get(page.toURI().toString());
        Pdf pdf = ((PrintsPage) driver).print(new PrintOptions());
        driver.close();
        driver.switchTo().window(application);

        File resume = File.createTempFile("resume", ".pdf");
        Files.write(resume.toPath(), Base64.getDecoder().decode(pdf.getContent()));
        return resume;
    }
}
