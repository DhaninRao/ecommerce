package com.clothingstore.newsletter.service;

import com.clothingstore.newsletter.dto.NewsletterRequest;
import com.clothingstore.newsletter.dto.SubscriptionRequest;
import com.clothingstore.newsletter.entity.Newsletter;
import com.clothingstore.newsletter.entity.Subscription;
import com.clothingstore.newsletter.repository.NewsletterRepository;
import com.clothingstore.newsletter.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NewsletterService {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private NewsletterRepository newsletterRepository;

    @Autowired
    private JavaMailSender mailSender;

    public String subscribe(SubscriptionRequest request) {
        if (subscriptionRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already subscribed!");
        }

        Subscription subscription = new Subscription(request.getEmail(), request.getName(), request.getFrequency());
        subscriptionRepository.save(subscription);
        return "Successfully subscribed to newsletter!";
    }

    public String unsubscribe(String email) {
        Subscription subscription = subscriptionRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));
        subscription.setActive(false);
        subscriptionRepository.save(subscription);
        return "Successfully unsubscribed from newsletter!";
    }

    public List<Subscription> getAllSubscriptions() {
        return subscriptionRepository.findAll();
    }

    public Newsletter createNewsletter(NewsletterRequest request) {
        Newsletter newsletter = new Newsletter(request.getTitle(), request.getContent());
        return newsletterRepository.save(newsletter);
    }

    public List<Newsletter> getAllNewsletters() {
        return newsletterRepository.findAll();
    }

    public void sendNewsletter(Long newsletterId) {
        Newsletter newsletter = newsletterRepository.findById(newsletterId)
                .orElseThrow(() -> new RuntimeException("Newsletter not found"));

        List<Subscription> activeSubscriptions = subscriptionRepository.findByActiveTrue();
        
        for (Subscription subscription : activeSubscriptions) {
            sendEmail(subscription.getEmail(), newsletter.getTitle(), newsletter.getContent());
        }

        newsletter.setSent(true);
        newsletter.setSentAt(LocalDateTime.now());
        newsletterRepository.save(newsletter);
    }

    @Scheduled(cron = "0 0 9 * * MON") // Every Monday at 9 AM
    public void sendWeeklyNewsletters() {
        List<Newsletter> unsentNewsletters = newsletterRepository.findBySentFalse();
        List<Subscription> weeklySubscriptions = subscriptionRepository
                .findByActiveTrueAndFrequency(Subscription.Frequency.WEEKLY);

        for (Newsletter newsletter : unsentNewsletters) {
            for (Subscription subscription : weeklySubscriptions) {
                sendEmail(subscription.getEmail(), newsletter.getTitle(), newsletter.getContent());
            }
        }
    }

    @Scheduled(cron = "0 0 9 1 * ?") // First day of every month at 9 AM
    public void sendMonthlyNewsletters() {
        List<Newsletter> unsentNewsletters = newsletterRepository.findBySentFalse();
        List<Subscription> monthlySubscriptions = subscriptionRepository
                .findByActiveTrueAndFrequency(Subscription.Frequency.MONTHLY);

        for (Newsletter newsletter : unsentNewsletters) {
            for (Subscription subscription : monthlySubscriptions) {
                sendEmail(subscription.getEmail(), newsletter.getTitle(), newsletter.getContent());
            }
        }
    }

    private void sendEmail(String to, String subject, String content) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            message.setFrom("cineshowtimeapp@gmail.com");
            mailSender.send(message);
            System.out.println("Email sent successfully to: " + to);
        } catch (Exception e) {
            System.err.println("Failed to send email to: " + to + " - Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}