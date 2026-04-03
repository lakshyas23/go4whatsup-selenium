package com.go4whatsup.utils;

import com.go4whatsup.config.ConfigReader;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.auth.oauth2.TokenResponse;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.GmailScopes;
import com.google.api.services.gmail.model.ListMessagesResponse;
import com.google.api.services.gmail.model.Message;
import com.google.api.services.gmail.model.MessagePart;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * GmailOTPHelper — uses GoogleCredential (older but stable API)
 * which works reliably with client_id + client_secret + refresh_token.
 *
 * Credentials loaded from config.properties — no file needed.
 */
public class GmailOTPHelper {

    private static final Logger log = LogManager.getLogger(GmailOTPHelper.class);

    private static final int  MAX_RETRIES   = 12;
    private static final long POLL_INTERVAL = 4000L;

    public static String fetchOTP(long afterEpochMs) {
        String clientId     = ConfigReader.get("gmail.client.id");
        String clientSecret = ConfigReader.get("gmail.client.secret");
        String refreshToken = ConfigReader.get("gmail.refresh.token");
        String otpSender    = ConfigReader.get("gmail.otp.sender");

        log.info("📬 Gmail OTP fetch started (after: {}ms)", afterEpochMs);
        log.info("   client_id : {}...", clientId.substring(0, Math.min(30, clientId.length())));
        log.info("   refresh   : {}...", refreshToken.substring(0, Math.min(20, refreshToken.length())));

        try {
            Gmail gmail   = buildGmailService(clientId, clientSecret, refreshToken);
            long afterSec = afterEpochMs / 1000;

            String query = String.format(
                "after:%d from:%s subject:\"Your OTP for Go4Whatsup Account Access\"",
                afterSec, otpSender
            );
            log.info("🔍 Query: {}", query);

            for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
                log.info("📨 Attempt {}/{}", attempt, MAX_RETRIES);

                ListMessagesResponse resp = gmail.users().messages()
                        .list("me").setQ(query).setMaxResults(3L).execute();

                List<Message> messages = resp.getMessages();

                if (messages != null && !messages.isEmpty()) {
                    Message full = gmail.users().messages()
                            .get("me", messages.get(0).getId())
                            .setFormat("full").execute();

                    String body = extractBody(full);
                    log.info("📄 Preview: {}", body.substring(0, Math.min(300, body.length())));

                    String otp = extractOTP(body);
                    if (otp != null) {
                        log.info("✅ OTP: [{}]", otp);
                        return otp;
                    }
                    log.warn("⚠️ Email found but regex did not match.");
                } else {
                    log.info("⏳ No email yet...");
                }

                if (attempt < MAX_RETRIES) Thread.sleep(POLL_INTERVAL);
            }

            throw new RuntimeException("OTP not found after " + MAX_RETRIES + " attempts.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted", e);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : "";
            if (msg.contains("401") || msg.contains("invalid_grant")) {
                throw new RuntimeException(friendlyTokenError(refreshToken), e);
            }
            throw new RuntimeException("Gmail error: " + msg, e);
        }
    }

    // ── Build Gmail using GoogleCredential (stable, works with refresh token) ──

    @SuppressWarnings("deprecation")
    private static Gmail buildGmailService(String clientId, String clientSecret,
                                           String refreshToken) throws Exception {
        var transport  = GoogleNetHttpTransport.newTrustedTransport();
        var jsonFactory = GsonFactory.getDefaultInstance();

        // GoogleCredential is the older but battle-tested approach
        // It directly accepts clientId + clientSecret + refreshToken
        GoogleCredential credential = new GoogleCredential.Builder()
                .setTransport(transport)
                .setJsonFactory(jsonFactory)
                .setClientSecrets(clientId, clientSecret)
                .build()
                .setRefreshToken(refreshToken);

        // Force a token refresh immediately to catch expired tokens early
        credential.refreshToken();

        return new Gmail.Builder(transport, jsonFactory, credential)
                .setApplicationName("Go4Whatsup-Selenium")
                .build();
    }

    // ── Body extraction ──────────────────────────────────────────────────────

    private static String extractBody(Message message) {
        MessagePart payload = message.getPayload();
        if (payload == null) return "";

        if (payload.getBody() != null && payload.getBody().getData() != null)
            return decode(payload.getBody().getData());

        if (payload.getParts() != null)
            return extractFromParts(payload.getParts());

        return "";
    }

    private static String extractFromParts(List<MessagePart> parts) {
        String htmlFallback = "";
        for (MessagePart part : parts) {
            if ("text/plain".equals(part.getMimeType())
                    && part.getBody() != null && part.getBody().getData() != null)
                return decode(part.getBody().getData());

            if ("text/html".equals(part.getMimeType())
                    && part.getBody() != null && part.getBody().getData() != null)
                htmlFallback = decode(part.getBody().getData())
                        .replaceAll("<[^>]+>", " ")
                        .replaceAll("&nbsp;", " ")
                        .replaceAll("\\s+", " ").trim();

            if (part.getParts() != null) {
                String nested = extractFromParts(part.getParts());
                if (!nested.isEmpty()) return nested;
            }
        }
        return htmlFallback;
    }

    private static String decode(String data) {
        return new String(Base64.getUrlDecoder().decode(data), StandardCharsets.UTF_8);
    }

    // ── OTP regex ────────────────────────────────────────────────────────────

    private static String extractOTP(String body) {
        String[][] patterns = {
            { "one-time password \\(OTP\\) is:\\s*(\\d{4,6})", "Go4Whatsup exact" },
            { "OTP[^\\d]*(\\d{4,6})",                          "OTP + digits"     },
            { "password[^\\d]*(\\d{4,6})",                     "password"         },
            { "is:\\s*(\\d{4,6})",                             "is: XXXX"         },
            { "(?m)^\\s*(\\d{4})\\s*$",                       "4-digit line"     },
            { "(?m)^\\s*(\\d{6})\\s*$",                       "6-digit line"     },
        };
        for (String[] entry : patterns) {
            Matcher m = Pattern.compile(entry[0], Pattern.CASE_INSENSITIVE).matcher(body);
            if (m.find()) {
                log.info("🎯 Matched [{}]: {}", entry[1], m.group(1));
                return m.group(1).trim();
            }
        }
        return null;
    }

    // ── Friendly error messages ──────────────────────────────────────────────

    private static String friendlyTokenError(String token) {
        return "\n\n" +
            "╔══════════════════════════════════════════════════════════╗\n" +
            "║  401 UNAUTHORIZED — REFRESH TOKEN EXPIRED               ║\n" +
            "╠══════════════════════════════════════════════════════════╣\n" +
            "║  Current token: " + token.substring(0, Math.min(25, token.length())) + "...  ║\n" +
            "║                                                          ║\n" +
            "║  TO FIX — generate a new refresh token:                 ║\n" +
            "║                                                          ║\n" +
            "║  1. Go to: https://developers.google.com/oauthplayground ║\n" +
            "║  2. Click ⚙️  gear icon (top right of playground)       ║\n" +
            "║  3. Check 'Use your own OAuth credentials'               ║\n" +
            "║  4. Enter ONLY these values (no extra text):             ║\n" +
            "║     Client ID:                                           ║\n" +
            "║     15852771228-k9mrce64autckd41o...                    ║\n" +
            "║     Client Secret: GOCSPX-9J11uQtTsWb...               ║\n" +
            "║  5. Click Close                                          ║\n" +
            "║  6. In scope box type:                                   ║\n" +
            "║     https://www.googleapis.com/auth/gmail.readonly       ║\n" +
            "║  7. Click 'Authorize APIs' → sign in → Allow            ║\n" +
            "║  8. Click 'Exchange authorization code for tokens'       ║\n" +
            "║  9. Copy the Refresh token (starts with 1//04)          ║\n" +
            "║  10. Paste into config.properties:                       ║\n" +
            "║      gmail.refresh.token=<paste here>                    ║\n" +
            "║  11. Save file → Maven → Update Project → Run tests     ║\n" +
            "╚══════════════════════════════════════════════════════════╝\n";
    }
}
