package corecap.march.services.Interfaces.Course;

public interface PDFProcessingService {
    byte[] extractPages(byte[] pdfBytes, int startPage, int endPage);

    byte[] downloadPdfBytes(String signedUrl);
}
