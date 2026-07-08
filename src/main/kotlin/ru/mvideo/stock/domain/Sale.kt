package ru.mvideo.stock.domain

data class Sale(
    override val groupId: String,
    val amount: Long
) : Operation