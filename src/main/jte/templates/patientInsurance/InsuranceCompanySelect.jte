@import java.util.List
@import com.hms.poc.model.InsuranceCompany

@param List<InsuranceCompany> InsuranceCompanies
@param Long companyId
@param String message
<label class="form-label" for="insuranceCompanyId">Company</label>
<br><span class="label-note">${message}</span>
<select id="insuranceCompanyId" name="insuranceCompanyId" class="form-control" required>
    @for(InsuranceCompany insCmp : InsuranceCompanies)
    <option value="${insCmp.id()}" selected="${companyId.equals(insCmp.id())}">${insCmp.name()}</option>
    @endfor
</select>
<button hx-get="/insuranceCompanies/addCompanyForm" hx-target="#addCompany" hx-swap="innerHTML" class="button">
    Add New
</button>