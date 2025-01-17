@import com.hms.poc.model.dto.PatientDto

@param PatientDto patient
@param String message
@param Boolean isUpdate
<h2>${isUpdate ? "View/Edit" : "Add"} Patient Information: ${isUpdate ? patient.name() : ""}</h2>
<h3>${message}</h3>
<script src="https://unpkg.com/htmx.org@1.9.12/dist/ext/json-enc.js"></script>
<form id="patientForm" hx-post="${isUpdate ? "/patients/" + patient.getId() : "/patients"}" hx-target="#response" hx-swap="innerHTML" hx-headers='{"Content-Type": "application/json"}' hx-ext='json-enc'>
    <div class="form-group">
        <label class="form-label" for="name">Name</label>
        <input type="text" id="name" name="name" class="form-control" maxlength="60" value="${isUpdate ? patient.name(): ""}" required>
    </div>

    <div class="form-group">
        <label class="form-label" for="dob">Date of Birth (yyyy/MM/dd)</label>
        <input type="text" id="dob" name="dob" class="form-control" pattern="\d{4}/\d{2}/\d{2}" value="${isUpdate ? patient.dob(): ""}" placeholder="yyyy/MM/dd" required>
    </div>

    <div class="form-group">
        <label class="form-label" for="gender">Gender</label>
        <select id="gender" name="gender" class="form-control" required>
            <option value="Male" selected="${isUpdate && patient.gender().equals("Male")}">Male</option>
            <option value="Female" selected="${isUpdate && patient.gender().equals("Female")}">Female</option>
            <option value="Other" selected="${isUpdate && patient.gender().equals("Other")}">Other</option>
        </select>
    </div>

    <div class="form-group">
        <label class="form-label" for="aadharId">Aadhar ID</label>
        <input type="text" id="aadharId" name="aadharId" class="form-control" pattern="^[a-zA-Z0-9]{12}$" value="${isUpdate ? patient.aadharId(): ""}" required>
    </div>

    <div class="form-buttons">
        @if(!isUpdate || !patient.getDeletedFlag())
            <button type="submit" id="saveButton" class="form-control"  disabled="${isUpdate ? patient.getDeletedFlag() : false}">
                ${isUpdate ? "Update" : "Add"}
            </button>
        @elseif(patient.getDeletedFlag())
            Note: Patient deleted in system and cannot be updated.
        @endif
        @if(isUpdate && !patient.getDeletedFlag())
            <button hx-delete="/patients/${patient.getId()}" hx-target="#response" class="button">
                Delete
            </button>
        @endif
    </div>
</form>
