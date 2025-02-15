package com.hms.poc.controller.ehr;

/**
 * EHRbase specific HTTP headers that are not part of the openEHR standard.
 */
public final class EHRbaseHeader {

    private EHRbaseHeader() {}

    public static final String TEMPLATE_ID = "EHRBase-Template-ID";

    /**
     * Used by the /query endpoint to perform only a dry run query.
     */
    public static final String AQL_DRY_RUN = "EHRbase-AQL-Dry-Run";

    /**
     * Used by the /query endpoint to provide the executed SQL statement in the return metadata.
     */
    public static final String AQL_EXECUTED_SQL = "EHRbase-AQL-Executed-SQL";

    /**
     * Used by the /query endpoint to provide the database query plan in the return metadata.
     */
    public static final String AQL_QUERY_PLAN = "EHRbase-AQL-Query-Plan";
}
