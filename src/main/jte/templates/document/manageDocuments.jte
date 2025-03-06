@import java.util.List

@param List<String> files
@param String message
@param Long patientId
<div id="patientDocuments">
<h3>Patient Documents:</h3>
<h5>${message}</h5>

    <form hx-post="/patients/${patientId}/patientDocuments"
          hx-encoding="multipart/form-data"
          hx-target="#patientDocuments"
          hx-swap="innerHTML">
        <table>
            <tr><td>File to upload:</td><td><input type="file" name="file" /></td></tr>
            <tr><td colspan="2"><button type="submit" value="Upload">Upload</button></td></tr>
        </table>
    </form>



    <ul>
        @for(String file : files)
        <li>
           <a href="${file}"> ${file} </a>
        </li>
        @endfor
    </ul>

</div>