package ru.mvideo.stock

import org.slf4j.LoggerFactory
import ru.mvideo.stock.infrastructure.CsvRepository
import ru.mvideo.stock.service.StockService
import java.io.File
import kotlin.system.exitProcess

fun main(args: Array<String>) {
    val logger = LoggerFactory.getLogger("Main")

    if (args.size != 2) {
        logger.error("Ошибка аргументов. Использование: java -jar stock-calculator.jar <input.csv> <output.csv>")
        exitProcess(1)
    }

    val inputFile = File(args[0])
    val outputFile = File(args[1])

    if (!inputFile.exists()) {
        logger.error("Входной файл не найден: ${inputFile.absolutePath}")
        exitProcess(1)
    }

    logger.info("Запуск программы. Входной файл: ${inputFile.name}, Выходной файл: ${outputFile.name}")

    try {
        val repository = CsvRepository()
        val service = StockService()

        val operations = repository.readOperations(inputFile)
        val resultRows = service.calculate(operations)
        repository.writeStock(outputFile, resultRows)
        
        logger.info("Обработка успешно завершена.")
    } catch (e: Exception) {
        logger.error("Произошла непредвиденная ошибка при обработке: ${e.message}", e)
        exitProcess(1)
    }
}
