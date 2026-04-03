package com.go4whatsup.pojo;

/**
 * TemplatePOJO — Plain Old Java Object
 * Represents a WhatsApp template entity.
 *
 * Used to:
 *  - Pass template data into page actions (CreateTemplatePage.fillForm(pojo))
 *  - Hold search/filter criteria (ManageTemplatePage.search(pojo))
 *  - Assert expected values in tests
 *
 * Builder pattern for clean test data creation:
 *   TemplatePOJO t = new TemplatePOJO.Builder()
 *       .name("AutoTest_123")
 *       .headerType("none")
 *       .status(TemplateStatus.PENDING)
 *       .build();
 */
public class TemplatePOJO {

    // ── Enum for template status ──────────────────────────────────────────
    public enum TemplateStatus {
        PENDING, APPROVED, REJECTED, UNKNOWN;

        public static TemplateStatus fromString(String text) {
            if (text == null) return UNKNOWN;
            switch (text.trim().toUpperCase()) {
                case "APPROVED": return APPROVED;
                case "REJECTED": return REJECTED;
                case "PENDING":  return PENDING;
                default:         return UNKNOWN;
            }
        }
    }

    // ── Enum for header type ──────────────────────────────────────────────
    public enum HeaderType {
        NONE("none"),
        TEXT("text"),
        MEDIA("media");

        private final String value;
        HeaderType(String value) { this.value = value; }
        public String getValue()  { return value; }
    }

    // ── Fields ────────────────────────────────────────────────────────────
    private final String         name;
    private final HeaderType     headerType;
    private final TemplateStatus status;
    private final String         searchKeyword;
    private final String         mobileNumber;

    // ── Private constructor — use Builder ─────────────────────────────────
    private TemplatePOJO(Builder builder) {
        this.name          = builder.name;
        this.headerType    = builder.headerType;
        this.status        = builder.status;
        this.searchKeyword = builder.searchKeyword;
        this.mobileNumber  = builder.mobileNumber;
    }

    // ── Getters ───────────────────────────────────────────────────────────
    public String         getName()          { return name;          }
    public HeaderType     getHeaderType()    { return headerType;    }
    public TemplateStatus getStatus()        { return status;        }
    public String         getSearchKeyword() { return searchKeyword; }
    public String         getMobileNumber()  { return mobileNumber;  }

    @Override
    public String toString() {
        return "TemplatePOJO{" +
               "name='"          + name          + "'" +
               ", headerType="   + headerType    +
               ", status="       + status        +
               ", searchKeyword='" + searchKeyword + "'" +
               ", mobileNumber='" + mobileNumber + "'" +
               "}";
    }

    // ── Builder ───────────────────────────────────────────────────────────
    public static class Builder {
        private String         name          = "AutoTest_" + System.currentTimeMillis();
        private HeaderType     headerType    = HeaderType.NONE;
        private TemplateStatus status        = TemplateStatus.PENDING;
        private String         searchKeyword = "";
        private String         mobileNumber  = "";

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder headerType(HeaderType headerType) {
            this.headerType = headerType;
            return this;
        }

        public Builder headerType(String value) {
            this.headerType = HeaderType.valueOf(value.toUpperCase());
            return this;
        }

        public Builder status(TemplateStatus status) {
            this.status = status;
            return this;
        }

        public Builder searchKeyword(String keyword) {
            this.searchKeyword = keyword;
            return this;
        }

        public Builder mobileNumber(String mobile) {
            this.mobileNumber = mobile;
            return this;
        }

        public TemplatePOJO build() {
            return new TemplatePOJO(this);
        }
    }
}
