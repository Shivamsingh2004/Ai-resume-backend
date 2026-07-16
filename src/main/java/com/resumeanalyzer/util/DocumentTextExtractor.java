package com.resumeanalyzer.util;

import com.resumeanalyzer.exception.StorageException;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@Slf4j
@Component
public class DocumentTextExtractor {

    private static final String PDF_CONTENT_TYPE = "application/pdf";
    private static final String DOCX_CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    public String extractText(byte[] fileData, String contentType) {
        return switch (contentType) {
            case PDF_CONTENT_TYPE -> extractFromPdf(fileData);
            case DOCX_CONTENT_TYPE -> extractFromDocx(fileData);
            default -> throw new StorageException("Unsupported content type for text extraction: " + contentType);
        };
    }

    private String extractFromPdf(byte[] fileData) {
        try (PDDocument document = Loader.loadPDF(fileData)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            log.debug("Extracted {} characters from PDF document", text.length());
            return text.trim();
        } catch (IOException ex) {
            log.error("Failed to extract text from PDF: {}", ex.getMessage());
            throw new StorageException("Failed to read PDF content", ex);
        }
    }

    private String extractFromDocx(byte[] fileData) {
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(fileData);
             XWPFDocument document = new XWPFDocument(inputStream);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {

            String text = extractor.getText();
            log.debug("Extracted {} characters from DOCX document", text.length());
            return text.trim();
        } catch (IOException ex) {
            log.error("Failed to extract text from DOCX: {}", ex.getMessage());
            throw new StorageException("Failed to read DOCX content", ex);
        }
    }
}
