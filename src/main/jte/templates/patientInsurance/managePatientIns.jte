@import java.util.List
@import com.hms.poc.model.PatientInsurance
@import com.hms.poc.model.InsuranceCompany

@param List<PatientInsurance> patientInsList
@param String message
@param List<InsuranceCompany> InsuranceCompanies
@param Long patientId
<h3>Patient Insurances:</h3>
<a href="/patients/${patientId}" hx-get="/patients/${patientId}" hx-target="#mainPage" hx-swap="innerHTML">Navigate to Demographics Home</a>
<h5>${message}</h5>
<table border="1">
    <tbody>
    <tr>
    @for(PatientInsurance patientIns : patientInsList)

        <td>
            Insurance Type: ${patientIns.insuranceType()}<br>
            @for(InsuranceCompany insuranceCompany : InsuranceCompanies)
                @if(patientIns.insuranceCompanyId().equals(insuranceCompany.id()))
                    Insurance Company: ${insuranceCompany.name()}
                @endif
            @endfor
            <a href="/patients/${patientId}/patientInsurances/${patientIns.id()}" hx-get="/patients/${patientIns.patientId()}/patientInsurances/${patientIns.id()}" hx-target="#patientInsuranceResponse" hx-swap="innerHTML">Policy Number: ${patientIns.policyNumber()}</a><br>
            Group Number: ${patientIns.groupNumber()}<br>
            Subscriber Id: ${patientIns.subscriberId()}<br>
            Effective Date: ${patientIns.effectiveDate()}<br>
            Expiration Date: ${patientIns.expirationDate()}<br>
            <button hx-delete="/patients/${patientId}/patientInsurances/${patientIns.id()}" hx-target="#patientDetails" hx-swap="innerHTML" class="button">
                Delete
            </button>
        </td>

    @endfor
    </tr>
    <tr>
        <td colspan="2">
            <button hx-get="/patients/${patientId}/patientInsurances/addPatientInsuranceForm" hx-target="#patientInsuranceResponse" hx-swap="innerHTML" class="button" disabled="${patientInsList.size() >= 2? true : false}">Add New Patient Insurance</button>
            <label class="label-note"> *Maximum of only 2 patient insurances allowed.</label>
        </td>
    </tr>
    </tbody>
</table>


    <div id="patientInsuranceResponse">
        <!-- Add and edit insurances gets loaded here-->
    </div>