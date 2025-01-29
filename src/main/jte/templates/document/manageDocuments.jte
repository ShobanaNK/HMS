@import java.util.List

@param List<String> files
@param String message
<h5>${message}</h5>
<div>
    <form method="POST" enctype="multipart/form-data" action="/patients/1/patientDocuments">
        <table>
            <tr><td>File to upload:</td><td><input type="file" name="file" /></td></tr>
            <tr><td></td><td><input type="submit" value="Upload" /></td></tr>
        </table>
    </form>
</div>

<div>
    <ul>
        @for(String file : files)
        <li>
           <a href="${file}"> ${file} </a>
        </li>
        @endfor
    </ul>
</div>

</body>
</html>