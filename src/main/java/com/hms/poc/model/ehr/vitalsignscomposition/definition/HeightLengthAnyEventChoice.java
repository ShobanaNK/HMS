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
    date = "2025-04-06T08:10:49.274075500+05:30",
    comments = "https://github.com/ehrbase/openEHR_SDK Version: 2.23.0-SNAPSHOT"
)
public interface HeightLengthAnyEventChoice {
  String getHeightLengthUnits();

  void setHeightLengthUnits(String heightLengthUnits);

  NullFlavour getHeightLengthNullFlavourDefiningCode();

  void setHeightLengthNullFlavourDefiningCode(NullFlavour heightLengthNullFlavourDefiningCode);

  TemporalAccessor getTimeValue();

  void setTimeValue(TemporalAccessor timeValue);

  ItemTree getTree();

  void setTree(ItemTree tree);

  FeederAudit getFeederAudit();

  void setFeederAudit(FeederAudit feederAudit);

  Double getHeightLengthMagnitude();

  void setHeightLengthMagnitude(Double heightLengthMagnitude);
}
