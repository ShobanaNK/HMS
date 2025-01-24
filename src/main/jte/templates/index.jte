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
    <a href="/" class="oval-link">Home</a>
    <a href="/insuranceCompanies" hx-get="/insuranceCompanies" hx-target="#mainPage" hx-swap="innerHTML" class="oval-link">Manage Insurance Companies</a>
    <a href="/loadPatientManagement" hx-get="/loadPatientManagement" hx-target="#mainPage" hx-swap="innerHTML" class="oval-link">Manage Patients</a>
</div>
<div id="mainPage">
    <!-- dynamically loaded as per the user click. By default, load a home page-->
</div>
</body>
</html>
