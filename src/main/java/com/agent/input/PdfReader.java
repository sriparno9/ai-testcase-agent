package com.agent.input;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBufferedFile;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class PdfReader {
    public String readPdf(String filePath) throws Exception {
        try (PDDocument document = Loader.loadPDF(new RandomAccessReadBufferedFile(filePath))) {
            return new PDFTextStripper().getText(document);
        }
    }
}