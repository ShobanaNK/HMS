package com.hms.poc.controller.ehr;

import com.hms.poc.controller.common.HMSController;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;

import java.net.URI;

public class OpenEHRBaseController extends HMSController {

    // Fixed header identifiers
    public static final String CONTENT_TYPE = HttpHeaders.CONTENT_TYPE;
    public static final String ACCEPT = HttpHeaders.ACCEPT;
    public static final String PREFER = "Prefer";

    public static final String EHR = "ehr";
    public static final String COMPOSITION = "composition";
    public static final String TEMPLATE = "template";
    public static final String API_CONTEXT_PATH = "/";
    public static final String WEB_TEMPLATE = "webtemplate";
    public static final String GET_ELEMENTS = "getelements";

    /**
     * Returns a URI for list of segments.
     * The segments are appended to the base path and encoded to ensure safe usage in a URI.
     *
     * @param pathSegments List of segments to append to the base URL
     * @return URI for the given base URL and segments
     */
    protected URI createLocationUri(String... pathSegments) {
        return UriComponentsBuilder.fromHttpUrl(getContextPath())
                .path(UriUtils.encodePath(API_CONTEXT_PATH, "UTF-8"))
                .pathSegment(pathSegments)
                .build()
                .toUri();
    }

    protected String getContextPath() {
        return ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
    }
}
