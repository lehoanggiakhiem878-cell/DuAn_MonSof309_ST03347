package com.nhom4.hotel.util;

public final class OAuthConfig {

    private OAuthConfig() {
    }

    // =====================================================
    // GOOGLE OAUTH
    // =====================================================

    public static final String GOOGLE_CLIENT_ID =
    		"YOUR_GOOGLE_CLIENT_ID";

    public static final String GOOGLE_CLIENT_SECRET =
    		"YOUR_GOOGLE_CLIENT_SECRET";


    // =====================================================
    // GITHUB OAUTH
    // =====================================================

    public static final String GITHUB_CLIENT_ID =
            "Ov23lieFMVrgB7PUJZJB";

    public static final String GITHUB_CLIENT_SECRET =
            "85eb5c99b1022da06486531e2bc0c6630751a29e";


    // =====================================================
    // VALIDATE GOOGLE
    // =====================================================

    public static void requireGoogle() {
        require("GOOGLE_CLIENT_ID", GOOGLE_CLIENT_ID);
        require("GOOGLE_CLIENT_SECRET", GOOGLE_CLIENT_SECRET);
    }


    // =====================================================
    // VALIDATE GITHUB
    // =====================================================

    public static void requireGitHub() {
        require("GITHUB_CLIENT_ID", GITHUB_CLIENT_ID);
        require("GITHUB_CLIENT_SECRET", GITHUB_CLIENT_SECRET);
    }


    // =====================================================
    // VALIDATE CONFIG
    // =====================================================

    private static void require(String name, String value) {

        if (value == null || value.isBlank()) {

            throw new IllegalStateException(
                    "Chưa cấu hình " + name
            );
        }
    }
}