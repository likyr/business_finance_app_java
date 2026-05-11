package by.bsuir.financeapp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

@ConfigurationProperties(prefix = "app.google.oauth2")
public class GoogleOAuthProperties {

    /**
     * Дефолт на случай пустого {@code GOOGLE_OAUTH2_CLIENT_ID} или устаревшего {@code application.yml} в classpath
     * (плейсхолдер вида {@code ${VAR:}} даёт пустую строку, если переменная не задана).
     */
    private static final String DEFAULT_WEB_CLIENT_ID =
            "941339000470-jog961npeblds54thornhpb1s0vtsnsm.apps.googleusercontent.com";

    /**
     * OAuth 2.0 Web client ID из Google Cloud Console (тот же, что на фронте в VITE_GOOGLE_CLIENT_ID).
     */
    private String clientId;

    public String getClientId() {
        return StringUtils.hasText(clientId) ? clientId.trim() : DEFAULT_WEB_CLIENT_ID;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }
}
