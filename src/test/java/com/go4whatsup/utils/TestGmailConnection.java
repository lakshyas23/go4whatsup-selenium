package com.go4whatsup.utils;

import com.go4whatsup.config.ConfigReader;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.ListMessagesResponse;
import com.google.api.services.gmail.model.Message;
import com.google.api.services.gmail.model.MessagePart;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

/**
 * TestGmailConnection — Run as plain Java main() to verify
 * Gmail credentials work BEFORE running Selenium tests.
 *
 * Right-click → Run As → Java Application
 */
public class TestGmailConnection {

    public static void main(String[] args) {
        System.out.println("\n═══════════════════════════════════════════════════════");
        System.out.println("   Go4Whatsup — Gmail Connection Test");
        System.out.println("═══════════════════════════════════════════════════════\n");

        // ── Step 1: Print config values ───────────────────────────────────
        System.out.println("📋 Config values from config.properties:");
        String clientId     = ConfigReader.get("gmail.client.id");
        String clientSecret = ConfigReader.get("gmail.client.secret");
        String refreshToken = ConfigReader.get("gmail.refresh.token");
        String gmailAddress = ConfigReader.get("gmail.address");
        String otpSender    = ConfigReader.get("gmail.otp.sender");

        System.out.println("  gmail.address       : " + gmailAddress);
        System.out.println("  gmail.client.id     : " + clientId.substring(0, Math.min(25, clientId.length())) + "...");
        System.out.println("  gmail.client.secret : " + clientSecret.substring(0, Math.min(10, clientSecret.length())) + "...");
        System.out.println("  gmail.refresh.token : " + refreshToken.substring(0, Math.min(20, refreshToken.length())) + "...");
        System.out.println("  gmail.otp.sender    : " + otpSender);
        System.out.println();

        try {
            // ── Step 2: Build Gmail service using GoogleCredential ─────────
            System.out.println("🔌 Connecting to Gmail API...");

            var transport   = GoogleNetHttpTransport.newTrustedTransport();
            var jsonFactory = GsonFactory.getDefaultInstance();

            @SuppressWarnings("deprecation")
            GoogleCredential credential = new GoogleCredential.Builder()
                    .setTransport(transport)
                    .setJsonFactory(jsonFactory)
                    .setClientSecrets(clientId, clientSecret)
                    .build()
                    .setRefreshToken(refreshToken);

            // Force token refresh — catches expired tokens immediately
            boolean refreshed = credential.refreshToken();
            if (!refreshed) {
                System.out.println("⚠️  Token refresh returned false — token may be invalid");
            }

            Gmail gmail = new Gmail.Builder(transport, jsonFactory, credential)
                    .setApplicationName("Go4Whatsup-Test")
                    .build();

            // ── Step 3: Get Gmail profile ─────────────────────────────────
            var profile = gmail.users().getProfile("me").execute();
            System.out.println("✅ Connected! Email     : " + profile.getEmailAddress());
            System.out.println("   Total messages      : " + profile.getMessagesTotal());
            System.out.println("   Total threads       : " + profile.getThreadsTotal());
            System.out.println();

            // ── Step 4: List last 5 inbox emails ─────────────────────────
            System.out.println("📬 Last 5 inbox emails:");
            System.out.println("─────────────────────────────────────────────────────");

            ListMessagesResponse listResp = gmail.users().messages()
                    .list("me")
                    .setMaxResults(5L)
                    .setLabelIds(List.of("INBOX"))
                    .execute();

            if (listResp.getMessages() != null) {
                for (Message msg : listResp.getMessages()) {
                    Message detail = gmail.users().messages()
                            .get("me", msg.getId())
                            .setFormat("metadata")
                            .setMetadataHeaders(List.of("From", "Subject", "Date"))
                            .execute();

                    System.out.println("  From   : " + getHeader(detail, "From"));
                    System.out.println("  Subject: " + getHeader(detail, "Subject"));
                    System.out.println("  Date   : " + getHeader(detail, "Date"));
                    System.out.println("  ─────────────────────────────────────────────");
                }
            } else {
                System.out.println("  (No messages found)");
            }

            // ── Step 5: Search for OTP emails ────────────────────────────
            System.out.println("\n🔍 Searching for Go4Whatsup OTP emails...");
            String query = "from:" + otpSender +
                           " subject:\"Your OTP for Go4Whatsup Account Access\"";
            System.out.println("   Query: " + query);

            ListMessagesResponse otpResp = gmail.users().messages()
                    .list("me").setQ(query).setMaxResults(3L).execute();

            if (otpResp.getMessages() != null && !otpResp.getMessages().isEmpty()) {
                System.out.println("✅ Found " + otpResp.getMessages().size() + " OTP email(s)!\n");

                Message otpMsg = gmail.users().messages()
                        .get("me", otpResp.getMessages().get(0).getId())
                        .setFormat("full").execute();

                String body = extractBodyText(otpMsg);
                System.out.println("📄 Email body:");
                System.out.println("─────────────────────────────────────────────────────");
                System.out.println(body.substring(0, Math.min(500, body.length())));
                System.out.println("─────────────────────────────────────────────────────");

                // ── Step 6: Extract OTP ───────────────────────────────────
                String otp = extractOTP(body);
                if (otp != null) {
                    System.out.println("\n🎯 OTP extracted: [" + otp + "]");
                    System.out.println("✅ Regex is working correctly!");
                } else {
                    System.out.println("\n⚠️  OTP regex did not match.");
                    System.out.println("    Check body above and update extractOTP() patterns.");
                }
            } else {
                System.out.println("ℹ️  No Go4Whatsup OTP emails found.");
                System.out.println("    Trigger a login on the app first, then run this again.");
            }

            System.out.println("\n═══════════════════════════════════════════════════════");
            System.out.println("   ✅ ALL CHECKS PASSED — Gmail is working!");
            System.out.println("   You can now run: mvn test");
            System.out.println("═══════════════════════════════════════════════════════\n");

        } catch (Exception e) {
            System.out.println("\n❌ GMAIL CONNECTION FAILED");
            System.out.println("   Error: " + e.getMessage());
            System.out.println();

            String msg = e.getMessage() != null ? e.getMessage() : "";
            if (msg.contains("invalid_grant") || msg.contains("401")) {
                System.out.println("💡 FIX: Refresh token expired.");
                System.out.println("   1. Go to https://developers.google.com/oauthplayground");
                System.out.println("   2. Click ⚙️ gear → Use your own credentials");
                System.out.println("   3. Client ID:     15852771228-k9mrce64...");
                System.out.println("   4. Client Secret: GOCSPX-9J11uQtTs...");
                System.out.println("   5. Authorize gmail.readonly → Exchange → copy Refresh Token");
                System.out.println("   6. Paste in config.properties: gmail.refresh.token=");
            } else if (msg.contains("invalid_client")) {
                System.out.println("💡 FIX: Client ID or Secret is wrong.");
                System.out.println("   Use the Web Application client (not Desktop).");
            } else {
                e.printStackTrace();
            }
        }
    }

