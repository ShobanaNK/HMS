package com.hms.poc.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.nedap.archie.rm.archetyped.Archetyped;
import com.nedap.archie.rm.archetyped.FeederAudit;
import com.nedap.archie.rm.datastructures.ItemStructure;
import com.nedap.archie.rm.datavalues.DvText;
import com.nedap.archie.rm.generic.PartySelf;
import com.nedap.archie.rm.support.identification.UIDBasedId;
import javax.annotation.Nullable;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

/**
 * Request/Response data of an <code>EHR_STATUS</code>.
 */
@JsonRootName(value = "EHR_STATUS")
@JacksonXmlRootElement(localName = "ehr_status")
@XmlType(name = "EHR_STATUS")
public record EhrStatusDto(
        @JsonProperty(value = "uid") @XmlElement UIDBasedId uid,
        @JsonProperty(value = "archetype_node_id", required = true) @XmlAttribute(name = "archetype_node_id")
        String archetypeNodeId,
        @JsonProperty(value = "name") @XmlElement DvText name,
        @JsonProperty(value = "archetype_details") @XmlElement(name = "archetype_details") @Nullable
        Archetyped archetypeDetails,
        @JsonProperty(value = "feeder_audit") @XmlElement(name = "feeder_audit") @Nullable FeederAudit feederAudit,
        @JsonProperty(value = "subject") @XmlElement PartySelf subject,
        @JsonProperty(value = "is_queryable") @XmlElement(name = "is_queryable") Boolean isQueryable,
        @JsonProperty(value = "is_modifiable") @XmlElement(name = "is_modifiable") Boolean isModifiable,
        @JsonProperty(value = "other_details") @XmlElement(name = "other_details") @Nullable
        ItemStructure otherDetails) {

    @JsonProperty(value = "_type", required = true)
    @XmlElement(name = "_type")
    public String type() {
        return "EHR_STATUS";
    }
}

