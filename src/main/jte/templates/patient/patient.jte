@import com.hms.poc.model.dto.PatientDto

@param PatientDto patient
@param String message
@param Boolean isUpdate
<h2>Patient Demographics: ${isUpdate? patient.name(): ""}</h2>
<br>
@if(isUpdate)
<a href="/patients/${patient.getId()}/patientInsurances" hx-get="/patients/${patient.getId()}/patientInsurances" hx-target="#patientDetails" hx-swap="innerHTML" class="oval-link">Insurance Details</a>
<a href="/patients/${patient.getId()}/patientHealthRecords" hx-get="/patients/${patient.getId()}/patientHealthRecords" hx-target="#mainPage">Navigate to Patient EHR details</a>
@endif
<script src="https://unpkg.com/htmx.org@1.9.12/dist/ext/json-enc.js"></script>
<div id="patientDetails">
<h5>${message}</h5>
<form id="patientForm" hx-post="${isUpdate ? "/patients/" + patient.getId() : "/patients"}" hx-target="#mainPage" hx-swap="innerHTML" hx-headers='{"Content-Type": "application/json"}' hx-ext='json-enc'>
 <table>
     <tr>
        <td class="form-group">
            <label class="form-label" for="name">Name</label>
            <input type="text" id="name" name="name" class="form-control" maxlength="60" value="${isUpdate ? patient.name(): ""}" required>
        </td>
         <td class="form-group">
             <label class="form-label" for="location">Location</label>
             <input type="text" id="location" name="location" class="form-control" maxlength="60" value="${isUpdate ? patient.location(): ""}" required>
         </td>

     </tr>
     <tr>
        <td class="form-group">
            <label class="form-label" for="gender">Gender</label>
            <select id="gender" name="gender" class="form-control" required>
                <option value="Male" selected="${isUpdate && patient.gender().equals("Male")}">Male</option>
                <option value="Female" selected="${isUpdate && patient.gender().equals("Female")}">Female</option>
                <option value="Other" selected="${isUpdate && patient.gender().equals("Other")}">Other</option>
            </select>
        </td>

         <td class="form-group">
             <label class="form-label" for="dob">Date of Birth (yyyy/MM/dd)</label>
             <input type="text" id="dob" name="dob" class="form-control" pattern="\d{4}/\d{2}/\d{2}" value="${isUpdate ? patient.dob(): ""}" placeholder="yyyy/MM/dd" required>
         </td>
     </tr>
     <tr>
         <td class="form-group">
             <label class="form-label" for="aadharId">Aadhar ID</label>
             <input type="text" id="aadharId" name="aadharId" class="form-control" pattern="^[a-zA-Z0-9]{12}$" value="${isUpdate ? patient.aadharId(): ""}" required>
         </td>
         <td class="form-group">
             <label class="form-label" for="abhaId">ABHA ID</label>
             <input type="text" id="abhaId" name="abhaId" class="form-control" pattern="^\d{14}$" value="${isUpdate ? patient.abhaId(): ""}">
         </td>
     </tr>
     <tr>
         <td colspan="2">
             <table>
                 <tr>
                     <td class="form-group" colspan="2">
                         <label class="form-label" for="address">Address</label>
                         <input type="text" id="address" name="address" class="form-control" maxlength="200" value="${isUpdate ? patient.address(): ""}">
                     </td>
                 </tr>
                 <tr>
                     <td class="form-group">
                         <label for="emailId">Email:</label>
                         <input type="email" id="emailId" name="emailId" value="${isUpdate ? patient.emailId(): ""}">
                         <small>Email must be a valid format (e.g., user@example.com).</small>
                     </td>
                     <td class="form-group">
                         <label for="phoneNumber">Phone Number (10 digits):</label>
                         <input type="text" id="phoneNumber" name="phoneNumber" pattern="^\d{10}$" value="${isUpdate ? patient.phoneNumber(): ""}" required>
                     </td>
                 </tr>
             </table>
         </td>
     </tr>
     <tr>
         <td colspan="2">
             <h4> Emergency Contact Details:</h4>
             <table>
                 <tr>
                     <td class="form-group">
                         <label class="form-label" for="emergencyContactName">Contact Name</label>
                         <input type="text" id="emergencyContactName" name="emergencyContactName" class="form-control" maxlength="60" value="${isUpdate ? patient.emergencyContactName(): ""}" required>
                     </td>
                     <td class="form-group">
                         <label class="form-label" for="emergencyRelation">Relationship to patient</label>
                         <select id="emergencyRelation" name="emergencyRelation" class="form-control" required>
                             <option value="Other" selected="${isUpdate && patient.emergencyRelation() != null && patient.emergencyRelation().equals("Other")}">Other</option>
                             <option value="Father" selected="${isUpdate && patient.emergencyRelation() != null && patient.emergencyRelation().equals("Father")}">Father</option>
                             <option value="Mother" selected="${isUpdate && patient.emergencyRelation() != null && patient.emergencyRelation().equals("Mother")}">Mother</option>
                             <option value="Spouse" selected="${isUpdate && patient.emergencyRelation() != null && patient.emergencyRelation().equals("Spouse")}">Spouse</option>
                             <option value="Sibling" selected="${isUpdate && patient.emergencyRelation() != null && patient.emergencyRelation().equals("Sibling")}">Sibling</option>
                             <option value="Children" selected="${isUpdate && patient.emergencyRelation() != null && patient.emergencyRelation().equals("Sibling")}">Children</option>
                             <option value="Guardian" selected="${isUpdate && patient.emergencyRelation() != null && patient.emergencyRelation().equals("Guardian")}">Guardian</option>
                         </select>
                     </td>
                 </tr>
                 <tr>
                     <td class="form-group">
                         <label for="emergencyEmailId">Email:</label>
                         <input type="email" id="emergencyEmailId" name="emergencyEmailId" value="${isUpdate ? patient.emergencyEmailId(): ""}">
                         <small>Email must be a valid format (e.g., user@example.com).</small>
                     </td>
                     <td class="form-group">
                         <label for="emergencyContactNumber">Phone Number (10 digits):</label>
                         <input type="text" id="emergencyContactNumber" name="emergencyContactNumber" pattern="^\d{10}$" value="${isUpdate ? patient.emergencyContactNumber(): ""}" required>
                     </td>
                 </tr>
             </table>
         </td>
     </tr>
     <tr>
        <td class="form-buttons" colspan="2">
            @if(!isUpdate || !patient.getDeletedFlag())
                <button type="submit" id="saveButton" class="form-control"  disabled="${isUpdate ? patient.getDeletedFlag() : false}">
                    ${isUpdate ? "Update" : "Add"}
                </button>
            @elseif(patient.getDeletedFlag())
            <label class="label-note"> *Patient deleted in system and cannot be updated.</label>
            @endif
            @if(isUpdate && !patient.getDeletedFlag())
                <button hx-delete="/patients/${patient.getId()}" hx-target="#mainPage" hx-swap="innerHTML" class="button">
                    Delete
                </button>
            @endif
        </td>
     </tr>
 </table>
</form>
</div>
