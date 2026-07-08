package ru.mvideo.stock

import mu.KotlinLogging

private val logger = KotlinLogging.logger {}

fun main(args: Array<String>) {
    logger.info { "Запуск системы расчета остатков ..." }
    
    if (args.size < 2) {
        logger.error { "Ошибка: необходимо передать пути к входному и выходному файлам." }
        logger.error { "Использование: java -jar app.jar <input.csv> <output.csv>" }
        System.exit(1)
    }

    val inputFilePath = args[0]
    val outputFilePath = args[1]

    logger.info { "Входной файл: $inputFilePath" }
    logger.info { "Выходной файл: $outputFilePath" }

}
