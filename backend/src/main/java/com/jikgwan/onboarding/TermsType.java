package com.jikgwan.onboarding;

public enum TermsType {
    SERVICE(true),
    PRIVACY(true),
    CONDUCT_PLEDGE(true),
    PUB_LIABILITY(true),
    MARKETING(false);

    private final boolean required;

    TermsType(boolean required) {
        this.required = required;
    }

    public boolean isRequired() {
        return required;
    }
}
