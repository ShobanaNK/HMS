package com.hms.poc.model.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;

@Getter
@Setter
public abstract class HMSEntity {

    @Id
    protected Long id;
    protected String deletedby = null;
    protected String deletedon = null;

    public HMSEntity() {}

}
