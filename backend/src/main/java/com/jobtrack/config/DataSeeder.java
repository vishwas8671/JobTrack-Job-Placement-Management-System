package com.jobtrack.config;

import com.jobtrack.entity.*;
import com.jobtrack.entity.enums.*;
import com.jobtrack.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final AppProperties appProperties;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final NotificationRepository notificationRepository;
    private final JobReportRepository jobReportRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (!appProperties.getSeed().isEnabled()) {
            return;
        }
        String adminEmail = appProperties.getSeed().getAdminEmail();
        String adminPassword = appProperties.getSeed().getAdminPassword();
        String demoPassword = appProperties.getSeed().getDemoPassword();

        if (isBlank(adminEmail) || isBlank(adminPassword) || isBlank(demoPassword)) {
            log.warn("SEED_DEMO_DATA is true, but SEED_ADMIN_EMAIL / SEED_ADMIN_PASSWORD / SEED_DEMO_PASSWORD are missing. Skipping seed.");
            return;
        }
        if (userRepository.count() > 0) {
            log.info("Database already contains users; skipping demo seed.");
            return;
        }

        // Admin
        User admin = userRepository.save(User.builder()
                .fullName("Dr. Ananya Sharma")
                .email(adminEmail.trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(adminPassword))
                .role(Role.ADMIN)
                .status(AccountStatus.ACTIVE)
                .phone("+91 9876543210")
                .build());

        // Companies
        Company apex = companyRepository.save(Company.builder()
                .name("Apex Cloud Systems")
                .industry("Cloud & SaaS")
                .website("https://apexcloud.example.com")
                .headquarters("Bengaluru, India")
                .companySize("1000-5000")
                .description("Enterprise cloud infrastructure and developer productivity platform.")
                .build());

        Company finedge = companyRepository.save(Company.builder()
                .name("FinEdge Technologies")
                .industry("FinTech")
                .website("https://finedge.example.com")
                .headquarters("Mumbai, India")
                .companySize("500-1000")
                .description("Modern digital banking and real-time payments platform.")
                .build());

        Company veritas = companyRepository.save(Company.builder()
                .name("Veritas AI Labs")
                .industry("Artificial Intelligence")
                .website("https://veritasai.example.com")
                .headquarters("Hyderabad, India")
                .companySize("200-500")
                .description("Applied machine learning and enterprise analytics solutions.")
                .build());

        // Recruiters
        User rec1User = userRepository.save(User.builder()
                .fullName("Rohan Verma")
                .email("rohan.recruiter@jobtrack.local")
                .passwordHash(passwordEncoder.encode(demoPassword))
                .role(Role.RECRUITER)
                .status(AccountStatus.ACTIVE)
                .phone("+91 9811122233")
                .build());
        RecruiterProfile rec1 = recruiterProfileRepository.save(RecruiterProfile.builder()
                .user(rec1User)
                .company(apex)
                .designation("Lead Technical Recruiter")
                .department("Engineering Hiring")
                .workEmail("rohan.recruiter@jobtrack.local")
                .build());

        User rec2User = userRepository.save(User.builder()
                .fullName("Meera Nair")
                .email("meera.recruiter@jobtrack.local")
                .passwordHash(passwordEncoder.encode(demoPassword))
                .role(Role.RECRUITER)
                .status(AccountStatus.ACTIVE)
                .phone("+91 9822233344")
                .build());
        RecruiterProfile rec2 = recruiterProfileRepository.save(RecruiterProfile.builder()
                .user(rec2User)
                .company(finedge)
                .designation("Campus Hiring Manager")
                .department("University Relations")
                .workEmail("meera.recruiter@jobtrack.local")
                .build());

        User pendingRecUser = userRepository.save(User.builder()
                .fullName("Karan Malhotra")
                .email("karan.pending@jobtrack.local")
                .passwordHash(passwordEncoder.encode(demoPassword))
                .role(Role.RECRUITER)
                .status(AccountStatus.PENDING_APPROVAL)
                .phone("+91 9833344455")
                .build());
        recruiterProfileRepository.save(RecruiterProfile.builder()
                .user(pendingRecUser)
                .company(veritas)
                .designation("Talent Acquisition Partner")
                .department("AI Engineering")
                .workEmail("karan.pending@jobtrack.local")
                .build());

        // Students
        User stu1User = userRepository.save(User.builder()
                .fullName("Aarav Patel")
                .email("aarav.student@jobtrack.local")
                .passwordHash(passwordEncoder.encode(demoPassword))
                .role(Role.STUDENT)
                .status(AccountStatus.ACTIVE)
                .phone("+91 9900112233")
                .build());
        StudentProfile stu1 = studentProfileRepository.save(StudentProfile.builder()
                .user(stu1User)
                .rollNumber("CS2023001")
                .college("National Institute of Technology")
                .degree("B.Tech")
                .branch("Computer Science")
                .graduationYear(2027)
                .cgpa(new BigDecimal("8.75"))
                .location("Bengaluru")
                .bio("Final-year CS student passionate about distributed systems, Java, Spring Boot, and React.")
                .skills(Set.of("Java", "Spring Boot", "React", "MySQL", "Docker", "REST APIs"))
                .build());

        User stu2User = userRepository.save(User.builder()
                .fullName("Priya Deshmukh")
                .email("priya.student@jobtrack.local")
                .passwordHash(passwordEncoder.encode(demoPassword))
                .role(Role.STUDENT)
                .status(AccountStatus.ACTIVE)
                .phone("+91 9900445566")
                .build());
        StudentProfile stu2 = studentProfileRepository.save(StudentProfile.builder()
                .user(stu2User)
                .rollNumber("IT2023018")
                .college("National Institute of Technology")
                .degree("B.Tech")
                .branch("Information Technology")
                .graduationYear(2027)
                .cgpa(new BigDecimal("9.10"))
                .location("Pune")
                .bio("Full-stack engineer focused on cloud-native apps, data engineering, and UI/UX.")
                .skills(Set.of("Python", "React", "SQL", "Java", "AWS", "TypeScript"))
                .build());

        // Jobs
        Job job1 = jobRepository.save(Job.builder()
                .recruiter(rec1)
                .company(apex)
                .title("Software Development Engineer - Backend (Java)")
                .description("Join Apex Cloud Systems to design and scale high-throughput microservices built with Java 21, Spring Boot, MySQL, and Kubernetes. You will collaborate with senior architects on API reliability, performance tuning, and automated testing.")
                .location("Bengaluru")
                .employmentType("FULL_TIME")
                .workMode("HYBRID")
                .salaryCtc("14 - 18 LPA")
                .minSalaryLpa(new BigDecimal("14.0"))
                .maxSalaryLpa(new BigDecimal("18.0"))
                .eligibilityCriteria("B.Tech / M.Tech in CS, IT, or ECE with minimum 7.0 CGPA and no active backlogs.")
                .minCgpa(new BigDecimal("7.0"))
                .openings(6)
                .applicationDeadline(LocalDate.now().plusDays(30))
                .status(JobStatus.ACTIVE)
                .requiredSkills(Set.of("Java", "Spring Boot", "MySQL", "REST APIs", "Git"))
                .build());

        Job job2 = jobRepository.save(Job.builder()
                .recruiter(rec1)
                .company(apex)
                .title("Frontend Engineer Intern (React)")
                .description("Work alongside our design and platform teams to build responsive SaaS dashboards using React, Vite, and Tailwind CSS. Strong understanding of JavaScript ES6+, state management, and REST API integration required.")
                .location("Remote")
                .employmentType("INTERNSHIP")
                .workMode("REMOTE")
                .salaryCtc("45,000 / month")
                .minSalaryLpa(new BigDecimal("5.4"))
                .maxSalaryLpa(new BigDecimal("6.0"))
                .eligibilityCriteria("Pre-final or final year undergraduate students with portfolio projects.")
                .minCgpa(new BigDecimal("6.5"))
                .openings(4)
                .applicationDeadline(LocalDate.now().plusDays(21))
                .status(JobStatus.ACTIVE)
                .requiredSkills(Set.of("React", "JavaScript", "Tailwind CSS", "REST APIs"))
                .build());

        Job job3 = jobRepository.save(Job.builder()
                .recruiter(rec2)
                .company(finedge)
                .title("Full Stack Developer - FinTech Platform")
                .description("Build secure, low-latency payment workflows and merchant analytics portals at FinEdge. Hands-on experience with Java, Spring Security, SQL databases, and modern React frontends is highly valued.")
                .location("Mumbai")
                .employmentType("FULL_TIME")
                .workMode("HYBRID")
                .salaryCtc("12 - 16 LPA")
                .minSalaryLpa(new BigDecimal("12.0"))
                .maxSalaryLpa(new BigDecimal("16.0"))
                .eligibilityCriteria("B.Tech CS/IT/ECE 2027 batch, minimum 7.5 CGPA.")
                .minCgpa(new BigDecimal("7.5"))
                .openings(5)
                .applicationDeadline(LocalDate.now().plusDays(25))
                .status(JobStatus.ACTIVE)
                .requiredSkills(Set.of("Java", "Spring Security", "React", "SQL"))
                .build());

        Job job4 = jobRepository.save(Job.builder()
                .recruiter(rec2)
                .company(finedge)
                .title("Data & Risk Analyst")
                .description("Analyze transaction trends, build anomaly detection dashboards, and support product decisions with SQL and Python modeling.")
                .location("Pune")
                .employmentType("FULL_TIME")
                .workMode("ONSITE")
                .salaryCtc("9 - 12 LPA")
                .minSalaryLpa(new BigDecimal("9.0"))
                .maxSalaryLpa(new BigDecimal("12.0"))
                .eligibilityCriteria("Open to CS, IT, Data Science, and Math graduates with 7.0+ CGPA.")
                .minCgpa(new BigDecimal("7.0"))
                .openings(3)
                .applicationDeadline(LocalDate.now().plusDays(18))
                .status(JobStatus.ACTIVE)
                .requiredSkills(Set.of("Python", "SQL", "Analytics", "Excel"))
                .build());

        // Applications
        Application app1 = applicationRepository.save(Application.builder()
                .job(job1)
                .student(stu1)
                .status(ApplicationStatus.SHORTLISTED)
                .coverLetter("I have built multiple Spring Boot microservices and love optimizing backend performance.")
                .recruiterNotes("Strong Java fundamentals. Proceed to technical round.")
                .build());

        Application app2 = applicationRepository.save(Application.builder()
                .job(job3)
                .student(stu1)
                .status(ApplicationStatus.UNDER_REVIEW)
                .coverLetter("Excited to contribute to FinEdge's secure payments architecture.")
                .build());

        applicationRepository.save(Application.builder()
                .job(job1)
                .student(stu2)
                .status(ApplicationStatus.SELECTED)
                .coverLetter("Looking forward to joining Apex Cloud Systems as a backend engineer.")
                .recruiterNotes("Excellent system design interview.")
                .build());

        applicationRepository.save(Application.builder()
                .job(job4)
                .student(stu2)
                .status(ApplicationStatus.APPLIED)
                .coverLetter("Strong background in Python and SQL analytics projects.")
                .build());

        // Interview
        interviewRepository.save(Interview.builder()
                .application(app1)
                .title("Technical Round 1 - Java & System Design")
                .scheduledAt(LocalDateTime.now().plusDays(2).withHour(11).withMinute(0).withSecond(0).withNano(0))
                .durationMinutes(60)
                .mode(InterviewMode.ONLINE)
                .meetingLink("https://meet.google.com/abc-defg-hij")
                .instructions("Keep your IDE ready for a live coding session covering Java collections, REST API design, and SQL queries.")
                .status(InterviewStatus.SCHEDULED)
                .build());

        // Sample report for admin review
        jobReportRepository.save(JobReport.builder()
                .job(job4)
                .reporter(stu1User)
                .reason("Compensation details unclear")
                .details("Could the recruiter clarify the fixed vs variable CTC split?")
                .status(ReportStatus.OPEN)
                .build());

        // Welcome notifications
        notificationRepository.save(Notification.builder()
                .user(stu1User)
                .type(NotificationType.INTERVIEW_SCHEDULED)
                .title("Interview Scheduled: Technical Round 1")
                .message("Your interview for Software Development Engineer - Backend (Java) at Apex Cloud Systems is scheduled.")
                .relatedEntityType("APPLICATION")
                .relatedEntityId(app1.getId())
                .build());

        notificationRepository.save(Notification.builder()
                .user(admin)
                .type(NotificationType.ACCOUNT_STATUS_CHANGED)
                .title("Pending Recruiter Approval")
                .message("Karan Malhotra (Veritas AI Labs) is waiting for recruiter account approval.")
                .relatedEntityType("USER")
                .relatedEntityId(pendingRecUser.getId())
                .build());

        log.info("Demo seed completed successfully (admin, 3 recruiters, 2 students, 4 jobs, 4 applications, 1 interview).");
    }

    private boolean isBlank(String val) {
        return val == null || val.isBlank();
    }
}
