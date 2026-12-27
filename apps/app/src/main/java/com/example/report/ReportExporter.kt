package com.example.report

object ReportExporter {

    const val PDF_MIME = "application/pdf"

    const val CSV_MIME = "text/comma-separated-values"

    fun pdfFileName(): String {
        return "FinSight_Report_${System.currentTimeMillis()}.pdf"
    }

    fun csvFileName(): String {
        return "FinSight_Report_${System.currentTimeMillis()}.csv"
    }
}