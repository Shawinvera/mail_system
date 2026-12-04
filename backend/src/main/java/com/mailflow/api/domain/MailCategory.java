package com.mailflow.api.domain;

public enum MailCategory {
    PRIMARY("Primary"),
    JOB_APPLICATIONS("Job applications"),
    SOCIAL("Social"),
    PROMOTIONS("Promotions"),
    TRANSACTIONS("Transactions"),
    UPDATES("Updates"),
    SPAM_SUSPICIOUS("Spam & suspicious");

    private final String label;

    MailCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
