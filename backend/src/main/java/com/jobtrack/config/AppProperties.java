package com.jobtrack.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Cors cors = new Cors();
    private Storage storage = new Storage();
    private Mail mail = new Mail();
    private Security security = new Security();
    private Seed seed = new Seed();
    private Reminders reminders = new Reminders();

    @Getter
    @Setter
    public static class Jwt {
        private String secret;
        private long expirationMs = 86400000L;
    }

    @Getter
    @Setter
    public static class Cors {
        private List<String> allowedOrigins = new ArrayList<>(List.of("http://localhost:5173"));
    }

    @Getter
    @Setter
    public static class Storage {
        private String uploadDir = "./uploads/resumes";
    }

    @Getter
    @Setter
    public static class Mail {
        private boolean enabled = false;
        private String from = "noreply@jobtrack.local";
    }

    @Getter
    @Setter
    public static class Security {
        private boolean allowAdminRegistration = false;
        private String adminRegistrationCode = "";
        private boolean requireRecruiterApproval = true;
    }

    @Getter
    @Setter
    public static class Seed {
        private boolean enabled = false;
        private String adminEmail = "";
        private String adminPassword = "";
        private String demoPassword = "";
    }

    @Getter
    @Setter
    public static class Reminders {
        private boolean enabled = true;
        private String cron = "0 */15 * * * *";
    }
}
