package com.example.report

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.data.TransactionEntity
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfExporter {

    fun export(
        context: Context,
        uri: Uri,
        transactions: List<TransactionEntity>,
        income: Double,
        expense: Double,
        savings: Double,
        healthScore: Int,
        persona: String
    ): Boolean {

        return try {

            val document = PdfDocument()

            val pageInfo =
                PdfDocument.PageInfo.Builder(
                    595,
                    842,
                    1
                ).create()

            val page = document.startPage(pageInfo)

            val canvas = page.canvas

            val titlePaint = Paint().apply {
                textSize = 22f
                isFakeBoldText = true
                color = Color.BLACK
            }

            val headingPaint = Paint().apply {
                textSize = 16f
                isFakeBoldText = true
                color = Color.DKGRAY
            }

            val normalPaint = Paint().apply {
                textSize = 13f
                color = Color.BLACK
            }

            var y = 50

            canvas.drawText(
                "FinSight AI Financial Report",
                40f,
                y.toFloat(),
                titlePaint
            )

            y += 40

            val date =
                SimpleDateFormat(
                    "dd MMM yyyy",
                    Locale.getDefault()
                ).format(Date())

            canvas.drawText(
                "Generated : $date",
                40f,
                y.toFloat(),
                normalPaint
            )

            y += 40

            canvas.drawText(
                "Financial Summary",
                40f,
                y.toFloat(),
                headingPaint
            )

            y += 30

            canvas.drawText(
                "Income : RM %.2f".format(income),
                40f,
                y.toFloat(),
                normalPaint
            )

            y += 22

            canvas.drawText(
                "Expense : RM %.2f".format(expense),
                40f,
                y.toFloat(),
                normalPaint
            )

            y += 22

            canvas.drawText(
                "Savings : RM %.2f".format(savings),
                40f,
                y.toFloat(),
                normalPaint
            )

            y += 22

            canvas.drawText(
                "Health Score : $healthScore",
                40f,
                y.toFloat(),
                normalPaint
            )

            y += 22

            canvas.drawText(
                "Financial Persona : $persona",
                40f,
                y.toFloat(),
                normalPaint
            )

            y += 40

            canvas.drawText(
                "Transactions",
                40f,
                y.toFloat(),
                headingPaint
            )

            y += 30

            transactions.forEach {

                canvas.drawText(
                    "${it.dateStr} | ${it.name} | ${it.category} | ${it.type} | RM %.2f".format(it.amount),
                    40f,
                    y.toFloat(),
                    normalPaint
                )

                y += 20

                if (y > 790) return@forEach
            }

            document.finishPage(page)

            val out: OutputStream? =
                context.contentResolver.openOutputStream(uri)

            document.writeTo(out)

            out?.flush()

            out?.close()

            document.close()

            true

        } catch (e: Exception) {

            e.printStackTrace()

            false
        }
    }
}