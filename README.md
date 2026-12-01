# Soup Nutrition (Android)

An Android app where you pick soup ingredients and their amounts in grams, and it
computes the nutritional coverage of the whole pot (and per bowl) as a percentage
of daily reference values.

## Features

- Browse/search 48 common soup ingredients (vegetables, legumes & grains, proteins,
  dairy & eggs, fats & oils, broths & seasonings).
- Tap an ingredient to set its amount with a slider (10–600 g) or preset chips;
  the **+** button adds a quick 100 g.
- "My soup" tab lists the selected ingredients with editable gram amounts.
- Nutritional coverage for 13 nutrients (energy, protein, carbs, sugars, fat,
  saturated fat, fiber, sodium, vitamin A, vitamin C, calcium, iron, potassium),
  shown as amount + % of daily value with color-coded progress bars
  (primary < 100% DV, amber 100–150%, red ≥ 150%), plus a per-bowl breakdown
  based on an editable servings count.

## Build & run

Open the project in Android Studio (Hedgehog or newer) and press Run, or from a
terminal with the Android SDK installed:

```bash
gradle wrapper   # once, to generate gradlew if missing
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Min SDK 24, target SDK 35, Kotlin + Jetpack Compose (Material 3).

## Architecture

- `nutrition/` — pure Kotlin, no Android dependencies: `Nutrients`, `Nutrient`
  (display name, unit, daily value), `NutritionEngine` (totals + %DV coverage).
- `data/` — `Ingredient`, `SoupEntry`, and the built-in `IngredientCatalog`.
- `ui/` — Compose screens (`IngredientsScreen`, `SoupScreen`) and `SoupViewModel`
  holding the selected amounts in a snapshot state map.

## Data notes

Nutrient values are approximate per-100 g figures in the style of USDA reference
data. Dry goods (rice, lentils, pasta, barley, quinoa) are listed at **dry
weight** — weigh them before cooking. Daily reference values assume a 2,000 kcal
diet (FDA-style): 2000 kcal, 50 g protein, 275 g carbs, 78 g fat, 20 g saturated
fat, 28 g fiber, 2300 mg sodium, 900 µg vitamin A, 90 mg vitamin C, 1300 mg
calcium, 18 mg iron, 4700 mg potassium.

## Tests

`app/src/test/.../NutritionEngineTest.kt` covers per-100 g scaling, linearity in
grams, summation across ingredients, %DV math, zero-gram filtering, unknown-id
handling, and the empty-soup case.
