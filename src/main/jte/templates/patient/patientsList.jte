@import java.util.List
@import com.hms.poc.model.PatientProjection

@param List<PatientProjection> patientList
@param String message
<h2>Patients List</h2>
    <h3>${message}</h3>
<table border="1">
    <thead>
    <tr>
        <th>Name</th>
        <th>Gender</th>
        <th>Age</th>
        <th>AadharID</th>
        <th>deleted Flag</th>
    </tr>
    </thead>
    <tbody>
    @for(PatientProjection patient : patientList)
    <tr>
        <td><a href="/patients/${patient.id()}" hx-get="/patients/${patient.id()}" hx-target="#patientResponse">${patient.name()}</a></td>
        <td>${patient.gender()}</td>
        <td>${patient.getAgeString()}</td>
        <td>${patient.aadharId()}</td>
        <td>${patient.getDeletedFlag()}</td>
    </tr>
    @endfor
    </tbody>
</table>
