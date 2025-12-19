package com.clothingstore.newsletter.dto;

import com.clothingstore.newsletter.entity.Subscription;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class SubscriptionRequest {
    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String name;

    private Subscription.Frequency frequency = Subscription.Frequency.MONTHLY;

    public SubscriptionRequest() {}

    public SubscriptionRequest(String email, String name, Subscription.Frequency frequency) {
        this.email = email;
        this.name = name;
        this.frequency = frequency;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Subscription.Frequency getFrequency() { return frequency; }
    public void setFrequency(Subscription.Frequency frequency) { this.frequency = frequency; }
}