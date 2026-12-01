package com.example.soupapp.nutrition

data class Nutrients(
    val kcal: Double = 0.0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val sugarsG: Double = 0.0,
    val fatG: Double = 0.0,
    val satFatG: Double = 0.0,
    val fiberG: Double = 0.0,
    val sodiumMg: Double = 0.0,
    val vitAMcg: Double = 0.0,
    val vitCMg: Double = 0.0,
    val calciumMg: Double = 0.0,
    val ironMg: Double = 0.0,
    val potassiumMg: Double = 0.0,
) {
    operator fun plus(other: Nutrients): Nutrients = Nutrients(
        kcal = kcal + other.kcal,
        proteinG = proteinG + other.proteinG,
        carbsG = carbsG + other.carbsG,
        sugarsG = sugarsG + other.sugarsG,
        fatG = fatG + other.fatG,
        satFatG = satFatG + other.satFatG,
        fiberG = fiberG + other.fiberG,
        sodiumMg = sodiumMg + other.sodiumMg,
        vitAMcg = vitAMcg + other.vitAMcg,
        vitCMg = vitCMg + other.vitCMg,
        calciumMg = calciumMg + other.calciumMg,
        ironMg = ironMg + other.ironMg,
        potassiumMg = potassiumMg + other.potassiumMg,
    )

    operator fun times(scale: Double): Nutrients = Nutrients(
        kcal = kcal * scale,
        proteinG = proteinG * scale,
        carbsG = carbsG * scale,
        sugarsG = sugarsG * scale,
        fatG = fatG * scale,
        satFatG = satFatG * scale,
        fiberG = fiberG * scale,
        sodiumMg = sodiumMg * scale,
        vitAMcg = vitAMcg * scale,
        vitCMg = vitCMg * scale,
        calciumMg = calciumMg * scale,
        ironMg = ironMg * scale,
        potassiumMg = potassiumMg * scale,
    )
}
