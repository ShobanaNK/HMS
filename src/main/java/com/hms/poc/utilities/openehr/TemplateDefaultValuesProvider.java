package com.hms.poc.utilities.openehr;

import org.ehrbase.openehr.sdk.generator.commons.shareddefinition.Language;
import org.ehrbase.openehr.sdk.generator.commons.shareddefinition.Setting;
import org.ehrbase.openehr.sdk.generator.commons.shareddefinition.Territory;
import org.ehrbase.openehr.sdk.serialisation.dto.DefaultValuesProvider;
import org.ehrbase.openehr.sdk.serialisation.walker.defaultvalues.DefaultValuePath;
import org.ehrbase.openehr.sdk.serialisation.walker.defaultvalues.DefaultValues;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

public class TemplateDefaultValuesProvider implements DefaultValuesProvider {
    @Override
    public DefaultValues provide(Object o) {
        Map<String, String> contents = new HashMap<>();
        contents.put("/subject/_type", "PARTY_SELF");
        DefaultValues d =  new DefaultValues(contents);
        d.addDefaultValue(DefaultValuePath.TERRITORY, Territory.IN);
        d.addDefaultValue(DefaultValuePath.COMPOSER_NAME, "TEST_DEFAULT");
        d.addDefaultValue(DefaultValuePath.LANGUAGE, Language.EN);
        d.addDefaultValue(DefaultValuePath.TIME, OffsetDateTime.now());
        d.addDefaultValue(DefaultValuePath.SETTING, Setting.OTHER_CARE);

        // Set the subject as PartyIdentified
       /* PartyIdentified subject = new PartyIdentified(
                new PartyRef(new HierObjectId("patient-001"), "ehr", "PERSON"),
                "John Doe"
        );*/
        // Refer - FlatJsonUnmarshaller

        // Path used to identify subject. This is standard unless overridden by template.
        //DefaultValuePath subjectPath = DefaultValuePath.of("/subject");
        //Map<FlatPathDto, String> paths = new HashMap<>();
        //paths.put(new FlatPathDto("/subject/_type"), "PARTY_SELF");

        return d;
    }
}
