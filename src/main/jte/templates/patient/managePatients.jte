<form hx-get="/patients" hx-target="#patientResponse" hx-swap="innerHTML">
    <table>
        <tr>
            <td style="width: 80%;">
                <table>
                    <tr>
                        <td class="form-group" style="width: 50%;">
                            <label class="form-label" for="includeDeleted">Include Deleted</label>
                            <input type="checkbox" name="includeDeleted" id="includeDeleted" value="true">
                        </td>
                        <td class="form-group" style="width: 50%;">
                            <label class="form-label" for="namePattern">Name</label>
                            <input type="text" id="namePattern" name="namePattern" maxlength="60">
                        </td>
                    </tr>
                    <tr>
                        <td class="form-group" style="width: 50%;">
                            <label class="form-label" for="gender">Gender</label>
                            <select id="gender" name="gender" class="form-control">
                                <option value=""></option>
                                <option value="Male">Male</option>
                                <option value="Female">Female</option>
                                <option value="Other">Other</option>
                            </select>
                        </td>
                        <td class="form-group" style="width: 50%;">
                            <label class="form-label" for="aadharIdPattern">Aadhar ID</label>
                            <input type="text" id="aadharIdPattern" name="aadharIdPattern" class="form-control">
                        </td>
                    </tr>
                    <tr>
                        <td class="form-buttons" colspan="2">
                            <button type="submit" class="form-control">List Patients</button>
                        </td>
                    </tr>
                </table>
            </td>
            <td style="width: 20%;">
                <button hx-get="/patients/addPatientForm" hx-target="#patientResponse" class="button">Add New Patient</button>
            </td>
        </tr>
    </table>
</form>

<div id="patientResponse">
    <!-- Dynamic content will load here -->
</div>