package com.projekat.digital_archive.service;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.IOException;

@Service
public class OcrService {

    @Value("${ocr.tesseract.datapath}")
    private String tessdataPath;

    @Value("${ocr.tesseract.language}")
    private String language;

    public String extractText(byte[] pdfBytes) throws IOException, TesseractException {

        StringBuilder extractedText = new StringBuilder();

        try (PDDocument document = Loader.loadPDF(pdfBytes)) {

            PDFRenderer renderer = new PDFRenderer(document);

            Tesseract tesseract = new Tesseract();

            tesseract.setDatapath(tessdataPath);
            tesseract.setLanguage(language);

            for (int page = 0; page < document.getNumberOfPages(); page++) {

                BufferedImage image = renderer.renderImageWithDPI(
                        page,
                        300,
                        ImageType.RGB
                );

                String pageText = tesseract.doOCR(image);

                extractedText.append(pageText).append("\n");
            }
        }

        return extractedText.toString().trim();
    }
}
