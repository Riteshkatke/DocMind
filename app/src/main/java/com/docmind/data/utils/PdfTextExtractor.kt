package com.docmind.data.utils

import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.File
import javax.inject.Inject

class PdfTextExtractor @Inject constructor() {
    fun extractByPage(file: File): List<String> {
        PDDocument.load(file).use { document ->
            val stripper = PDFTextStripper()
            return (1..document.numberOfPages).map { page ->
                stripper.startPage = page
                stripper.endPage = page
                stripper.getText(document).trim()
            }
        }
    }
}
