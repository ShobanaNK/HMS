@import com.hms.poc.model.UIPage

@param UIPage page
@param String error
@param String details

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
</head>
<body>

<h1>${error}!</h1>

<%-- shows the details of the error--%>

${details}

</body>
</html>