package com.example.fund.account.domain.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "feedback")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(nullable = false, length = 1024)
    private String content;

    @ElementCollection
    @CollectionTable(name = "feedback_image", joinColumns = @JoinColumn(name = "feedback_id"))
    @Column(name = "image_url", length = 512)
    private List<String> imageUrls;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(length = 32)
    private String status; // received / processing / resolved
}
