@import com.hms.poc.model.dto.PatientDto

@param PatientDto patient
@param String message
<!DOCTYPE html>
<html>
<head>
    <title>View/Edit Patient Information</title>
    <script src="https://unpkg.com/htmx.org"></script>
    <style>
        .form-group {
            margin-bottom: 1em;
        }
        .form-label {
            display: block;
            margin-bottom: 0.5em;
        }
        .form-control {
            width: 100%;
            padding: 0.5em;
            box-sizing: border-box;
        }
        .form-buttons {
            margin-top: 1em;
        }
    </style>
</head>
<body>
<h1>View/Edit Patient Information - ${patient.name()}</h1>
<h3>${message}</h3>
<form id="patientForm" hx-put="/patients/${patient.getId()}" hx-target="#response" hx-swap="innerHTML" hx-trigger="click">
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
            <option value="Male" selected="${patient.gender() == "Male"}">Male</option>
            <option value="Female" selected="${patient.gender() == "Female"}">Female</option>
            <option value="Other" selected="${patient.gender() == "Other"}">Other</option>
        </select>
    </div>

    <div class="form-group">
        <label class="form-label" for="aadharId">Aadhar ID</label>
        <input type="text" id="aadharId" name="aadharId" class="form-control" pattern="\d{12}" value="${patient.aadharId()}" required>
    </div>

    <div class="form-buttons">
        <button type="button" class="form-control" onclick="window.location='/patients'">Cancel</button>
        <button type="submit" id="saveButton" class="form-control"  disabled="${patient.getDeletedFlag()}">Save</button>
    </div>
</form>

<script>
    document.getElementById("patientForm").addEventListener("htmx:configRequest", function(event) {
        const formData = new FormData(event.target);
        const jsonData = Object.fromEntries(formData.entries());

        event.detail.headers['Content-Type'] = 'application/json';
        event.detail.body = JSON.stringify(jsonData);
    });
</script>
</body>
</html>
