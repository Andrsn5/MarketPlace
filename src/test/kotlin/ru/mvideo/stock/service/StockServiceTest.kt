package ru.mvideo.stock.service

import org.junit.jupiter.api.Test
import ru.mvideo.stock.domain.Arrival
import ru.mvideo.stock.domain.Sale
import kotlin.test.assertEquals

class StockServiceTest {

    @Test
    fun `should add stock on arrival`() {
        val service = StockService()
        val operations = listOf(
            Arrival("group1", "prod-a", 100),
            Arrival("group1", "prod-a", 50)
        )

        val result = service.calculate(operations)

        assertEquals(1, result.size)
        assertEquals(listOf("group1", "prod-a", "150"), result[0])
    }

    @Test
    fun `should deduct from highest rank first`() {
        val service = StockService()
        val operations = listOf(
            Arrival("group1", "prod-b", 100), // Меньший ранг (буква b)
            Arrival("group1", "prod-a", 100), // Высший ранг (буква a)
            Sale("group1", 50)
        )

        val result = service.calculate(operations)

        // Ожидаем, что prod-a уменьшится на 50, а prod-b останется 100
        val prodA = result.find { it[1] == "prod-a" }
        val prodB = result.find { it[1] == "prod-b" }

        assertEquals("50", prodA?.get(2))
        assertEquals("100", prodB?.get(2))
    }

    @Test
    fun `should cascade sale to next rank when highest rank is depleted`() {
        val service = StockService()
        val operations = listOf(
            Arrival("group1", "prod-b", 100),
            Arrival("group1", "prod-a", 50),
            Sale("group1", 80) // 50 спишется с prod-a, 30 спишется с prod-b
        )

        val result = service.calculate(operations)

        val prodA = result.find { it[1] == "prod-a" }
        val prodB = result.find { it[1] == "prod-b" }

        assertEquals("0", prodA?.get(2))
        assertEquals("70", prodB?.get(2))
    }

    @Test
    fun `should create overdraft when sale exceeds total stock`() {
        val service = StockService()
        val operations = listOf(
            Arrival("group1", "prod-a", 50),
            Sale("group1", 80) // Пытаемся продать 80, хотя есть только 50
        )

        val result = service.calculate(operations)

        val prodA = result.find { it[1] == "prod-a" }
        val overdraft = result.find { it[1] == StockService.OVERDRAFT_PRODUCT_ID }

        assertEquals("0", prodA?.get(2))
        // Разница в 30 должна уйти в минус на системный ID
        assertEquals("-30", overdraft?.get(2))
    }
    
    @Test
    fun `should process correctly from technical assignment example`() {
        val service = StockService()
        val operations = listOf(
            Arrival("group-1", "prod-b", 100),
            Arrival("group-1", "prod-a", 50),
            Sale("group-1", 60) 
        )

        val result = service.calculate(operations)

        val prodA = result.find { it[1] == "prod-a" }
        val prodB = result.find { it[1] == "prod-b" }

        assertEquals("0", prodA?.get(2))
        assertEquals("90", prodB?.get(2))
    }
}
