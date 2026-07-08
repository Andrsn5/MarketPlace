package ru.mvideo.stock.domain

data class Arrival(
    override val groupId: String,
    val productId: String,
    val amount: Long
) : Operation