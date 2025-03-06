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
<div id="patientFilters"
     hx-get="/loadPatientFilters"
     hx-trigger="load"
     hx-target="#patientFilters"
     hx-swap="innerHTML"
    class="top-right-box">
    Loading...
</div>
<div id="mainPage"
     hx-get="/patients"
     hx-trigger="load"
     hx-target="#mainPage"
     hx-swap="innerHTML"
    class="main-page">
    <!-- dynamically loaded as per the user click in patient filters. By default, load a home page which is patient list for now -->
    Loading...
</div>
</body>
</html>
