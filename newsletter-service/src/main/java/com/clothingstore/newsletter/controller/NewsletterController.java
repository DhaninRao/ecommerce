package com.clothingstore.newsletter.controller;

import com.clothingstore.newsletter.dto.NewsletterRequest;
import com.clothingstore.newsletter.dto.SubscriptionRequest;
import com.clothingstore.newsletter.entity.Newsletter;
import com.clothingstore.newsletter.entity.Subscription;
import com.clothingstore.newsletter.service.NewsletterService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/api/newsletter")
@CrossOrigin(origins = "*", maxAge = 3600)
public class NewsletterController {

    @Autowired
    private NewsletterService newsletterService;

    @PostMapping("/subscribe")
    public ResponseEntity<String> subscribe(@Valid @RequestBody SubscriptionRequest request) {
        try {
            String message = newsletterService.subscribe(request);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/unsubscribe")
    public ResponseEntity<String> unsubscribe(@RequestParam String email) {
        try {
            String message = newsletterService.unsubscribe(email);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Admin endpoints
    @GetMapping("/admin/subscriptions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Subscription>> getAllSubscriptions() {
        return ResponseEntity.ok(newsletterService.getAllSubscriptions());
    }

    @PostMapping("/admin/newsletters")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Newsletter> createNewsletter(@Valid @RequestBody NewsletterRequest request) {
        Newsletter newsletter = newsletterService.createNewsletter(request);
        return ResponseEntity.ok(newsletter);
    }

    @GetMapping("/admin/newsletters")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Newsletter>> getAllNewsletters() {
        return ResponseEntity.ok(newsletterService.getAllNewsletters());
    }

    @PostMapping("/admin/newsletters/{id}/send")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> sendNewsletter(@PathVariable Long id) {
        try {
            newsletterService.sendNewsletter(id);
            return ResponseEntity.ok("Newsletter sent successfully!");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}