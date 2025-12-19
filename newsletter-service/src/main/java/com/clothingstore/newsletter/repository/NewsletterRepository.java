package com.clothingstore.newsletter.repository;

import com.clothingstore.newsletter.entity.Newsletter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NewsletterRepository extends JpaRepository<Newsletter, Long> {
    List<Newsletter> findBySentFalse();
    List<Newsletter> findBySentTrueOrderByCreatedAtDesc();
}