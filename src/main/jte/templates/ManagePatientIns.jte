@import java.util.List
@import com.hms.poc.model.PatientInsurance

@param List<PatientInsurance> patientInsList
@param PatientInsurance patientInsurance
@param String message

<h3>Patient Insurances:</h3>
<h5>${message}</h5>
<table border="1">
    <tbody>
    @for(PatientInsurance patientIns : patientInsList)
    <!-- list is table with company name and policy number (as link) and deleted flag -->
    <!-- upon clicking the policy number navigate to patientInsurance just below for update -->
    <!-- Primary Firts and highlighted. Only one primary -->
    <tr>
        <td>

        </td>
    </tr>
    @endfor
    </tbody>
</table>


    <div class="patientInsuranceResponse">
        <!-- Add and edit insurances gets loaded here-->
    </div>