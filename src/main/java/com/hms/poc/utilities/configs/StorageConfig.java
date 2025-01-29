package com.hms.poc.utilities.configs;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("storage")
public class StorageConfig {

    /**
     * Folder location for storing files
     */
    private String localLocation = "upload-dir";

    public String getLocalLocation() {
        return localLocation;
    }

    public void setLocalLocation(String location) {
        this.localLocation = location;
    }

}
