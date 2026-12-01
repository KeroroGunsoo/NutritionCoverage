package com.example.soupapp.nutrition

enum class Nutrient(
    val displayName: String,
    val unit: String,
    val dailyValue: Double,
) {
    ENERGY("Energy", "kcal", 2000.0),
    PROTEIN("Protein", "g", 50.0),
    CARBS("Carbohydrates", "g", 275.0),
    SUGARS("of which sugars", "g", 90.0),
    FAT("Fat", "g", 78.0),
    SAT_FAT("Saturated fat", "g", 20.0),
    FIBER("Fiber", "g", 28.0),
    SODIUM("Sodium", "mg", 2300.0),
    VITAMIN_A("Vitamin A", "µg", 900.0),
    VITAMIN_C("Vitamin C", "mg", 90.0),
    CALCIUM("Calcium", "mg", 1300.0),
    IRON("Iron", "mg", 18.0),
    POTASSIUM("Potassium", "mg", 4700.0);

    fun amountOf(n: Nutrients): Double = when (this) {
        ENERGY -> n.kcal
        PROTEIN -> n.proteinG
        CARBS -> n.carbsG
        SUGARS -> n.sugarsG
        FAT -> n.fatG
        SAT_FAT -> n.satFatG
        FIBER -> n.fiberG
        SODIUM -> n.sodiumMg
        VITAMIN_A -> n.vitAMcg
        VITAMIN_C -> n.vitCMg
        CALCIUM -> n.calciumMg
        IRON -> n.ironMg
        POTASSIUM -> n.potassiumMg
    }

    fun percentDv(n: Nutrients): Double =
        if (dailyValue <= 0.0) 0.0 else amountOf(n) / dailyValue * 100.0

    fun format(amount: Double): String = when (this) {
        ENERGY -> "%.0f %s".format(amount, unit)
        else -> "%.1f %s".format(amount, unit)
    }

    fun formatPercent(percentDv: Double): String = "%.0f%% DV".format(percentDv)
}
