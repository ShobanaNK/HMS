package com.hms.poc.service;

import com.hms.poc.repository.PatientDocumentRepository;
import com.hms.poc.service.common.FileStorageService;
import com.hms.poc.utilities.Exceptions.HMSFileProcessingException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.tika.Tika;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

@Service
public class DocumentService {

    private final PatientDocumentRepository patientDocumentRepository;
    private final Logger logger = LoggerFactory.getLogger(DocumentService.class);
    private static final Tika tika = new Tika();

    @Autowired
    public DocumentService(PatientDocumentRepository patientDocumentRepository, FileStorageService fileStorageService) {
        this.patientDocumentRepository = patientDocumentRepository;
    }

    /**
     * Initiates the  processing of stored file.
     * The stored files are scanned files - image or pdf files.
     * @param filePath
     * @return
     */
    public Boolean processFile(Path filePath) {
        // Extract text
        logger.info(String.format("Begining processing %s", filePath.getFileName()));
        File file = filePath.toFile();
        try {
            String fileType = tika.detect(file);
            String extractedText;
            if (fileType.equals("application/pdf")) {
                extractedText = extractTextFromPDF(file);
            } else if (fileType.startsWith("image/")) {
                extractedText = extractTextFromImage(file);
            } else {
                throw new IllegalArgumentException("Unsupported file type: " + fileType);
            }
            logger.info("Extracted Text");
            logger.info(extractedText);

            // form/get MetaData from text


            // Save in DB.
        } catch (IOException ex) {
            throw new HMSFileProcessingException(filePath.toString()+ ex);
        }
        return true;
    }

    /**
     * Extracts texts as image and applies OCR on the images.
     * @param file
     * @return
     * @throws IOException
     */
    private String extractTextFromPDF(File file) throws IOException {
        logger.info("extracting from pdf.");
        PDDocument document = PDDocument.load(file);

        // Also look for images.
        logger.info("Renders pdf pages as image and applying OCR on the image");
        PDFRenderer pdfRenderer = new PDFRenderer(document);

        // Initialize Tesseract OCR
        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath("C:\\Users\\snksh\\AppData\\Local\\Programs\\Tesseract-OCR\\tessdata");


        String extractedText = "";
        // Loop through all pages in the PDF
        for (int pageIndex = 0; pageIndex < document.getNumberOfPages(); pageIndex++) {
            // Render the page as an image
            BufferedImage image = pdfRenderer.renderImage(pageIndex);

            try {
                // Perform OCR on the image
                String result = tesseract.doOCR(image);
                extractedText += result;
            }  catch (TesseractException e) {
                throw new RuntimeException("Error during OCR processing:" + file.getCanonicalPath(), e);
            }
        }
        return extractedText;
    }

    private String extractTextFromImage(File file) throws IOException {
        logger.info("Extracting from image using.");
        ITesseract tesseract = new Tesseract();
        tesseract.setDatapath("C:\\Users\\snksh\\AppData\\Local\\Programs\\Tesseract-OCR\\tessdata"); // TO DO: TESSDATA_PREFIX env need to be set after installing tesseract in machine - https://github.com/UB-Mannheim/tesseract/wiki

        try {
            BufferedImage image = ImageIO.read(file);
            return tesseract.doOCR(image);
        } catch (TesseractException e) {
            throw new RuntimeException("Error during OCR processing:" + file.getCanonicalPath(), e);
        }
    }
}
