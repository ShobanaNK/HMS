package com.hms.poc.model.ehr.vitalsignscomposition.definition;

import com.nedap.archie.rm.archetyped.FeederAudit;
import com.nedap.archie.rm.datastructures.Cluster;
import com.nedap.archie.rm.generic.PartyProxy;
import java.time.temporal.TemporalAccessor;
import org.ehrbase.openehr.sdk.generator.commons.aql.containment.Containment;
import org.ehrbase.openehr.sdk.generator.commons.aql.field.AqlFieldImp;
import org.ehrbase.openehr.sdk.generator.commons.aql.field.ListAqlFieldImp;
import org.ehrbase.openehr.sdk.generator.commons.aql.field.ListSelectAqlField;
import org.ehrbase.openehr.sdk.generator.commons.aql.field.SelectAqlField;
import org.ehrbase.openehr.sdk.generator.commons.shareddefinition.Language;

public class PulseOximetryObservationContainment extends Containment {
  public SelectAqlField<PulseOximetryObservation> PULSE_OXIMETRY_OBSERVATION = new AqlFieldImp<PulseOximetryObservation>(PulseOximetryObservation.class, "", "PulseOximetryObservation", PulseOximetryObservation.class, this);

  public SelectAqlField<TemporalAccessor> ORIGIN_VALUE = new AqlFieldImp<TemporalAccessor>(PulseOximetryObservation.class, "/data[at0001]/origin|value", "originValue", TemporalAccessor.class, this);

  public SelectAqlField<Cluster> OXIMETRY_DEVICE = new AqlFieldImp<Cluster>(PulseOximetryObservation.class, "/protocol[at0007]/items[at0018]", "oximetryDevice", Cluster.class, this);

  public ListSelectAqlField<Cluster> EXTENSION = new ListAqlFieldImp<Cluster>(PulseOximetryObservation.class, "/protocol[at0007]/items[at0059]", "extension", Cluster.class, this);

  public SelectAqlField<PartyProxy> SUBJECT = new AqlFieldImp<PartyProxy>(PulseOximetryObservation.class, "/subject", "subject", PartyProxy.class, this);

  public SelectAqlField<Language> LANGUAGE = new AqlFieldImp<Language>(PulseOximetryObservation.class, "/language", "language", Language.class, this);

  public SelectAqlField<FeederAudit> FEEDER_AUDIT = new AqlFieldImp<FeederAudit>(PulseOximetryObservation.class, "/feeder_audit", "feederAudit", FeederAudit.class, this);

  public ListSelectAqlField<PulseOximetryAnyEventChoice> ANY_EVENT = new ListAqlFieldImp<PulseOximetryAnyEventChoice>(PulseOximetryObservation.class, "/data[at0001]/events[at0002]", "anyEvent", PulseOximetryAnyEventChoice.class, this);

  private PulseOximetryObservationContainment() {
    super("openEHR-EHR-OBSERVATION.pulse_oximetry.v1");
  }

  public static PulseOximetryObservationContainment getInstance() {
    return new PulseOximetryObservationContainment();
  }
}
