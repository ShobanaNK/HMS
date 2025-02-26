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
    private Boolean storeTemplatesLocally = Boolean.FALSE;

    public String getLocalLocation() {
        return localLocation;
    }

    public void setLocalLocation(String location) {
        this.localLocation = location;
    }

    public Boolean getStoreTemplatesLocally() {
        return storeTemplatesLocally;
    }

    public void setStoreTemplatesLocally(Boolean storeTemplatesLocally) {
        this.storeTemplatesLocally = storeTemplatesLocally;
    }

}
