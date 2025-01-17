@import java.util.List
@import com.hms.poc.model.dto.PatientDto

@param List<PatientDto> patientList
@param String message
<h2>Patients List</h2>
    <h3>${message}</h3>
<table border="1">
    <thead>
    <tr>
        <th>Name</th>
        <th>Gender</th>
        <th>DOB</th>
        <th>Age</th>
        <th>AadharID</th>
        <th>deleted Flag</th>
    </tr>
    </thead>
    <tbody>
    @for(PatientDto patient : patientList)
    <tr>
        <td><a href="/patients/${patient.getId()}" hx-get="/patients/${patient.getId()}" hx-target="#response">${patient.name()}</a></td>
        <td>${patient.gender()}</td>
        <td>${patient.dob()}</td>
        <td>${patient.getAgeString()}</td>
        <td>${patient.aadharId()}</td>
        <td>${patient.getDeletedFlag()}</td>
    </tr>
    @endfor
    </tbody>
</table>
