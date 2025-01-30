@import java.util.List
@import com.hms.poc.model.PatientProjection
@import com.hms.poc.model.PatientListFilter
@param List<PatientProjection> patientList
@param String message
@param PatientListFilter patientListFilter
<h2>Patient(s):</h2>
<div id="patientsList">
    <form name="patientListForm" id="patientListForm" hx-get="/patients" hx-target="#patientsList" hx-swap="innerHTML">
        <h5>${message}</h5>
        <div style="margin-top: 20px;">
            <!-- hidden filter conditions -->
            <input type="hidden" name="includeDeleted" value="${patientListFilter.includeDeletedFilter()}">
            <input type="hidden" name="namePattern" value="${patientListFilter.namePatternFilter()}">
            <input type="hidden" name="gender" value="${patientListFilter.genderFilter()}">
            <input type="hidden" name="aadharIdPattern" value="${patientListFilter.aadharIdPatternFilter()}">

            <!-- pagination fields -->
            <input type="hidden" name="page" value="${patientListFilter.page()}">
            <input type="hidden" name="totalPages" value="${patientListFilter.totalPages()}">
            <table>
                <td>
            <button type="submit" name="action" value="previous" disabled="${patientListFilter.page() == 1 ? true : false}">Previous</button>
            <span>Page ${patientListFilter.page()} of ${patientListFilter.totalPages()}</span>
            <button type="submit" name="action" value="next" disabled="${patientListFilter.page() == patientListFilter.totalPages() ? true : false}">Next</button>
                </td>
                <td>
                    <!-- disabled for now since it is not working as expected. Setting the size to 10 and not changeable -->
                    <select id="size" name="size" class="form-control"  hx-trigger="change" disabled>
                        <option value="5" selected="${patientListFilter.size() == 5}">5</option>
                        <option value="10" selected="${patientListFilter.size() == 10}">10</option>
                        <option value="50" selected="${patientListFilter.size() == 50}">50</option>
                    </select>
                </td>
            </table>
        </div>
        <table border="1">
            <thead>
            <tr>
                <th>Name</th>
                <th>Gender</th>
                <th>Age</th>
                <th>AadharID</th>
                <th>Location</th>
            </tr>
            </thead>
            <tbody>
            @for(PatientProjection patient : patientList)
            <tr>
                <td>
                    ${patient.name()}
                    <br>
                    <a href="/patients/${patient.id()}" hx-get="/patients/${patient.id()}" hx-target="#mainPage">Navigate to Demographics details</a>
                    <br>
                    <a href="/patients/${patient.id()}/patientHealthRecords" hx-get="/patients/${patient.id()}/patientHealthRecords" hx-target="#mainPage">Navigate to EHR details</a>
                </td>
                <td>${patient.gender()}</td>
                <td>${patient.getAgeString()}</td>
                <td>${patient.aadharId()}</td>
                <td>${patient.location()}</td>
            </tr>
            @endfor
            </tbody>
        </table>
    </form>
</div>