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
  /*  @Transient // ORM will not look for these columns in database table.
    protected String tablename = null;
    @Transient
    protected String entityname = null;*/

    public HMSEntity() {}

   /* public HMSEntity(String deletedby, String deletedon) {
        this.deletedby = deletedby;
        this.deletedon = deletedon;
    }*/
}
