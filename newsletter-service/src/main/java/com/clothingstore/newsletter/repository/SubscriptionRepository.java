package com.clothingstore.newsletter.repository;

import com.clothingstore.newsletter.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findByEmail(String email);
    List<Subscription> findByActiveTrue();
    List<Subscription> findByActiveTrueAndFrequency(Subscription.Frequency frequency);
    Boolean existsByEmail(String email);
}