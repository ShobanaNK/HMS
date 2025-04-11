package com.hms.poc.model.ehr.vitalsignscomposition.definition;

import com.nedap.archie.rm.archetyped.FeederAudit;
import com.nedap.archie.rm.datastructures.Cluster;
import com.nedap.archie.rm.datavalues.quantity.DvProportion;
import java.time.temporal.TemporalAccessor;
import java.util.List;
import javax.annotation.processing.Generated;
import org.ehrbase.openehr.sdk.generator.commons.shareddefinition.NullFlavour;

@Generated(
    value = "org.ehrbase.openehr.sdk.generator.ClassGenerator",
    date = "2025-04-06T08:10:49.298253800+05:30",
    comments = "https://github.com/ehrbase/openEHR_SDK Version: 2.23.0-SNAPSHOT"
)
public interface PulseOximetryAnyEventChoice {
  Cluster getExertion();

  void setExertion(Cluster exertion);

  DvProportion getSpo2();

  void setSpo2(DvProportion spo2);

  List<Cluster> getWaveform();

  void setWaveform(List<Cluster> waveform);

  Cluster getInspiredOxygen();

  void setInspiredOxygen(Cluster inspiredOxygen);

  FeederAudit getFeederAudit();

  void setFeederAudit(FeederAudit feederAudit);

  NullFlavour getSpo2NullFlavourDefiningCode();

  void setSpo2NullFlavourDefiningCode(NullFlavour spo2NullFlavourDefiningCode);

  TemporalAccessor getTimeValue();

  void setTimeValue(TemporalAccessor timeValue);

  List<Cluster> getMultimediaImage();

  void setMultimediaImage(List<Cluster> multimediaImage);
}
