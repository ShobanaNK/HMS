package com.hms.poc.service.openehr;

import java.util.Map;
import org.ehrbase.openehr.sdk.terminology.openehr.CodeSetAccess;
import org.ehrbase.openehr.sdk.terminology.openehr.OpenEHRCodeSetIdentifiers;
import org.ehrbase.openehr.sdk.terminology.openehr.TerminologyAccess;
import org.ehrbase.openehr.sdk.terminology.openehr.TerminologyService;
import org.ehrbase.openehr.sdk.terminology.openehr.implementation.AttributeCodesetMapping;
import org.ehrbase.openehr.sdk.terminology.openehr.implementation.LocalizedTerminologies;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TerminologyServiceImpl implements TerminologyService {

    private final LocalizedTerminologies localizedTerminologies = new LocalizedTerminologies();

    @Override
    public TerminologyAccess terminology(String name) {
        return localizedTerminologies.getDefault().terminology(name);
    }

    @Override
    public TerminologyAccess terminology(String name, String language) {
        return localizedTerminologies.locale(language).terminology(name);
    }

    @Override
    public CodeSetAccess codeSet(String name) {
        return localizedTerminologies.getDefault().codeSet(name);
    }

    @Override
    public CodeSetAccess codeSet(String name, String language) {
        return localizedTerminologies.locale(language).codeSet(name);
    }

    @Override
    public CodeSetAccess codeSetForId(String name) {
        return localizedTerminologies.getDefault().codeSetForId(OpenEHRCodeSetIdentifiers.valueOf(name));
    }

    @Override
    public CodeSetAccess codeSetForId(String name, String language) {
        return localizedTerminologies.locale(language).codeSetForId(OpenEHRCodeSetIdentifiers.valueOf(name));
    }

    @Override
    public Boolean hasTerminology(String name) {
        return localizedTerminologies.getDefault().hasTerminology(name);
    }

    @Override
    public Boolean hasTerminology(String name, String language) {
        return localizedTerminologies.locale(language).hasTerminology(name);
    }

    @Override
    public Boolean hasCodeSet(String name) {
        return localizedTerminologies.getDefault().hasCodeSet(name);
    }

    @Override
    public Boolean hasCodeSet(String name, String language) {
        return localizedTerminologies.locale(language).hasCodeSet(name);
    }

    @Override
    public String[] terminologyIdentifiers() {
        return localizedTerminologies.getDefault().terminologyIdentifiers().toArray(new String[] {});
    }

    @Override
    public String[] terminologyIdentifiers(String language) {
        return localizedTerminologies.locale(language).terminologyIdentifiers().toArray(new String[] {});
    }

    @Override
    public Map<String, String> openehrCodeSets() {
        return localizedTerminologies.getDefault().openehrCodeSets();
    }

    @Override
    public Map<String, String> openehrCodeSets(String language) {
        return localizedTerminologies.locale(language).openehrCodeSets();
    }

    @Override
    public String[] codeSetIdentifiers() {
        return localizedTerminologies.getDefault().codeSetIdentifiers().toArray(new String[] {});
    }

    @Override
    public String[] codeSetIdentifiers(String language) {
        return localizedTerminologies.locale(language).codeSetIdentifiers().toArray(new String[] {});
    }

    @Override
    public String getLabelForCode(String code, String language) {
        return localizedTerminologies.locale(language).terminology("openehr").rubricForCode(code, language);
    }

    @Override
    public AttributeCodesetMapping codesetMapping() {
        return localizedTerminologies.codesetMapping();
    }

    @Override
    public LocalizedTerminologies localizedTerminologies() {
        return localizedTerminologies;
    }
}
