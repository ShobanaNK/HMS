package com.hms.poc.model.ehr.vitalsignscomposition.definition;

import com.nedap.archie.rm.archetyped.FeederAudit;
import com.nedap.archie.rm.datastructures.ItemTree;
import java.lang.Double;
import java.lang.String;
import java.time.temporal.TemporalAccessor;
import javax.annotation.processing.Generated;
import org.ehrbase.openehr.sdk.generator.commons.shareddefinition.NullFlavour;

@Generated(
    value = "org.ehrbase.openehr.sdk.generator.ClassGenerator",
    date = "2025-04-06T08:10:49.260077300+05:30",
    comments = "https://github.com/ehrbase/openEHR_SDK Version: 2.23.0-SNAPSHOT"
)
public interface BodyMassIndexAnyEventChoice {
  String getBodyMassIndexUnits();

  void setBodyMassIndexUnits(String bodyMassIndexUnits);

  FeederAudit getFeederAudit();

  void setFeederAudit(FeederAudit feederAudit);

  Double getBodyMassIndexMagnitude();

  void setBodyMassIndexMagnitude(Double bodyMassIndexMagnitude);

  ItemTree getTree();

  void setTree(ItemTree tree);

  NullFlavour getBodyMassIndexNullFlavourDefiningCode();

  void setBodyMassIndexNullFlavourDefiningCode(NullFlavour bodyMassIndexNullFlavourDefiningCode);

  TemporalAccessor getTimeValue();

  void setTimeValue(TemporalAccessor timeValue);
}
