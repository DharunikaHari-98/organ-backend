package com.examly.springapp.controller;

import com.examly.springapp.notify.EmailClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestMailController {

    private final EmailClient email;

    public TestMailController(EmailClient email) {
        this.email = email;
    }

    // Example: GET http://localhost:8080/api/test-mail?to=you@example.com
    @GetMapping("/api/test-mail")
    public String test(@RequestParam("to") String to) throws Exception {
        String html = """
            <h2>ODMS Mail Test</h2>
            <p>Hello, this is a <b>test email</b> from the Organ Donation Management System.</p>
            """;
        email.send(to, "ODMS mail test", html);
        return "sent to " + to;
    }
}
