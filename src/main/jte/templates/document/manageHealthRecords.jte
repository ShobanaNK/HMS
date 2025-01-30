@import com.hms.poc.model.dto.PatientDto

@param PatientDto patient
<h2>Patient: <a href="/patients/${patient.getId()}" hx-get="/patients/${patient.getId()}" hx-target="#mainPage" hx-swap="innerHTML">${patient.name()}</a></h2>
<label class="label-note"> *Click on patient link to view patient contact information and other patient details.</label>
<table>
    <tr>
        <td class="key-cell">
            Gender:
        </td>
        <td>
            ${patient.gender()}
        </td>
    </tr>
    <tr>
        <td class="key-cell">
            Age:
        </td>
        <td>
            ${patient.getAgeString()}
        </td>
    </tr>
</table>

<div id="EHRContent"
     hx-get="/patients/${patient.getId()}/patientDocuments"
     hx-trigger="load"
     hx-target="#EHRContent">
    Loading...
</div>