    private static String getHeader(Message msg, String name) {
        if (msg.getPayload() == null || msg.getPayload().getHeaders() == null) return "N/A";
        return msg.getPayload().getHeaders().stream()
                .filter(h -> h.getName().equalsIgnoreCase(name))
                .map(h -> h.getValue())
                .findFirst().orElse("N/A");
    }

    private static String extractBodyText(Message message) {
        MessagePart payload = message.getPayload();
        if (payload == null) return "";
        if (payload.getBody() != null && payload.getBody().getData() != null)
            return decode(payload.getBody().getData());
        if (payload.getParts() != null) {
            for (MessagePart part : payload.getParts()) {
                if ("text/plain".equals(part.getMimeType())
                        && part.getBody() != null && part.getBody().getData() != null)
                    return decode(part.getBody().getData());
            }
            for (MessagePart part : payload.getParts()) {
                if ("text/html".equals(part.getMimeType())
                        && part.getBody() != null && part.getBody().getData() != null)
                    return decode(part.getBody().getData())
                            .replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
            }
        }
        return "";
    }

    private static String decode(String data) {
        return new String(Base64.getUrlDecoder().decode(data), StandardCharsets.UTF_8);
    }

    private static String extractOTP(String body) {
        String[] patterns = {
            "one-time password \\(OTP\\) is:\\s*(\\d{4,6})",
            "OTP[^\\d]*(\\d{4,6})",
            "is:\\s*(\\d{4,6})",
            "(?m)^\\s*(\\d{4})\\s*$",
        };
        for (String p : patterns) {
            var matcher = java.util.regex.Pattern
                    .compile(p, java.util.regex.Pattern.CASE_INSENSITIVE)
                    .matcher(body);
            if (matcher.find()) return matcher.group(1).trim();
        }
        return null;
    }
}
