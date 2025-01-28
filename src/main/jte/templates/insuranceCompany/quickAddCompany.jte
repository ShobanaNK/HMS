<form id="insCmpAddForm" hx-post="/insuranceCompanies/quickAdd" hx-target="#addCompany" hx-swap="innerHTML" hx-headers='{"Content-Type": "application/x-www-form-urlencoded"}' enctype="application/x-www-form-urlencoded">
    <table>
        <tr>
            <td class="form-group">
                <label class="form-label" for="name">Insurance Company Name</label>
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