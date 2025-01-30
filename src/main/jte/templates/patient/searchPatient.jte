<form hx-get="/patients" hx-target="#mainPage" hx-swap="innerHTML">
    <table>
        <tr>
            <td class="form-group">
                <label class="form-label" for="namePattern">Name</label>
                <input type="text" id="namePattern" name="namePattern" maxlength="60">
            </td>
            <td class="form-group">
                <label class="form-label" for="gender">Gender</label>
                <select id="gender" name="gender" class="form-control">
                    <option value=""></option>
                    <option value="Male">Male</option>
                    <option value="Female">Female</option>
                    <option value="Other">Other</option>
                </select>
            </td>
            <td class="form-group">
                <label class="form-label" for="aadharIdPattern">Aadhar ID</label>
                <input type="text" id="aadharIdPattern" name="aadharIdPattern" class="form-control">
            </td>
            <td>
                <button type="submit" class="search-button">
                    <img src="images/search-icon.png" alt="Search patient">
                </button>
            </td>
            <td>
                <a href="/patients/addPatientForm" hx-get="/patients/addPatientForm" hx-target="#mainPage">Add New Patient</a>
            </td>
        </tr>
    </table>
</form>
