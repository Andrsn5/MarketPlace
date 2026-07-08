package ru.mvideo.stock.service

import org.slf4j.LoggerFactory
import ru.mvideo.stock.domain.Arrival
import ru.mvideo.stock.domain.Operation
import ru.mvideo.stock.domain.Sale
import java.util.TreeMap

class StockService {
    private val logger = LoggerFactory.getLogger(StockService::class.java)
    private val stock = mutableMapOf<String, TreeMap<String, Long>>()

    companion object {
        const val OVERDRAFT_PRODUCT_ID = "OUT_OF_STOCK_OVERDRAFT"
    }

    fun calculate(operations: List<Operation>): List<List<String>> {
        for (operation in operations) {
            when (operation) {
                is Arrival -> handleArrival(operation)
                is Sale -> handleSale(operation)
            }
        }

        return buildResult()
    }

    private fun handleArrival(arrival: Arrival) {
        val groupStock = stock.getOrPut(arrival.groupId) {TreeMap()}
        val currentAmount = groupStock.getOrDefault(arrival.productId, 0L)
        groupStock[arrival.productId] =currentAmount + arrival.amount
    }

    private fun handleSale(sale: Sale) {
        var remSale = sale.amount
        val groupStock = stock.getOrPut(sale.groupId) { TreeMap() }

        for ((productId, amount) in groupStock) {
            if (remSale <= 0) break
            if (amount > 0 && productId != OVERDRAFT_PRODUCT_ID) {
                val deductAmount = minOf(amount, remSale)
                groupStock[productId] = amount - deductAmount
                remSale -= deductAmount
            }
        }
        if (remSale > 0) {
            val currentOverdraft = groupStock.getOrDefault(OVERDRAFT_PRODUCT_ID, 0L)
            groupStock[OVERDRAFT_PRODUCT_ID]= currentOverdraft - remSale
        }
    }


    private fun buildResult(): List<List<String>> {
        val result = mutableListOf<List<String>>()
        for ((groupId, groupStock) in stock) {
            for ((productId, amount) in groupStock) {
                result.add(listOf(groupId, productId, amount.toString()))
            }
        }
        logger.info("Расчет завершен. Сформировано ${result.size} записей остатков.")
        return result
    }
}
