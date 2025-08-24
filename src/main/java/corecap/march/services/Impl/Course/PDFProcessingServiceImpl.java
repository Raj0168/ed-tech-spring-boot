package corecap.march.services.Impl.Course;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.springframework.stereotype.Service;

import corecap.march.services.Interfaces.Course.PDFProcessingService;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

@Service
public class PDFProcessingServiceImpl implements PDFProcessingService {

    @Override
    public byte[] extractPages(byte[] pdfBytes, int startPage, int endPage) {
        try (PDDocument originalDoc = PDDocument.load(new ByteArrayInputStream(pdfBytes));
                PDDocument extractedDoc = new PDDocument()) {

            int totalPages = originalDoc.getNumberOfPages();
            if (startPage < 1 || endPage > totalPages || startPage > endPage) {
                throw new IllegalArgumentException("Invalid page range specified.");
            }

            for (int i = startPage - 1; i < endPage; i++) {
                PDPage importedPage = originalDoc.getPage(i);
                extractedDoc.addPage(importedPage);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            extractedDoc.save(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error processing PDF pages: " + e.getMessage(), e);
        }
    }

    public byte[] downloadPdfBytes(String signedUrl) {
        try {
            URL url = new URL(signedUrl);
            System.out.println(signedUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            try (InputStream inputStream = connection.getInputStream();
                    ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                return outputStream.toByteArray();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error downloading PDF from signed URL", e);
        }
    }

}