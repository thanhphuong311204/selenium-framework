package framework.utils;

import framework.config.ConfigReader;

public class TestDataResolver {

    private TestDataResolver() {
    }

    public static String resolve(String value) {
        if (value == null) {
            return null;
        }

        return switch (value.trim()) {
            case "${APP_USERNAME}" -> ConfigReader.getInstance().getAppUsername();
            case "${APP_PASSWORD}" -> ConfigReader.getInstance().getAppPassword();
            default -> value;
        };
    }
}
