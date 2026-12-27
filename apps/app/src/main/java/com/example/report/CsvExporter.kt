package com.example.report

import android.content.Context
import android.net.Uri
import com.example.data.TransactionEntity
import java.io.OutputStreamWriter

object CsvExporter {

    fun export(
        context: Context,
        uri: Uri,
        transactions: List<TransactionEntity>
    ): Boolean {

        return try {

            val output =
                context.contentResolver
                    .openOutputStream(uri)

            val writer =
                OutputStreamWriter(output)

            writer.append(
                "Name,Category,Type,Amount,Date,Notes\n"
            )

            transactions.forEach {

                writer.append(
                    "${it.name}," +
                    "${it.category}," +
                    "${it.type}," +
                    "${it.amount}," +
                    "${it.dateStr}," +
                    "\"${it.notes}\"\n"
                )
            }

            writer.flush()
            writer.close()

            true

        } catch (e: Exception) {

            e.printStackTrace()

            false
        }
    }
}