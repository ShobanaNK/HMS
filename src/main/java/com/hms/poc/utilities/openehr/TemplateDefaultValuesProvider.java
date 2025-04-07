package com.hms.poc.utilities.openehr;

import org.ehrbase.openehr.sdk.serialisation.dto.DefaultValuesProvider;
import org.ehrbase.openehr.sdk.serialisation.walker.defaultvalues.DefaultValues;

import java.time.OffsetDateTime;
import java.util.HashMap;

public class TemplateDefaultValuesProvider implements DefaultValuesProvider {
    @Override
    public DefaultValues provide(Object o) {
        HashMap<String, String> defaults = new HashMap<>();

        //DefaultValues defaults = new DefaultValues();

        //defaults.setCategory(DefaultValuePath.C new DvCodedText("event", new CodePhrase(new TerminologyId("openehr"), "433")));
        // Refer calss DefaultValuePath
        defaults.put("language", "EN");
        defaults.put("territory", "IN");
        defaults.put("composer_name", "TEST");
        defaults.put("time", OffsetDateTime.now().toString());
        //defaults.addDefaultValue(DefaultValuePath.LANGUAGE, new CodePhrase(new TerminologyId("ISO_639-1"), "en"));
        //defaults.setLanguage();
        /*defaults.setTerritory(new CodePhrase(new TerminologyId("ISO_3166-1"), "IN"));
        defaults.setComposer(new PartySelf());
        defaults.setStartTime(OffsetDateTime.now());

        // Optionally:
        defaults.setSetting(new DvCodedText("primary medical care", new CodePhrase("openehr", "238")));*/

        return new DefaultValues(defaults);
    }
}
