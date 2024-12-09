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
    private String deletedby = null;
    private String deletedon = null;
    @Transient
    protected String tablename = null;
    @Transient
    protected String entityname = null;

    public HMSEntity() {}

    public HMSEntity(String deletedby, String deletedon) {
        this.deletedby = deletedby;
        this.deletedon = deletedon;
    }

    public HMSEntity(String deletedby, String deletedon, String tablename, String entityname) {
        this.deletedby = deletedby;
        this.deletedon = deletedon;
        this.tablename = tablename;
        this.entityname = entityname;
    }
}
