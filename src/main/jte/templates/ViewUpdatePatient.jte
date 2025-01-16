@import com.hms.poc.model.dto.PatientDto

@param PatientDto patient
@param String message
<h2>View/Edit Patient Information - ${patient.name()}</h2>
<h3>${message}</h3>
<script src="https://unpkg.com/htmx.org@1.9.12/dist/ext/json-enc.js"></script>
<form id="patientForm" hx-put="/patients/${patient.getId()}" hx-target="#response" hx-swap="innerHTML" hx-headers='{"Content-Type": "application/json"}' hx-ext='json-enc'>
    <div class="form-group">
        <label class="form-label" for="name">Name</label>
        <input type="text" id="name" name="name" class="form-control" maxlength="60" value="${patient.name()}" required>
    </div>

    <div class="form-group">
        <label class="form-label" for="dob">Date of Birth (yyyy/MM/dd)</label>
        <input type="text" id="dob" name="dob" class="form-control" pattern="\d{4}/\d{2}/\d{2}" value="${patient.dob()}" placeholder="yyyy/MM/dd" required>
    </div>

    <div class="form-group">
        <label class="form-label" for="gender">Gender</label>
        <select id="gender" name="gender" class="form-control" required>
            <option value="Male" selected="${patient.gender().equals("Male")}">Male</option>
            <option value="Female" selected="${patient.gender().equals("Female")}">Female</option>
            <option value="Other" selected="${patient.gender().equals("Other")}">Other</option>
        </select>
    </div>

    <div class="form-group">
        <label class="form-label" for="aadharId">Aadhar ID</label>
        <input type="text" id="aadharId" name="aadharId" class="form-control" pattern="^[a-zA-Z0-9]{12}$" value="${patient.aadharId()}" required>
    </div>

    <div class="form-buttons">
        <button type="submit" id="saveButton" class="form-control"  disabled="${patient.getDeletedFlag()}">Save</button>
    </div>
</form>
