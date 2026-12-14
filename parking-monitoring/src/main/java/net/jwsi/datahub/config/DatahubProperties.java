package net.jwsi.datahub.config;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "datahub")
public class DatahubProperties {
    private String systemUserId = "SYSTEM";

    private String operatorId = "operator01";

    private Risk risk = new Risk();
    private Datamart datamart = new Datamart();
    private MapConfig map = new MapConfig();
    private Auth auth = new Auth();

    @Getter
    @Setter
    public static class Auth {
        private boolean enabled = false;
        private String registrationId = "dhub2";
        private String issuerUri;
        private String clientId;
        private String clientSecret;
        private String redirectUri = "{baseUrl}/monitoring";
        private String postLogoutRedirectUri = "{baseUrl}/login";
        private String browserHosts;
        private Duration maxLoginTime = Duration.ofHours(3);
        private Duration clockSkew = Duration.ofMinutes(30);
        private String apiUri;
        private String apiAudience = "dhub2-manager";
        private List<String> scopes = List.of("openid", "profile", "email", "dhub2-manager:read",
                "dhub2-manager:write", "dhub2-manager:admin");
        private List<String> allowedGroups = List.of();
        private List<String> adminGroups = List.of();
    }

    @Getter
    @Setter
    public static class MapConfig {
        private String vworldKey = "";
        private String vworldLayer = "Base";
        private double centerLat = 33.4868;
        private double centerLng = 126.4761;
        private int zoom = 16;
    }

    @Getter
    @Setter
    public static class Risk {
        private String incidentMinGrade = "02";
        private int chargerStatusMaxAgeMin = 10;
        private int delayDegradeSec = 60;
        private int repeatWindowSec = 300;
        private int incidentHoldMin = 30;
        private int autoCloseMin = 30;
        private boolean noResponseEnabled = true;
        private int noResponseMin = 10;
        private List<String> noResponseDeviceTypes = List.of("04");
    }

    @Getter
    @Setter
    public static class Datamart {
        private boolean enabled = false;
        private String url;
        private String username;
        private String password;
        private String chargerQuery;
        private long chargerIntervalMs = 300000;
        private String chargerInfoQuery;
        private long chargerInfoIntervalMs = 3600000;
        private String parkingFacilityQuery;
        private String parkingOperationQuery;
        private String parkingRealtimeQuery;
        private String videoEventQuery;
        private String soundEventQuery;
        private String co2EventQuery;
        private String snapshotQuery;
        private long eventIntervalMs = 10000;
        private int eventLookbackMin = 60;
        private int eventOverlapSec = 60;
        private String incidentInsert;
        private String incidentExists;
        private int incidentRecoverHours = 24;
    }
}
