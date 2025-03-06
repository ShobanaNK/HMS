package com.hms.poc.utilities.openehr;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ehrbase.validation")
public record ValidationProperties(boolean validateRmConstraints, boolean checkForExtraNodes) {}

