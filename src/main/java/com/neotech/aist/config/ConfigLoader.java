package com.neotech.aist.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Centralized configuration loader that merges the base configuration file with
 * optional environment overrides.
 */
public final class ConfigLoader {

    private static final Logger LOGGER = LogManager.getLogger(ConfigLoader.class);
    private static final String CONFIG_FILE = "config/configuration.txt";
    private static final String ENV_FILE = "config/environment.properties";

    private static ConfigLoader instance;

    private final Properties baseProperties = new Properties();
    private final Properties environmentProperties = new Properties();
    private final String activeEnvironment;

    private ConfigLoader() {
        loadProperties(CONFIG_FILE, baseProperties);
        loadProperties(ENV_FILE, environmentProperties);
        activeEnvironment = environmentProperties.getProperty("activeEnvironment", "dev");
        LOGGER.info("Active environment set to {}", activeEnvironment);
    }

    public static synchronized ConfigLoader getInstance() {
        if (instance == null) {
            instance = new ConfigLoader();
        }
        return instance;
    }

    private void loadProperties(String filePath, Properties target) {
        Path path = Paths.get(filePath).toAbsolutePath();
        if (!Files.exists(path)) {
            LOGGER.warn("Configuration file {} not found. Using defaults when possible.", path);
            return;
        }

        try (InputStream inputStream = Files.newInputStream(path)) {
            target.load(inputStream);
            LOGGER.info("Loaded configuration from {}", path);
        } catch (IOException e) {
            LOGGER.error("Unable to read configuration file {}", path, e);
        }
    }

    public String getActiveEnvironment() {
        return activeEnvironment;
    }

    public String getString(String key, String defaultValue) {
        Objects.requireNonNull(key, "Configuration key must not be null");
        String envSpecificKey = activeEnvironment + "." + key;
        if (environmentProperties.containsKey(envSpecificKey)) {
            return environmentProperties.getProperty(envSpecificKey);
        }
        if (environmentProperties.containsKey(key)) {
            return environmentProperties.getProperty(key);
        }
        return baseProperties.getProperty(key, defaultValue);
    }

    public int getInt(String key, int defaultValue) {
        String value = getString(key, String.valueOf(defaultValue));
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            LOGGER.warn("Invalid integer value {} for key {}. Using default {}", value, key, defaultValue);
            return defaultValue;
        }
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String value = getString(key, String.valueOf(defaultValue));
        return Boolean.parseBoolean(value);
    }

    public DriverType getBrowser() {
        String browserName = getString("browser", DriverType.CHROME.name());
        return DriverType.from(browserName);
    }

    public String getBaseUrl() {
        return getString("baseUrl", "https://hrm.neotechacademy.com/");
    }

    public String getAdminUsername() {
        return getString("adminUsername", "");
    }

    public String getAdminPassword() {
        return getString("adminPassword", "");
    }
}
