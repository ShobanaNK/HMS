package com.hms.poc.controller;

import com.hms.poc.controller.common.HMSController;
import com.hms.poc.service.DocumentService;
import com.hms.poc.service.common.FileStorageService;
import com.hms.poc.utilities.constants.ViewConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/patients/{patientId}/patientDocuments")
public class DocumentController extends HMSController{

    private final ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();
    private final FileStorageService fileStorageService;
    private final DocumentService documentService;
    private final Logger logger = LoggerFactory.getLogger(DocumentController.class);

    @Value("${spring.profiles.active:dev2}")  // Default to 'dev' if profile is not set
    private String activeProfile;

    @Autowired
    public DocumentController(FileStorageService fileStorageService, DocumentService documentService) {
        this.fileStorageService = fileStorageService;
        this.documentService = documentService;
    }

    @GetMapping
    public String listUploadedFiles(@PathVariable Long patientId, Model model) throws IOException {
        model.addAttribute("patientId", patientId);
        model.addAttribute("files", fileStorageService.loadAll(patientId).map(
                        path -> MvcUriComponentsBuilder.fromMethodName(DocumentController.class,
                                "serveFile", patientId, path.getFileName().toString()).build().toUri().toString())
                .collect(Collectors.toList()));

        return ViewConstants.MANAGE_DOCUMENT.getDescription();
    }

    @GetMapping("/{filename:.+}")
    @ResponseBody
    public ResponseEntity<Resource> serveFile(@PathVariable Long patientId, @PathVariable String filename) {

        Resource file = fileStorageService.loadAsResource(patientId, filename);

        if (file == null)
            return ResponseEntity.notFound().build();

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + file.getFilename() + "\"").body(file);
    }

    @PostMapping
    public String handleFileUpload(@PathVariable Long patientId,
                                   @RequestParam("file") MultipartFile file,
                                   RedirectAttributes redirectAttributes) {

        Path storedFile = fileStorageService.storeInLocal(patientId, file);
        logger.info(String.format("(%s)File uploaded successfully: %s", activeProfile, file.getName()));
        logger.info("Initiating background processing of file: " + file.getName());
        if ("dev".equalsIgnoreCase(activeProfile)) {
            documentService.processFile(storedFile);
        } else {
            executorService.submit(() -> documentService.processFile(storedFile));
        }
        redirectAttributes.addFlashAttribute("message",
                "You successfully uploaded " + file.getOriginalFilename() + "!");

        return "redirect:/patients/" + patientId +"/patientDocuments";
    }
}