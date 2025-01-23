@import java.util.List
@import com.hms.poc.model.InsuranceCompany

@param List<InsuranceCompany> insCmpList
@param String message
<script src="https://unpkg.com/htmx.org@1.9.12/dist/ext/json-enc.js"></script>
<h2>Manage Insurance Companies</h2>
<h3>Add New Insurance Company:</h3>
<form id="insCmpAddForm" hx-post="/insuranceCompanies" hx-target="#mainPage" hx-swap="innerHTML" hx-headers='{"Content-Type": "application/json"}' hx-ext='json-enc'>
    <table>
        <tr>
            <td class="form-group">
                <label class="form-label" for="name">Name</label>
                <input type="text" id="name" name="name" class="form-control" maxlength="200" required>
            </td>
            <td class="form-buttons">
                <button type="submit" id="saveButton" class="form-control">
                    Add
                </button>
            </td>
        </tr>
    </table>
</form>
<h3>Insurance Companies List:</h3>
<h5>${message}</h5>
<table border="1">
    <tbody>
    @for(InsuranceCompany insCmp : insCmpList)
    <tr>
        <td>
            <form id="insCmpForm${insCmp.id()}" hx-post="/insuranceCompanies/${insCmp.id()}" hx-target="#mainPage" hx-swap="innerHTML" hx-headers='{"Content-Type": "application/json"}' hx-ext='json-enc'>
                <table>
                    <tr>
                    <td class="form-group">
                        <label class="form-label" for="name">Name</label>
                        <input type="text" id="name" name="name" class="form-control" maxlength="200" value="${insCmp.name()}" required>
                    </td>
                    <td class="form-buttons">
                        <button type="submit" id="saveButton" class="form-control">
                            Update
                        </button>
                        <a href="/insuranceCompanies/${insCmp.id()}" hx-delete="/insuranceCompanies/${insCmp.id()}" hx-target="#mainPage" hx-swap="innerHTML">
                            Delete
                        </a>
                    </td>
                    </tr>
                </table>
            </form>
        </td>
    </tr>
    @endfor
    </tbody>
</table>