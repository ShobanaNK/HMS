@import com.hms.poc.model.PatientInsurance
@import java.util.List
@import com.hms.poc.model.InsuranceCompany

@param PatientInsurance patientInsurance
@param List<InsuranceCompany> InsuranceCompanies
@param Long patientId
@param String message
@param Boolean isUpdate
<h2>${isUpdate ? "View/Edit" : "Add"} Patient Insurance: ${isUpdate ? patientInsurance.insuranceType() : ""}</h2>
<h5>${message}</h5>
<script src="https://unpkg.com/htmx.org@1.9.12/dist/ext/json-enc.js"></script>
<form id="patientInsForm" hx-post="${isUpdate ? "patients/" + patientId + "/patientInsurances/" + patientInsurance.id() : "patients/" + patientId + "/patientInsurances" }" hx-target="#patientDetails" hx-swap="innerHTML" hx-headers='{"Content-Type": "application/json"}' hx-ext='json-enc'>
 <table>
     <tr>
        <td class="form-group">

            <label class="form-label" for="insuranceType">Type</label>
            <select id="insuranceType" name="insuranceType" class="form-control" required>
                <option value="Primary" selected="${isUpdate && patientInsurance.insuranceType().equals("Primary")}">Primary</option>
                <option value="Secondary" selected="${isUpdate && patientInsurance.insuranceType().equals("Secondary")}">Secondary</option>
            </select>
        </td>
         <td class="form-group" colspan="2">
             <div id="addCompany">
            <label class="form-label" for="insuranceCompanyId">Company</label>
                 <select id="insuranceCompanyId" name="insuranceCompanyId" class="form-control" required>
                     @for(InsuranceCompany insCmp : InsuranceCompanies)
                     <option value="${insCmp.id()}" selected="${isUpdate && patientInsurance.insuranceCompanyId().equals(insCmp.id())}">${insCmp.name()}</option>
                     @endfor
                 </select>
                 <button hx-get="/insuranceCompanies/addCompanyForm" hx-target="#addCompany" hx-swap="innerHTML" class="button" action="AddFromPatientIns">
                     Add New Company
                 </button>
             </div>
         </td>
     </tr>
     <tr>
         <td class="form-group">
             <label class="form-label" for="policyNumber">Policy Number</label>
             <input type="text" id="policyNumber" name="policyNumber" class="form-control" maxlength="60" value="${isUpdate ? patientInsurance.policyNumber(): ""}" required>
         </td>
         <td class="form-group">
             <label class="form-label" for="groupNumber">Group Number</label>
             <input type="text" id="groupNumber" name="groupNumber" class="form-control" maxlength="60" value="${isUpdate ? patientInsurance.groupNumber(): ""}">
         </td>
         <td class="form-group">
             <label class="form-label" for="subscriberId">Subscriber Id</label>
             <input type="text" id="subscriberId" name="subscriberId" class="form-control" maxlength="60" value="${isUpdate ? patientInsurance.subscriberId(): ""}">
         </td>
     </tr>
     <tr>
         <td colspan="3">
            <table>
                <tr>
                    <td class="form-group">
                        <label class="form-label" for="effectiveDate">Effective Date (yyyy/MM/dd)</label>
                        <input type="text" id="effectiveDate" name="effectiveDate" class="form-control" pattern="\d{4}/\d{2}/\d{2}" value="${isUpdate ? patientInsurance.effectiveDate(): ""}" placeholder="yyyy/MM/dd" required>
                    </td>
                    <td class="form-group">
                        <label class="form-label" for="expirationDate">Expiration Date (yyyy/MM/dd)</label>
                        <input type="text" id="expirationDate" name="expirationDate" class="form-control" pattern="\d{4}/\d{2}/\d{2}" value="${isUpdate ? patientInsurance.expirationDate(): ""}" placeholder="yyyy/MM/dd" required>
                    </td>
                </tr>
         </table>
         </td>
     </tr>
     <tr>
        <td class="form-buttons" colspan="2">
            @if(!isUpdate || !patientInsurance.getDeletedFlag())
                <button type="submit" id="saveButton" class="form-control"  disabled="${isUpdate ? patientInsurance.getDeletedFlag() : false}">
                    ${isUpdate ? "Update" : "Add"}
                </button>
            @elseif(patientInsurance.getDeletedFlag())
                Note: Patient Insurance deleted in system and cannot be updated.
            @endif
            @if(isUpdate && !patientInsurance.getDeletedFlag())
                <button hx-delete="/patients/${patientInsurance.patientId()}/patientInsurances/${patientInsurance.id()}" hx-target="#patientDetails" hx-swap="innerHTML" class="button">
                    Delete
                </button>
            @endif
        </td>
     </tr>
 </table>
</form>
