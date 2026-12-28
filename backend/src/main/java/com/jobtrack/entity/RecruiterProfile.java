package com.jobtrack.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "recruiter_profiles", indexes = {
        @Index(name = "idx_recruiter_profiles_user", columnList = "user_id", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecruiterProfile extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Column(length = 120)
    private String designation;

    @Column(length = 120)
    private String department;

    @Column(name = "work_email", length = 160)
    private String workEmail;

    @Column(name = "linkedin_url", length = 255)
    private String linkedinUrl;
}
