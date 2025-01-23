@import com.hms.poc.model.UIPage

@param UIPage page
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, user-scalable=no, initial-scale=1.0, maximum-scale=1.0, minimum-scale=1.0">
    <meta http-equiv="X-UA-Compatible" content="ie=edge">
    @if(!page.description().isEmpty())
    <meta name="description" content="${page.description()}">
    @endif
    <title>${page.title()}</title>
    <script src="https://unpkg.com/htmx.org"></script>
    <link rel="stylesheet" href="/css/styles.css">
</head>
<body>
<h1>HMS</h1>
<div class="admin_activities">
    <a href="/">Home</a>
    <a href="/insuranceCompanies" hx-get="/insuranceCompanies" hx-target="#mainPage" hx-swap="innerHTML">Manage Insurance Companies</a>
</div>
<div id="mainPage">
    <!-- the entire form below with the response div tag could be moved to a separate template-->
    <form hx-get="/patients" hx-target="#response" hx-swap="innerHTML">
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
        <button hx-get="/patients/addPatientForm" hx-target="#response" class="button">Add New Patient</button>
            </td>
            </tr>
        </table>
    </form>

    <div id="response">
        <!-- Dynamic content will load here -->
    </div>
</div>
</body>
</html>
