package com.hms.poc.utilities.openehr;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.openehr.schemas.v1.OPERATIONALTEMPLATE;

public class TemplateMetaData {
    private OPERATIONALTEMPLATE operationaltemplate;
    private OffsetDateTime createdOn;

    private UUID internalId;

    private List<String> errorList;

    public OPERATIONALTEMPLATE getOperationaltemplate() {
        return operationaltemplate;
    }

    public void setOperationalTemplate(OPERATIONALTEMPLATE operationaltemplate) {
        this.operationaltemplate = operationaltemplate;
    }

    public OffsetDateTime getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(OffsetDateTime createdOn) {
        this.createdOn = createdOn;
    }

    public void setInternalId(UUID internalId) {
        this.internalId = internalId;
    }

    public UUID getInternalId() {
        return internalId;
    }

    public List<String> getErrorList() {
        if (this.errorList == null) {
            this.errorList = new ArrayList<>();
        }
        return errorList;
    }

    public void addError(String error) {
        if (this.errorList == null) {
            this.errorList = new ArrayList<>();
        }
        this.errorList.add(error);
    }
}

