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

<form hx-get="/patients" hx-target="#response" hx-swap="innerHTML">
    <table>
        <tr>
        <td>
    <div class="form-group">
        <label class="form-label" for="includeDeleted">Include Deleted</label>
        <input type="checkbox" name="includeDeleted" id="includeDeleted" value="true">
    </div>
        </td>
        <td>
    <div class="form-buttons">
        <button type="submit" class="form-control">List Patients</button>
    </div>
        </td>
        <td>
    <button hx-get="/patients/addPatientForm" hx-target="#response" class="button">Add New Patient</button>
        </td>
        </tr>
    </table>
</form>
<div id="response">
    <!-- Dynamic content will load here -->
</div>
</body>
</html>
