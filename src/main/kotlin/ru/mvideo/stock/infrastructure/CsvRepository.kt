package ru.mvideo.stock.infrastructure

import org.slf4j.LoggerFactory
import ru.mvideo.stock.domain.Arrival
import ru.mvideo.stock.domain.Operation
import ru.mvideo.stock.domain.Sale
import java.io.File

class CsvRepository {
    private val logger = LoggerFactory.getLogger(CsvRepository::class.java)

    fun readOperations(file: File): List<Operation> {
        val operations = mutableListOf<Operation>()

        file.useLines { lines ->
            lines.drop(1).forEach { line ->
                if (line.isNotBlank()) {
                    val parts = line.split(';')
                    try {
                        if (parts.size >= 2) {
                            val groupId = parts[0].trim()
                            val productId = if (parts.size >= 3) parts[1].trim() else ""

                            val amountStr = if (parts.size >= 3) parts[2].trim() else parts[1].trim()
                            val amount = amountStr.toLong()

                            if (productId.isEmpty()) {
                                operations.add(Sale(groupId,amount))
                            } else {
                                operations.add(Arrival(groupId,productId, amount))
                            }
                        } else {
                            logger.warn("Строка пропущена: недостаточно столбцов (${parts.size}) -> $line")
                        }
                    } catch (_: NumberFormatException) {
                        logger.warn("Строка пропущена: ошибка парсинга числа -> $line")
                    }
                }
            }
        }

        return operations
    }

    fun writeStock(file: File, rows: List<List<String>>) {
        file.bufferedWriter().use { writer ->
            rows.forEach { row ->
                writer.write(row.joinToString(";"))
                writer.newLine()
            }
        }
        logger.info("Результат успешно записан в файл: ${file.absolutePath}")
    }
}