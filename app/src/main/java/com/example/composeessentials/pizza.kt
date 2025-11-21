package com.example.composeessentials.pizza

data class PizzaOrder(
    val type: String = "",
    val toppings: Set<String> = emptySet(),
    val size: String = "Medium"
) {
    fun price(): Int {
        val base = when (size) {
            "Small" -> 120
            "Medium" -> 180
            "Large" -> 240
            else -> 180
        }
        val extras = toppings.size * 25
        return base + extras
    }
}
