package com.vanguard.nutrition.util

import com.vanguard.nutrition.data.database.FoodDao
import com.vanguard.nutrition.data.model.Food
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Pre-populates the food database with 500+ common foods and their
 * nutritional values per 100 g.  All values are based on standard
 * nutritional reference data (USDA / Swiss Food Composition Database).
 */
@Singleton
class FoodDatabaseSeeder @Inject constructor(
    private val foodDao: FoodDao
) {

    /**
     * Checks whether the foods table is empty and, if so, inserts the
     * full default catalogue.  Safe to call on every app start.
     */
    suspend fun seedIfEmpty() {
        if (foodDao.getCount() > 0) return
        foodDao.insertAll(defaultFoods())
    }

    // ─────────────────────────────────────────────────────────────
    // Helper – keeps every entry compact while remaining readable
    // ─────────────────────────────────────────────────────────────

    private fun food(
        name: String,
        nameEn: String,
        category: String,
        kcal: Float,
        protein: Float,
        carbs: Float,
        fat: Float,
        fiber: Float = 0f,
        vitD: Float = 0f,
        iron: Float = 0f,
        calcium: Float = 0f,
        magnesium: Float = 0f,
        zinc: Float = 0f,
        omega3: Float = 0f,
        vitC: Float = 0f,
        potassium: Float = 0f
    ) = Food(
        name = name,
        nameEn = nameEn,
        category = category,
        caloriesPer100g = kcal,
        proteinPer100g = protein,
        carbsPer100g = carbs,
        fatPer100g = fat,
        fiberPer100g = fiber,
        vitaminDMcg = vitD,
        ironMg = iron,
        calciumMg = calcium,
        magnesiumMg = magnesium,
        zincMg = zinc,
        omega3Mg = omega3,
        vitaminCMg = vitC,
        potassiumMg = potassium,
        source = "app_default",
        isVerified = true
    )

    // ═════════════════════════════════════════════════════════════
    //  DEFAULT FOOD CATALOGUE  (500+ entries)
    // ═════════════════════════════════════════════════════════════

    private fun defaultFoods(): List<Food> = listOf(

        // ─────────────────────────────────────────────────────────
        //  FLEISCH & FISCH  (32 items)
        // ─────────────────────────────────────────────────────────
        food("Haehnchenbrust", "Chicken Breast", "Fleisch & Fisch", 165f, 31f, 0f, 3.6f, iron = 1.0f, zinc = 1.0f, potassium = 256f, magnesium = 29f),
        food("Haehnchenschenkel", "Chicken Thigh", "Fleisch & Fisch", 209f, 26f, 0f, 10.9f, iron = 1.3f, zinc = 2.4f, potassium = 222f, magnesium = 23f),
        food("Putenbrust", "Turkey Breast", "Fleisch & Fisch", 135f, 30f, 0f, 1.0f, iron = 0.7f, zinc = 1.5f, potassium = 293f, magnesium = 27f),
        food("Putenhackfleisch", "Ground Turkey", "Fleisch & Fisch", 170f, 27f, 0f, 7f, iron = 1.4f, zinc = 2.4f, potassium = 260f, magnesium = 23f),
        food("Rindfleisch mager", "Lean Beef", "Fleisch & Fisch", 158f, 26f, 0f, 5.4f, iron = 2.6f, zinc = 5.5f, potassium = 318f, magnesium = 22f),
        food("Rinderhackfleisch", "Ground Beef", "Fleisch & Fisch", 250f, 26f, 0f, 15f, iron = 2.2f, zinc = 5.3f, potassium = 305f, magnesium = 20f),
        food("Rinderfilet", "Beef Tenderloin", "Fleisch & Fisch", 196f, 28f, 0f, 9f, iron = 2.1f, zinc = 4.5f, potassium = 340f, magnesium = 24f),
        food("Rindersteak", "Beef Steak (Sirloin)", "Fleisch & Fisch", 206f, 27f, 0f, 10f, iron = 2.6f, zinc = 5.0f, potassium = 330f, magnesium = 23f),
        food("Schweinefilet", "Pork Tenderloin", "Fleisch & Fisch", 143f, 26f, 0f, 3.5f, iron = 1.0f, zinc = 2.0f, potassium = 380f, magnesium = 28f),
        food("Schweinekotelett", "Pork Chop", "Fleisch & Fisch", 231f, 25f, 0f, 14f, iron = 0.9f, zinc = 2.3f, potassium = 340f, magnesium = 24f),
        food("Schweinehackfleisch", "Ground Pork", "Fleisch & Fisch", 263f, 24f, 0f, 18f, iron = 1.1f, zinc = 2.5f, potassium = 300f, magnesium = 20f),
        food("Lammkeule", "Leg of Lamb", "Fleisch & Fisch", 230f, 25f, 0f, 14f, iron = 1.9f, zinc = 4.4f, potassium = 310f, magnesium = 22f),
        food("Kalbfleisch", "Veal", "Fleisch & Fisch", 172f, 28f, 0f, 6f, iron = 1.2f, zinc = 3.0f, potassium = 325f, magnesium = 24f),
        food("Kalbsschnitzel", "Veal Cutlet", "Fleisch & Fisch", 160f, 29f, 0f, 4.5f, iron = 1.1f, zinc = 3.2f, potassium = 330f, magnesium = 25f),
        food("Hirsch", "Venison", "Fleisch & Fisch", 158f, 30f, 0f, 3.2f, iron = 3.4f, zinc = 3.0f, potassium = 318f, magnesium = 24f),
        food("Wildschwein", "Wild Boar", "Fleisch & Fisch", 160f, 28f, 0f, 4.4f, iron = 3.0f, zinc = 3.2f, potassium = 330f, magnesium = 22f),
        food("Entenbrust", "Duck Breast", "Fleisch & Fisch", 201f, 23.5f, 0f, 11.5f, iron = 2.7f, zinc = 1.9f, potassium = 252f, magnesium = 19f),
        food("Truthahn (Keule)", "Turkey Leg", "Fleisch & Fisch", 159f, 28f, 0f, 5f, iron = 1.5f, zinc = 3.5f, potassium = 280f, magnesium = 25f),
        food("Salami", "Salami", "Fleisch & Fisch", 378f, 22f, 1.2f, 31f, iron = 1.5f, zinc = 3.2f, potassium = 340f, magnesium = 22f),
        food("Schinken gekocht", "Cooked Ham", "Fleisch & Fisch", 145f, 21f, 1.5f, 6f, iron = 0.9f, zinc = 2.1f, potassium = 287f, magnesium = 18f),
        food("Speck / Bacon", "Bacon", "Fleisch & Fisch", 417f, 13f, 1.4f, 40f, iron = 0.7f, zinc = 1.8f, potassium = 198f, magnesium = 12f),
        food("Bratwurst", "Bratwurst", "Fleisch & Fisch", 296f, 14f, 2f, 25f, iron = 1.0f, zinc = 2.5f, potassium = 200f, magnesium = 14f),
        food("Wienerli / Frankfurter", "Frankfurter Sausage", "Fleisch & Fisch", 290f, 12f, 2.2f, 25f, iron = 0.8f, zinc = 1.8f, potassium = 180f, magnesium = 12f),
        food("Lachs", "Salmon", "Fleisch & Fisch", 208f, 20f, 0f, 13f, vitD = 11f, omega3 = 2260f, iron = 0.3f, potassium = 363f, magnesium = 27f),
        food("Raeucherlachs", "Smoked Salmon", "Fleisch & Fisch", 117f, 18f, 0f, 4.3f, vitD = 9f, omega3 = 1800f, iron = 0.3f, potassium = 175f, magnesium = 18f),
        food("Thunfisch (Dose, Wasser)", "Canned Tuna in Water", "Fleisch & Fisch", 116f, 26f, 0f, 0.8f, vitD = 2f, omega3 = 270f, iron = 1.3f, potassium = 237f, magnesium = 30f),
        food("Thunfisch (frisch)", "Fresh Tuna", "Fleisch & Fisch", 130f, 29f, 0f, 0.6f, vitD = 5f, omega3 = 270f, iron = 1.0f, potassium = 252f, magnesium = 50f),
        food("Forelle", "Trout", "Fleisch & Fisch", 148f, 21f, 0f, 6.6f, vitD = 4f, omega3 = 1000f, iron = 0.3f, potassium = 361f, magnesium = 28f),
        food("Kabeljau / Dorsch", "Cod", "Fleisch & Fisch", 82f, 18f, 0f, 0.7f, vitD = 1f, omega3 = 200f, iron = 0.4f, potassium = 413f, magnesium = 32f),
        food("Seelachs", "Pollock", "Fleisch & Fisch", 92f, 19.4f, 0f, 1f, vitD = 1.5f, omega3 = 450f, iron = 0.5f, potassium = 356f, magnesium = 28f),
        food("Dorade / Goldbrasse", "Sea Bream", "Fleisch & Fisch", 100f, 20f, 0f, 2f, vitD = 3f, omega3 = 500f, iron = 0.4f, potassium = 350f, magnesium = 30f),
        food("Garnelen", "Shrimp", "Fleisch & Fisch", 99f, 24f, 0.2f, 0.3f, vitD = 0.2f, iron = 2.4f, zinc = 1.6f, potassium = 264f, magnesium = 37f, calcium = 70f),
        food("Muscheln", "Mussels", "Fleisch & Fisch", 86f, 12f, 3.7f, 2.2f, vitD = 0.3f, iron = 3.9f, zinc = 1.6f, potassium = 320f, magnesium = 34f, calcium = 33f),
        food("Pangasius", "Pangasius", "Fleisch & Fisch", 89f, 16f, 0f, 2.5f, iron = 0.3f, potassium = 300f, magnesium = 20f),
        food("Makrele", "Mackerel", "Fleisch & Fisch", 262f, 19f, 0f, 18f, vitD = 16f, omega3 = 2600f, iron = 1.6f, potassium = 314f, magnesium = 76f),
        food("Hering", "Herring", "Fleisch & Fisch", 158f, 18f, 0f, 9f, vitD = 5f, omega3 = 1700f, iron = 1.1f, potassium = 327f, magnesium = 32f),
        food("Sardinen (Dose)", "Canned Sardines", "Fleisch & Fisch", 208f, 25f, 0f, 11f, vitD = 4.8f, omega3 = 1400f, calcium = 382f, iron = 2.9f, potassium = 397f, magnesium = 39f),
        food("Tintenfisch / Calamari", "Squid / Calamari", "Fleisch & Fisch", 92f, 15.6f, 3.1f, 1.4f, iron = 0.7f, zinc = 1.5f, potassium = 246f, magnesium = 33f),

        // ─────────────────────────────────────────────────────────
        //  MILCHPRODUKTE  (26 items)
        // ─────────────────────────────────────────────────────────
        food("Magerquark", "Low-Fat Quark", "Milchprodukte", 67f, 12f, 4f, 0.3f, calcium = 90f, potassium = 160f, magnesium = 11f, zinc = 0.4f),
        food("Speisequark 20%", "Quark 20% Fat", "Milchprodukte", 110f, 12f, 3f, 5f, calcium = 100f, potassium = 150f, magnesium = 10f, zinc = 0.5f),
        food("Griechischer Joghurt", "Greek Yogurt", "Milchprodukte", 97f, 9f, 3.6f, 5f, calcium = 110f, potassium = 141f, magnesium = 11f, zinc = 0.5f),
        food("Naturjoghurt", "Plain Yogurt", "Milchprodukte", 61f, 3.5f, 4.7f, 3.3f, calcium = 121f, potassium = 155f, magnesium = 12f),
        food("Skyr", "Skyr", "Milchprodukte", 63f, 11f, 4f, 0.2f, calcium = 120f, potassium = 160f, magnesium = 12f, zinc = 0.6f),
        food("Vollmilch 3.5%", "Whole Milk 3.5%", "Milchprodukte", 64f, 3.3f, 4.7f, 3.5f, calcium = 120f, vitD = 0.1f, potassium = 150f, magnesium = 12f),
        food("Halbfettmilch 1.5%", "Semi-Skimmed Milk 1.5%", "Milchprodukte", 47f, 3.4f, 4.8f, 1.5f, calcium = 122f, potassium = 156f, magnesium = 12f),
        food("Buttermilch", "Buttermilk", "Milchprodukte", 40f, 3.3f, 4.8f, 0.5f, calcium = 116f, potassium = 151f, magnesium = 11f),
        food("Kefir", "Kefir", "Milchprodukte", 41f, 3.4f, 4.7f, 1.0f, calcium = 120f, potassium = 164f, magnesium = 12f),
        food("Emmentaler", "Emmental Cheese", "Milchprodukte", 380f, 29f, 0.1f, 29f, calcium = 1029f, zinc = 4.4f, potassium = 107f, magnesium = 33f, vitD = 1.1f),
        food("Gouda", "Gouda Cheese", "Milchprodukte", 356f, 25f, 2.2f, 27f, calcium = 700f, zinc = 3.9f, potassium = 121f, magnesium = 29f),
        food("Mozzarella", "Mozzarella", "Milchprodukte", 280f, 22f, 2.2f, 20f, calcium = 505f, zinc = 2.9f, potassium = 76f, magnesium = 20f),
        food("Parmesan", "Parmesan", "Milchprodukte", 431f, 38f, 3.2f, 29f, calcium = 1184f, zinc = 2.8f, potassium = 92f, magnesium = 38f),
        food("Feta", "Feta Cheese", "Milchprodukte", 264f, 14f, 4.1f, 21f, calcium = 493f, zinc = 2.9f, potassium = 62f, magnesium = 19f),
        food("Huettenkaese / Cottage Cheese", "Cottage Cheese", "Milchprodukte", 98f, 11f, 3.4f, 4.3f, calcium = 83f, potassium = 104f, magnesium = 8f, zinc = 0.4f),
        food("Frischkaese", "Cream Cheese", "Milchprodukte", 342f, 6f, 3f, 34f, calcium = 80f, potassium = 119f, magnesium = 9f),
        food("Ricotta", "Ricotta", "Milchprodukte", 174f, 11f, 3f, 13f, calcium = 207f, potassium = 105f, magnesium = 11f, zinc = 1.2f),
        food("Mascarpone", "Mascarpone", "Milchprodukte", 429f, 5f, 3f, 44f, calcium = 68f, potassium = 80f, magnesium = 6f),
        food("Creme fraiche", "Creme Fraiche", "Milchprodukte", 292f, 2.5f, 3f, 30f, calcium = 60f, potassium = 100f, magnesium = 7f),
        food("Sahne 30%", "Heavy Cream 30%", "Milchprodukte", 292f, 2.5f, 3f, 30f, calcium = 65f, potassium = 97f, magnesium = 7f),
        food("Schmelzkaese", "Processed Cheese", "Milchprodukte", 295f, 16f, 5f, 23f, calcium = 550f, potassium = 170f, magnesium = 20f, zinc = 2.5f),
        food("Ziegenkaese (weich)", "Soft Goat Cheese", "Milchprodukte", 268f, 22f, 0.9f, 21f, calcium = 140f, potassium = 158f, magnesium = 16f, zinc = 0.9f),
        food("Ziegenkaese (hart)", "Hard Goat Cheese", "Milchprodukte", 452f, 31f, 2.2f, 35f, calcium = 895f, potassium = 48f, magnesium = 40f, zinc = 3.5f),
        food("Whey Protein Pulver", "Whey Protein Powder", "Milchprodukte", 400f, 80f, 8f, 6f, calcium = 500f, iron = 1.5f, potassium = 600f, magnesium = 80f, zinc = 3.0f),
        food("Casein Protein Pulver", "Casein Protein Powder", "Milchprodukte", 370f, 75f, 6f, 4f, calcium = 550f, potassium = 500f, magnesium = 70f, zinc = 2.5f),
        food("Raclette-Kaese", "Raclette Cheese", "Milchprodukte", 357f, 25f, 1f, 28f, calcium = 750f, zinc = 3.5f, potassium = 100f, magnesium = 28f),

        // ─────────────────────────────────────────────────────────
        //  EIER  (4 items)
        // ─────────────────────────────────────────────────────────
        food("Huehnerei (ganz)", "Whole Egg", "Eier", 155f, 13f, 1.1f, 11f, vitD = 2.2f, iron = 1.8f, zinc = 1.3f, calcium = 56f, potassium = 138f, magnesium = 12f),
        food("Eigelb", "Egg Yolk", "Eier", 322f, 16f, 3.6f, 27f, vitD = 5.4f, iron = 2.7f, zinc = 2.3f, calcium = 129f, potassium = 109f, magnesium = 5f),
        food("Eiweiss (Eiklar)", "Egg White", "Eier", 52f, 11f, 0.7f, 0.2f, potassium = 163f, magnesium = 11f, calcium = 7f),
        food("Wachteleier", "Quail Eggs", "Eier", 158f, 13f, 0.4f, 11f, vitD = 1.4f, iron = 3.6f, zinc = 1.5f, calcium = 64f, potassium = 132f, magnesium = 13f),

        // ─────────────────────────────────────────────────────────
        //  GETREIDE & HUELSENFRUECHTE  (37 items)
        // ─────────────────────────────────────────────────────────
        food("Reis (weiss, roh)", "White Rice (raw)", "Getreide & Huelsenfruechte", 360f, 7f, 79f, 0.6f, fiber = 1.3f, iron = 0.8f, magnesium = 25f, potassium = 115f, zinc = 1.1f),
        food("Reis (weiss, gekocht)", "White Rice (cooked)", "Getreide & Huelsenfruechte", 130f, 2.7f, 28f, 0.3f, fiber = 0.4f, iron = 0.2f, magnesium = 12f, potassium = 35f),
        food("Basmatireis", "Basmati Rice", "Getreide & Huelsenfruechte", 350f, 7.5f, 77f, 0.6f, fiber = 1.0f, iron = 0.7f, magnesium = 25f, potassium = 115f),
        food("Vollkornreis (roh)", "Brown Rice (raw)", "Getreide & Huelsenfruechte", 362f, 7.5f, 76f, 2.7f, fiber = 3.5f, iron = 1.5f, magnesium = 110f, potassium = 250f, zinc = 2.0f),
        food("Haferflocken", "Oats / Rolled Oats", "Getreide & Huelsenfruechte", 379f, 13.5f, 67f, 7f, fiber = 10f, iron = 4.7f, magnesium = 138f, potassium = 362f, zinc = 3.6f, calcium = 54f),
        food("Haferkleie", "Oat Bran", "Getreide & Huelsenfruechte", 246f, 17.3f, 50f, 7f, fiber = 15.4f, iron = 5.4f, magnesium = 235f, potassium = 566f, zinc = 3.1f),
        food("Pasta (roh)", "Pasta (raw)", "Getreide & Huelsenfruechte", 357f, 13f, 71f, 1.5f, fiber = 3.2f, iron = 1.3f, magnesium = 53f, potassium = 223f, zinc = 1.4f),
        food("Pasta (gekocht)", "Pasta (cooked)", "Getreide & Huelsenfruechte", 158f, 5.8f, 31f, 0.9f, fiber = 1.8f, iron = 0.5f, magnesium = 18f, potassium = 44f),
        food("Vollkornpasta (roh)", "Whole Wheat Pasta (raw)", "Getreide & Huelsenfruechte", 348f, 14f, 64f, 2.5f, fiber = 7f, iron = 3.6f, magnesium = 120f, potassium = 350f, zinc = 2.8f),
        food("Spaghetti Vollkorn (roh)", "Whole Wheat Spaghetti (raw)", "Getreide & Huelsenfruechte", 348f, 13f, 65f, 2.5f, fiber = 7f, iron = 3.5f, magnesium = 115f, potassium = 340f, zinc = 2.7f),
        food("Penne (roh)", "Penne (raw)", "Getreide & Huelsenfruechte", 357f, 13f, 71f, 1.5f, fiber = 3.2f, iron = 1.3f, magnesium = 53f, potassium = 223f, zinc = 1.4f),
        food("Fusilli (roh)", "Fusilli (raw)", "Getreide & Huelsenfruechte", 357f, 13f, 71f, 1.5f, fiber = 3.2f, iron = 1.3f, magnesium = 53f, potassium = 223f, zinc = 1.4f),
        food("Tortellini (frisch)", "Fresh Tortellini", "Getreide & Huelsenfruechte", 280f, 12f, 40f, 8f, fiber = 1.5f, iron = 1.5f, magnesium = 30f, potassium = 150f, calcium = 80f),
        food("Glasnudeln (roh)", "Glass Noodles (raw)", "Getreide & Huelsenfruechte", 334f, 0.1f, 83f, 0.1f, fiber = 0.5f, iron = 0.6f, potassium = 10f),
        food("Soba-Nudeln (roh)", "Soba Noodles (raw)", "Getreide & Huelsenfruechte", 336f, 14f, 74f, 0.7f, fiber = 5f, iron = 2.0f, magnesium = 85f, potassium = 250f, zinc = 1.5f),
        food("Couscous (roh)", "Couscous (raw)", "Getreide & Huelsenfruechte", 376f, 13f, 77f, 0.6f, fiber = 2.5f, iron = 1.1f, magnesium = 44f, potassium = 166f),
        food("Bulgur (roh)", "Bulgur (raw)", "Getreide & Huelsenfruechte", 342f, 12f, 76f, 1.3f, fiber = 12.5f, iron = 2.5f, magnesium = 164f, potassium = 410f, zinc = 1.9f),
        food("Quinoa (roh)", "Quinoa (raw)", "Getreide & Huelsenfruechte", 368f, 14f, 64f, 6.1f, fiber = 7f, iron = 4.6f, magnesium = 197f, potassium = 563f, zinc = 3.1f, calcium = 47f),
        food("Hirse (roh)", "Millet (raw)", "Getreide & Huelsenfruechte", 378f, 11f, 73f, 4.2f, fiber = 8.5f, iron = 3.0f, magnesium = 114f, potassium = 195f, zinc = 1.7f),
        food("Buchweizen", "Buckwheat", "Getreide & Huelsenfruechte", 343f, 13f, 72f, 3.4f, fiber = 10f, iron = 2.2f, magnesium = 231f, potassium = 460f, zinc = 2.4f),
        food("Amaranth", "Amaranth", "Getreide & Huelsenfruechte", 371f, 14f, 65f, 7f, fiber = 7f, iron = 7.6f, magnesium = 248f, potassium = 508f, zinc = 2.9f, calcium = 159f),
        food("Polenta / Maisgriess", "Polenta / Cornmeal", "Getreide & Huelsenfruechte", 362f, 8.1f, 79f, 1.2f, fiber = 3.9f, iron = 2.7f, magnesium = 32f, potassium = 142f, zinc = 1.0f),
        food("Cornflakes", "Cornflakes", "Getreide & Huelsenfruechte", 378f, 7f, 84f, 0.9f, fiber = 3.3f, iron = 8.0f, magnesium = 12f, potassium = 82f),
        food("Muesli (ohne Zucker)", "Muesli (no sugar)", "Getreide & Huelsenfruechte", 370f, 10f, 64f, 8f, fiber = 8f, iron = 3.5f, magnesium = 100f, potassium = 350f, zinc = 2.5f),
        food("Rote Linsen (roh)", "Red Lentils (raw)", "Getreide & Huelsenfruechte", 353f, 24f, 60f, 1.1f, fiber = 11f, iron = 6.5f, magnesium = 47f, potassium = 677f, zinc = 3.3f, calcium = 35f),
        food("Gruene Linsen (roh)", "Green Lentils (raw)", "Getreide & Huelsenfruechte", 352f, 25f, 60f, 1.1f, fiber = 11f, iron = 6.5f, magnesium = 47f, potassium = 677f, zinc = 3.3f),
        food("Beluga-Linsen (roh)", "Beluga Lentils (raw)", "Getreide & Huelsenfruechte", 345f, 26f, 55f, 1.5f, fiber = 12f, iron = 7.5f, magnesium = 50f, potassium = 700f, zinc = 3.5f),
        food("Linsen (gekocht)", "Lentils (cooked)", "Getreide & Huelsenfruechte", 116f, 9f, 20f, 0.4f, fiber = 7.9f, iron = 3.3f, magnesium = 36f, potassium = 369f, zinc = 1.3f),
        food("Kichererbsen (roh)", "Chickpeas (raw)", "Getreide & Huelsenfruechte", 364f, 19f, 61f, 6f, fiber = 17f, iron = 6.2f, magnesium = 115f, potassium = 875f, zinc = 3.4f, calcium = 105f),
        food("Kichererbsen (Dose)", "Canned Chickpeas", "Getreide & Huelsenfruechte", 139f, 7f, 22f, 2.6f, fiber = 6f, iron = 2.9f, magnesium = 36f, potassium = 291f, zinc = 1.5f),
        food("Kidneybohnen (Dose)", "Canned Kidney Beans", "Getreide & Huelsenfruechte", 127f, 9f, 22f, 0.5f, fiber = 7f, iron = 2.9f, magnesium = 45f, potassium = 403f, zinc = 1.1f, calcium = 35f),
        food("Schwarze Bohnen (Dose)", "Canned Black Beans", "Getreide & Huelsenfruechte", 132f, 9f, 24f, 0.5f, fiber = 8.7f, iron = 2.1f, magnesium = 70f, potassium = 355f, zinc = 1.1f),
        food("Weisse Bohnen (Dose)", "Canned White Beans", "Getreide & Huelsenfruechte", 114f, 8f, 20f, 0.4f, fiber = 6f, iron = 2.5f, magnesium = 44f, potassium = 454f, calcium = 65f),
        food("Sojabohnen (getrocknet)", "Soybeans (dried)", "Getreide & Huelsenfruechte", 446f, 36f, 30f, 20f, fiber = 9f, iron = 15.7f, magnesium = 280f, potassium = 1797f, zinc = 4.9f, calcium = 277f),
        food("Edamame", "Edamame", "Getreide & Huelsenfruechte", 121f, 12f, 8.9f, 5.2f, fiber = 5f, iron = 2.3f, magnesium = 64f, potassium = 436f, zinc = 1.4f, calcium = 63f, vitC = 6f),
        food("Tofu (fest)", "Firm Tofu", "Getreide & Huelsenfruechte", 145f, 17f, 2.8f, 8.7f, fiber = 1.2f, iron = 2.7f, magnesium = 58f, potassium = 237f, zinc = 1.6f, calcium = 350f),
        food("Tempeh", "Tempeh", "Getreide & Huelsenfruechte", 192f, 20f, 7.6f, 11f, fiber = 5f, iron = 2.7f, magnesium = 81f, potassium = 412f, zinc = 1.1f, calcium = 111f),

        // ─────────────────────────────────────────────────────────
        //  GEMUESE  (38 items)
        // ─────────────────────────────────────────────────────────
        food("Brokkoli", "Broccoli", "Gemuese", 34f, 2.8f, 7f, 0.4f, fiber = 2.6f, vitC = 89f, calcium = 47f, iron = 0.7f, potassium = 316f, magnesium = 21f),
        food("Spinat (frisch)", "Spinach (fresh)", "Gemuese", 23f, 2.9f, 3.6f, 0.4f, fiber = 2.2f, vitC = 28f, iron = 2.7f, calcium = 99f, magnesium = 79f, potassium = 558f, zinc = 0.5f),
        food("Blattsalat / Kopfsalat", "Lettuce", "Gemuese", 14f, 1.4f, 2.2f, 0.2f, fiber = 1.3f, vitC = 3.7f, calcium = 35f, potassium = 194f, magnesium = 13f),
        food("Rucola", "Arugula / Rocket", "Gemuese", 25f, 2.6f, 3.7f, 0.7f, fiber = 1.6f, vitC = 15f, calcium = 160f, iron = 1.5f, potassium = 369f, magnesium = 47f),
        food("Tomate", "Tomato", "Gemuese", 18f, 0.9f, 3.9f, 0.2f, fiber = 1.2f, vitC = 14f, potassium = 237f, magnesium = 11f, calcium = 10f),
        food("Gurke", "Cucumber", "Gemuese", 12f, 0.6f, 2f, 0.1f, fiber = 0.5f, vitC = 2.8f, potassium = 147f, magnesium = 13f, calcium = 16f),
        food("Paprika rot", "Red Bell Pepper", "Gemuese", 31f, 1f, 6f, 0.3f, fiber = 2.1f, vitC = 128f, potassium = 211f, magnesium = 12f, calcium = 7f),
        food("Paprika gelb", "Yellow Bell Pepper", "Gemuese", 27f, 1f, 5.4f, 0.2f, fiber = 1.7f, vitC = 184f, potassium = 212f, magnesium = 12f),
        food("Paprika gruen", "Green Bell Pepper", "Gemuese", 20f, 0.9f, 4.6f, 0.2f, fiber = 1.7f, vitC = 80f, potassium = 175f, magnesium = 10f),
        food("Karotten", "Carrots", "Gemuese", 41f, 0.9f, 10f, 0.2f, fiber = 2.8f, vitC = 6f, calcium = 33f, potassium = 320f, magnesium = 12f),
        food("Suesskartoffel", "Sweet Potato", "Gemuese", 86f, 1.6f, 20f, 0.1f, fiber = 3f, vitC = 2.4f, calcium = 30f, potassium = 337f, magnesium = 25f, iron = 0.6f),
        food("Kartoffel", "Potato", "Gemuese", 77f, 2f, 17f, 0.1f, fiber = 2.2f, vitC = 20f, potassium = 421f, magnesium = 23f, iron = 0.8f, calcium = 12f),
        food("Zucchini", "Zucchini", "Gemuese", 17f, 1.2f, 3.1f, 0.3f, fiber = 1f, vitC = 17.9f, potassium = 261f, magnesium = 18f, calcium = 16f),
        food("Aubergine", "Eggplant", "Gemuese", 25f, 1f, 6f, 0.2f, fiber = 3f, vitC = 2.2f, potassium = 229f, magnesium = 14f),
        food("Fenchel", "Fennel", "Gemuese", 31f, 1.2f, 7.3f, 0.2f, fiber = 3.1f, vitC = 12f, calcium = 49f, potassium = 414f, magnesium = 17f, iron = 0.7f),
        food("Kohlrabi", "Kohlrabi", "Gemuese", 27f, 1.7f, 6.2f, 0.1f, fiber = 3.6f, vitC = 62f, calcium = 24f, potassium = 350f, magnesium = 19f, iron = 0.4f),
        food("Radieschen", "Radishes", "Gemuese", 16f, 0.7f, 3.4f, 0.1f, fiber = 1.6f, vitC = 15f, calcium = 25f, potassium = 233f, magnesium = 10f),
        food("Blumenkohl", "Cauliflower", "Gemuese", 25f, 1.9f, 5f, 0.3f, fiber = 2f, vitC = 48f, potassium = 299f, magnesium = 15f, calcium = 22f),
        food("Rosenkohl", "Brussels Sprouts", "Gemuese", 43f, 3.4f, 9f, 0.3f, fiber = 3.8f, vitC = 85f, potassium = 389f, magnesium = 23f, iron = 1.4f, calcium = 42f),
        food("Gruene Bohnen", "Green Beans", "Gemuese", 31f, 1.8f, 7f, 0.2f, fiber = 3.4f, vitC = 12f, potassium = 209f, magnesium = 25f, iron = 1.0f, calcium = 37f),
        food("Erbsen (gruen)", "Green Peas", "Gemuese", 81f, 5.4f, 14f, 0.4f, fiber = 5.7f, vitC = 40f, potassium = 244f, magnesium = 33f, iron = 1.5f, zinc = 1.2f),
        food("Mais (Dose)", "Canned Corn", "Gemuese", 86f, 2.3f, 19f, 1.0f, fiber = 2f, vitC = 2f, potassium = 195f, magnesium = 26f, iron = 0.5f),
        food("Zwiebel", "Onion", "Gemuese", 40f, 1.1f, 9f, 0.1f, fiber = 1.7f, vitC = 7.4f, potassium = 146f, magnesium = 10f, calcium = 23f),
        food("Knoblauch", "Garlic", "Gemuese", 149f, 6.4f, 33f, 0.5f, fiber = 2.1f, vitC = 31f, potassium = 401f, magnesium = 25f, calcium = 181f, iron = 1.7f, zinc = 1.2f),
        food("Champignons", "Mushrooms", "Gemuese", 22f, 3.1f, 3.3f, 0.3f, fiber = 1f, vitD = 0.2f, potassium = 318f, magnesium = 9f, iron = 0.5f, zinc = 0.5f),
        food("Spargel", "Asparagus", "Gemuese", 20f, 2.2f, 3.9f, 0.1f, fiber = 2.1f, vitC = 5.6f, potassium = 202f, magnesium = 14f, iron = 2.1f, calcium = 24f, zinc = 0.5f),
        food("Artischocke", "Artichoke", "Gemuese", 47f, 3.3f, 11f, 0.2f, fiber = 5.4f, vitC = 12f, potassium = 370f, magnesium = 60f, iron = 1.3f, calcium = 44f),
        food("Kuerbis", "Pumpkin", "Gemuese", 26f, 1f, 6.5f, 0.1f, fiber = 0.5f, vitC = 9f, potassium = 340f, magnesium = 12f, calcium = 21f, iron = 0.8f),
        food("Rote Beete", "Beetroot", "Gemuese", 43f, 1.6f, 10f, 0.2f, fiber = 2.8f, vitC = 4.9f, potassium = 325f, magnesium = 23f, iron = 0.8f, calcium = 16f),
        food("Sellerie", "Celery", "Gemuese", 14f, 0.7f, 3f, 0.2f, fiber = 1.6f, vitC = 3.1f, potassium = 260f, magnesium = 11f, calcium = 40f),
        food("Stangensellerie", "Celery Stalk", "Gemuese", 16f, 0.7f, 3f, 0.2f, fiber = 1.6f, vitC = 3.1f, potassium = 260f, magnesium = 11f, calcium = 40f),
        food("Grünkohl / Federkohl", "Kale", "Gemuese", 49f, 4.3f, 9f, 0.9f, fiber = 3.6f, vitC = 120f, calcium = 150f, iron = 1.5f, potassium = 491f, magnesium = 47f, zinc = 0.6f),
        food("Wirsing", "Savoy Cabbage", "Gemuese", 27f, 2f, 6f, 0.1f, fiber = 3.1f, vitC = 31f, calcium = 35f, potassium = 230f, magnesium = 28f, iron = 0.4f),
        food("Lauch / Porree", "Leek", "Gemuese", 61f, 1.5f, 14f, 0.3f, fiber = 1.8f, vitC = 12f, calcium = 59f, potassium = 180f, magnesium = 28f, iron = 2.1f),
        food("Peperoncini / Chilischote", "Chili Pepper", "Gemuese", 40f, 1.9f, 9f, 0.4f, fiber = 1.5f, vitC = 144f, potassium = 322f, magnesium = 23f, iron = 1.0f),
        food("Pak Choi", "Bok Choy", "Gemuese", 13f, 1.5f, 2.2f, 0.2f, fiber = 1f, vitC = 45f, calcium = 105f, potassium = 252f, magnesium = 19f, iron = 0.8f),
        food("Ingwer (frisch)", "Fresh Ginger", "Gemuese", 80f, 1.8f, 18f, 0.8f, fiber = 2f, vitC = 5f, potassium = 415f, magnesium = 43f, iron = 0.6f, calcium = 16f),
        food("Tomaten (Dose, gehackt)", "Canned Chopped Tomatoes", "Gemuese", 20f, 1f, 3.5f, 0.2f, fiber = 1f, vitC = 10f, potassium = 220f, magnesium = 10f, calcium = 12f, iron = 0.5f),

        // ─────────────────────────────────────────────────────────
        //  OBST  (30 items)
        // ─────────────────────────────────────────────────────────
        food("Banane", "Banana", "Obst", 89f, 1.1f, 23f, 0.3f, fiber = 2.6f, vitC = 8.7f, potassium = 358f, magnesium = 27f, calcium = 5f),
        food("Apfel", "Apple", "Obst", 52f, 0.3f, 14f, 0.2f, fiber = 2.4f, vitC = 4.6f, potassium = 107f, magnesium = 5f),
        food("Birne", "Pear", "Obst", 57f, 0.4f, 15f, 0.1f, fiber = 3.1f, vitC = 4.3f, potassium = 116f, magnesium = 7f),
        food("Orange", "Orange", "Obst", 47f, 0.9f, 12f, 0.1f, fiber = 2.4f, vitC = 53f, potassium = 181f, magnesium = 10f, calcium = 40f),
        food("Mandarine", "Mandarin / Tangerine", "Obst", 53f, 0.8f, 13f, 0.3f, fiber = 1.8f, vitC = 27f, potassium = 166f, magnesium = 12f),
        food("Grapefruit", "Grapefruit", "Obst", 42f, 0.8f, 11f, 0.1f, fiber = 1.6f, vitC = 31f, potassium = 135f, magnesium = 9f),
        food("Erdbeeren", "Strawberries", "Obst", 32f, 0.7f, 7.7f, 0.3f, fiber = 2f, vitC = 59f, potassium = 153f, magnesium = 13f, calcium = 16f),
        food("Heidelbeeren", "Blueberries", "Obst", 57f, 0.7f, 14f, 0.3f, fiber = 2.4f, vitC = 10f, potassium = 77f, magnesium = 6f),
        food("Himbeeren", "Raspberries", "Obst", 52f, 1.2f, 12f, 0.7f, fiber = 6.5f, vitC = 26f, potassium = 151f, magnesium = 22f, iron = 0.7f),
        food("Brombeeren", "Blackberries", "Obst", 43f, 1.4f, 10f, 0.5f, fiber = 5.3f, vitC = 21f, potassium = 162f, magnesium = 20f, calcium = 29f),
        food("Johannisbeeren", "Currants", "Obst", 56f, 1.4f, 14f, 0.4f, fiber = 4.3f, vitC = 41f, potassium = 275f, magnesium = 13f, calcium = 33f, iron = 1.0f),
        food("Trauben", "Grapes", "Obst", 69f, 0.7f, 18f, 0.2f, fiber = 0.9f, vitC = 3.2f, potassium = 191f, magnesium = 7f),
        food("Wassermelone", "Watermelon", "Obst", 30f, 0.6f, 7.6f, 0.2f, fiber = 0.4f, vitC = 8.1f, potassium = 112f, magnesium = 10f),
        food("Honigmelone", "Honeydew Melon", "Obst", 36f, 0.5f, 9f, 0.1f, fiber = 0.8f, vitC = 18f, potassium = 228f, magnesium = 10f),
        food("Ananas", "Pineapple", "Obst", 50f, 0.5f, 13f, 0.1f, fiber = 1.4f, vitC = 48f, potassium = 109f, magnesium = 12f, calcium = 13f),
        food("Mango", "Mango", "Obst", 60f, 0.8f, 15f, 0.4f, fiber = 1.6f, vitC = 36f, potassium = 168f, magnesium = 10f),
        food("Papaya", "Papaya", "Obst", 43f, 0.5f, 11f, 0.3f, fiber = 1.7f, vitC = 61f, potassium = 182f, magnesium = 21f, calcium = 20f),
        food("Kiwi", "Kiwi", "Obst", 61f, 1.1f, 15f, 0.5f, fiber = 3f, vitC = 93f, potassium = 312f, magnesium = 17f, calcium = 34f),
        food("Avocado", "Avocado", "Obst", 160f, 2f, 8.5f, 15f, fiber = 6.7f, potassium = 485f, magnesium = 29f, vitC = 10f, iron = 0.6f, zinc = 0.6f),
        food("Granatapfelkerne", "Pomegranate Seeds", "Obst", 83f, 1.7f, 19f, 1.2f, fiber = 4f, vitC = 10f, potassium = 236f, magnesium = 12f, calcium = 10f),
        food("Datteln (getrocknet)", "Dried Dates", "Obst", 277f, 1.8f, 75f, 0.2f, fiber = 7f, iron = 0.9f, potassium = 696f, magnesium = 54f, calcium = 64f),
        food("Rosinen", "Raisins", "Obst", 299f, 3.1f, 79f, 0.5f, fiber = 3.7f, iron = 1.9f, potassium = 749f, magnesium = 32f, calcium = 50f),
        food("Feigen (getrocknet)", "Dried Figs", "Obst", 249f, 3.3f, 64f, 0.9f, fiber = 10f, iron = 2.0f, potassium = 680f, magnesium = 68f, calcium = 162f),
        food("Kokosnuss (frisch)", "Fresh Coconut", "Obst", 354f, 3.3f, 15f, 33f, fiber = 9f, iron = 2.4f, potassium = 356f, magnesium = 32f, zinc = 1.1f),
        food("Passionsfrucht", "Passion Fruit", "Obst", 97f, 2.2f, 23f, 0.7f, fiber = 10.4f, vitC = 30f, potassium = 348f, magnesium = 29f, iron = 1.6f, calcium = 12f),
        food("Litschi", "Lychee", "Obst", 66f, 0.8f, 17f, 0.4f, fiber = 1.3f, vitC = 72f, potassium = 171f, magnesium = 10f, calcium = 5f),
        food("Kaki / Sharonfrucht", "Persimmon / Sharon Fruit", "Obst", 70f, 0.6f, 19f, 0.2f, fiber = 3.6f, vitC = 7.5f, potassium = 161f, magnesium = 9f, calcium = 8f),
        food("Pflaume / Zwetschge", "Plum", "Obst", 46f, 0.7f, 11f, 0.3f, fiber = 1.4f, vitC = 9.5f, potassium = 157f, magnesium = 7f),
        food("Pfirsich", "Peach", "Obst", 39f, 0.9f, 10f, 0.3f, fiber = 1.5f, vitC = 6.6f, potassium = 190f, magnesium = 9f),
        food("Nektarine", "Nectarine", "Obst", 44f, 1.1f, 11f, 0.3f, fiber = 1.7f, vitC = 5.4f, potassium = 201f, magnesium = 9f),

        // ─────────────────────────────────────────────────────────
        //  NUESSE & SAMEN  (18 items)
        // ─────────────────────────────────────────────────────────
        food("Mandeln", "Almonds", "Nuesse & Samen", 579f, 21f, 22f, 50f, fiber = 12.5f, calcium = 269f, magnesium = 270f, iron = 3.7f, zinc = 3.1f, potassium = 733f),
        food("Walnuesse", "Walnuts", "Nuesse & Samen", 654f, 15f, 14f, 65f, fiber = 6.7f, omega3 = 9080f, magnesium = 158f, iron = 2.9f, zinc = 3.1f, potassium = 441f, calcium = 98f),
        food("Cashewkerne", "Cashews", "Nuesse & Samen", 553f, 18f, 30f, 44f, fiber = 3.3f, magnesium = 292f, iron = 6.7f, zinc = 5.8f, potassium = 660f, calcium = 37f),
        food("Haselnuesse", "Hazelnuts", "Nuesse & Samen", 628f, 15f, 17f, 61f, fiber = 9.7f, magnesium = 163f, iron = 4.7f, zinc = 2.5f, potassium = 680f, calcium = 114f),
        food("Erdnuesse", "Peanuts", "Nuesse & Samen", 567f, 26f, 16f, 49f, fiber = 8.5f, magnesium = 168f, iron = 2.5f, zinc = 3.3f, potassium = 705f, calcium = 92f),
        food("Paranüsse", "Brazil Nuts", "Nuesse & Samen", 659f, 14f, 12f, 67f, fiber = 7.5f, magnesium = 376f, iron = 2.4f, zinc = 4.1f, potassium = 659f, calcium = 160f),
        food("Pistazien", "Pistachios", "Nuesse & Samen", 560f, 20f, 28f, 45f, fiber = 10f, magnesium = 121f, iron = 3.9f, zinc = 2.2f, potassium = 1025f, calcium = 105f),
        food("Macadamia", "Macadamia Nuts", "Nuesse & Samen", 718f, 8f, 14f, 76f, fiber = 8.6f, magnesium = 130f, iron = 3.7f, zinc = 1.3f, potassium = 368f, calcium = 85f),
        food("Pekannuesse", "Pecans", "Nuesse & Samen", 691f, 9f, 14f, 72f, fiber = 9.6f, magnesium = 121f, iron = 2.5f, zinc = 4.5f, potassium = 410f, calcium = 70f),
        food("Pinienkerne", "Pine Nuts", "Nuesse & Samen", 673f, 14f, 13f, 68f, fiber = 3.7f, magnesium = 251f, iron = 5.5f, zinc = 6.4f, potassium = 597f, calcium = 16f),
        food("Erdnussbutter (natur)", "Peanut Butter (natural)", "Nuesse & Samen", 588f, 25f, 20f, 50f, fiber = 6f, magnesium = 168f, iron = 1.9f, zinc = 2.8f, potassium = 649f, calcium = 43f),
        food("Mandelmus", "Almond Butter", "Nuesse & Samen", 614f, 21f, 19f, 56f, fiber = 10f, calcium = 347f, magnesium = 279f, iron = 3.4f, zinc = 3.3f, potassium = 748f),
        food("Chiasamen", "Chia Seeds", "Nuesse & Samen", 486f, 17f, 42f, 31f, fiber = 34f, omega3 = 17800f, calcium = 631f, magnesium = 335f, iron = 7.7f, zinc = 4.6f, potassium = 407f),
        food("Leinsamen", "Flaxseed", "Nuesse & Samen", 534f, 18f, 29f, 42f, fiber = 27f, omega3 = 22800f, magnesium = 392f, iron = 5.7f, zinc = 4.3f, potassium = 813f, calcium = 255f),
        food("Sonnenblumenkerne", "Sunflower Seeds", "Nuesse & Samen", 584f, 21f, 20f, 51f, fiber = 8.6f, magnesium = 325f, iron = 5.3f, zinc = 5.0f, potassium = 645f, calcium = 78f),
        food("Kuerbiskerne", "Pumpkin Seeds", "Nuesse & Samen", 559f, 30f, 11f, 49f, fiber = 6.5f, magnesium = 592f, iron = 8.8f, zinc = 7.8f, potassium = 809f, calcium = 46f),
        food("Sesamkerne", "Sesame Seeds", "Nuesse & Samen", 573f, 18f, 23f, 50f, fiber = 12f, calcium = 975f, magnesium = 351f, iron = 14.6f, zinc = 7.8f, potassium = 468f),
        food("Hanfsamen (geschaelt)", "Hemp Seeds (hulled)", "Nuesse & Samen", 553f, 32f, 8.7f, 49f, fiber = 4f, omega3 = 8700f, magnesium = 700f, iron = 7.9f, zinc = 10f, potassium = 1200f, calcium = 70f),

        // ─────────────────────────────────────────────────────────
        //  OELE & FETTE  (9 items)
        // ─────────────────────────────────────────────────────────
        food("Olivenoel", "Olive Oil", "Oele & Fette", 884f, 0f, 0f, 100f, omega3 = 760f),
        food("Kokosoel", "Coconut Oil", "Oele & Fette", 862f, 0f, 0f, 100f),
        food("Rapsoel", "Rapeseed / Canola Oil", "Oele & Fette", 884f, 0f, 0f, 100f, omega3 = 9100f),
        food("Leinoel", "Flaxseed Oil", "Oele & Fette", 884f, 0f, 0f, 100f, omega3 = 53000f),
        food("Sonnenblumenoel", "Sunflower Oil", "Oele & Fette", 884f, 0f, 0f, 100f),
        food("Sesamoel", "Sesame Oil", "Oele & Fette", 884f, 0f, 0f, 100f, omega3 = 300f),
        food("Butter", "Butter", "Oele & Fette", 717f, 0.9f, 0.1f, 81f, vitD = 0.6f, calcium = 24f),
        food("Ghee / Butterschmalz", "Ghee / Clarified Butter", "Oele & Fette", 900f, 0f, 0f, 100f, vitD = 0.6f),
        food("Margarine", "Margarine", "Oele & Fette", 717f, 0.2f, 0.7f, 80f, vitD = 7.5f),
        food("Avocadooel", "Avocado Oil", "Oele & Fette", 884f, 0f, 0f, 100f),

        // ─────────────────────────────────────────────────────────
        //  BROT & BACKWAREN  (12 items)
        // ─────────────────────────────────────────────────────────
        food("Vollkornbrot", "Whole Grain Bread", "Brot & Backwaren", 246f, 8.5f, 41f, 4.2f, fiber = 7f, iron = 2.5f, magnesium = 76f, potassium = 254f, zinc = 1.8f),
        food("Weissbrot", "White Bread", "Brot & Backwaren", 265f, 9f, 49f, 3.2f, fiber = 2.7f, iron = 1.2f, magnesium = 25f, potassium = 115f, calcium = 52f),
        food("Toastbrot", "Toast Bread", "Brot & Backwaren", 261f, 8f, 48f, 3.5f, fiber = 2.5f, iron = 1.0f, magnesium = 23f, potassium = 100f),
        food("Roggenbrot", "Rye Bread", "Brot & Backwaren", 259f, 9f, 48f, 3.3f, fiber = 5.8f, iron = 2.8f, magnesium = 40f, potassium = 166f),
        food("Pumpernickel", "Pumpernickel Bread", "Brot & Backwaren", 250f, 8.5f, 45f, 1.2f, fiber = 6.5f, iron = 2.3f, magnesium = 45f, potassium = 220f),
        food("Knäckebrot", "Crispbread", "Brot & Backwaren", 366f, 11f, 65f, 7f, fiber = 16f, iron = 3.4f, magnesium = 70f, potassium = 280f, zinc = 2.5f),
        food("Reiswaffeln", "Rice Cakes", "Brot & Backwaren", 387f, 8f, 82f, 2.8f, fiber = 3.7f, iron = 0.7f, magnesium = 24f, potassium = 120f),
        food("Tortilla Wrap", "Tortilla Wrap", "Brot & Backwaren", 312f, 8.5f, 50f, 8f, fiber = 2f, iron = 2.0f, magnesium = 20f, potassium = 100f),
        food("Vollkorn-Wrap", "Whole Wheat Wrap", "Brot & Backwaren", 295f, 10f, 45f, 8f, fiber = 5f, iron = 2.5f, magnesium = 40f, potassium = 150f, zinc = 1.5f),
        food("Pitabrot", "Pita Bread", "Brot & Backwaren", 275f, 9f, 55f, 1.2f, fiber = 2.2f, iron = 1.5f, magnesium = 26f, potassium = 120f, calcium = 86f),
        food("Naan-Brot", "Naan Bread", "Brot & Backwaren", 290f, 9f, 50f, 5f, fiber = 2f, iron = 2.0f, magnesium = 25f, potassium = 115f, calcium = 73f),
        food("Dinkelbrot", "Spelt Bread", "Brot & Backwaren", 252f, 9.5f, 44f, 3.5f, fiber = 6f, iron = 2.5f, magnesium = 60f, potassium = 230f, zinc = 2.0f),

        // ─────────────────────────────────────────────────────────
        //  BACKZUTATEN  (14 items)
        // ─────────────────────────────────────────────────────────
        food("Weizenmehl Type 405", "Wheat Flour (white)", "Backzutaten", 364f, 10f, 76f, 1f, fiber = 2.7f, iron = 1.2f, magnesium = 22f, potassium = 107f, zinc = 0.7f),
        food("Weizenmehl Type 1050", "Wheat Flour (dark)", "Backzutaten", 342f, 12f, 68f, 1.8f, fiber = 5.2f, iron = 3.2f, magnesium = 70f, potassium = 280f, zinc = 2.0f),
        food("Dinkelmehl", "Spelt Flour", "Backzutaten", 348f, 14f, 70f, 2.4f, fiber = 4.5f, iron = 3.0f, magnesium = 50f, potassium = 240f, zinc = 2.8f),
        food("Roggenmehl", "Rye Flour", "Backzutaten", 335f, 9f, 69f, 1.7f, fiber = 6.5f, iron = 2.6f, magnesium = 60f, potassium = 350f, zinc = 2.0f),
        food("Vollkornmehl (Weizen)", "Whole Wheat Flour", "Backzutaten", 340f, 13.2f, 62f, 2.5f, fiber = 10.7f, iron = 3.9f, magnesium = 137f, potassium = 405f, zinc = 2.9f),
        food("Speisestaerke / Maisstärke", "Cornstarch", "Backzutaten", 381f, 0.3f, 91f, 0.1f),
        food("Zucker (weiss)", "White Sugar", "Backzutaten", 400f, 0f, 100f, 0f),
        food("Brauner Zucker", "Brown Sugar", "Backzutaten", 380f, 0f, 98f, 0f, calcium = 83f, iron = 0.7f, potassium = 133f, magnesium = 9f),
        food("Vanillezucker", "Vanilla Sugar", "Backzutaten", 395f, 0f, 99f, 0f),
        food("Backpulver", "Baking Powder", "Backzutaten", 53f, 0f, 28f, 0f, calcium = 5876f),
        food("Hefe (frisch)", "Fresh Yeast", "Backzutaten", 105f, 8.4f, 18f, 1.9f, fiber = 8.1f, iron = 2.2f, potassium = 601f, magnesium = 54f, zinc = 8.0f),
        food("Trockenhefe", "Dry Yeast", "Backzutaten", 325f, 40f, 35f, 7.6f, fiber = 26.9f, iron = 6f, potassium = 2000f, magnesium = 120f, zinc = 8.0f),
        food("Kakaopulver (ungesuesst)", "Cocoa Powder (unsweetened)", "Backzutaten", 228f, 20f, 58f, 14f, fiber = 33f, iron = 13.9f, magnesium = 499f, potassium = 1524f, zinc = 6.8f, calcium = 128f),
        food("Marzipan-Rohmasse", "Marzipan", "Backzutaten", 460f, 9f, 47f, 27f, fiber = 3f, calcium = 70f, magnesium = 80f, iron = 1.5f, potassium = 250f),

        // ─────────────────────────────────────────────────────────
        //  GEWUERZE & KRAEUTER  (16 items)
        // ─────────────────────────────────────────────────────────
        food("Kurkuma (gemahlen)", "Turmeric (ground)", "Gewuerze & Kraeuter", 354f, 8f, 65f, 10f, fiber = 21f, iron = 41.4f, calcium = 183f, magnesium = 193f, potassium = 2525f, zinc = 4.4f, vitC = 26f),
        food("Ingwer (gemahlen)", "Ginger (ground)", "Gewuerze & Kraeuter", 335f, 9f, 72f, 4.2f, fiber = 14f, iron = 11.5f, calcium = 114f, magnesium = 214f, potassium = 1320f, zinc = 4.7f),
        food("Knoblauchpulver", "Garlic Powder", "Gewuerze & Kraeuter", 331f, 17f, 73f, 0.7f, fiber = 9f, iron = 5.6f, calcium = 79f, magnesium = 77f, potassium = 1193f, zinc = 2.8f),
        food("Paprikapulver (edelsüss)", "Paprika Powder (sweet)", "Gewuerze & Kraeuter", 282f, 14f, 54f, 13f, fiber = 35f, iron = 21.1f, calcium = 229f, magnesium = 178f, potassium = 2280f, vitC = 0.9f),
        food("Chilipulver", "Chili Powder", "Gewuerze & Kraeuter", 282f, 12f, 50f, 14f, fiber = 34.8f, iron = 14.3f, calcium = 148f, magnesium = 170f, potassium = 1916f, vitC = 64f),
        food("Kreuzkuemmel (gemahlen)", "Cumin (ground)", "Gewuerze & Kraeuter", 375f, 18f, 44f, 22f, fiber = 11f, iron = 66f, calcium = 931f, magnesium = 366f, potassium = 1788f, zinc = 4.8f),
        food("Oregano (getrocknet)", "Oregano (dried)", "Gewuerze & Kraeuter", 265f, 9f, 69f, 4.3f, fiber = 43f, iron = 36.8f, calcium = 1597f, magnesium = 270f, potassium = 1260f, vitC = 2.3f),
        food("Basilikum (getrocknet)", "Basil (dried)", "Gewuerze & Kraeuter", 233f, 23f, 48f, 4f, fiber = 38f, iron = 42f, calcium = 2240f, magnesium = 711f, potassium = 2630f, vitC = 0.8f),
        food("Petersilie (getrocknet)", "Parsley (dried)", "Gewuerze & Kraeuter", 292f, 27f, 51f, 5.5f, fiber = 27f, iron = 22.7f, calcium = 1140f, magnesium = 400f, potassium = 2683f, vitC = 125f),
        food("Petersilie (frisch)", "Parsley (fresh)", "Gewuerze & Kraeuter", 36f, 3f, 6.3f, 0.8f, fiber = 3.3f, iron = 6.2f, calcium = 138f, magnesium = 50f, potassium = 554f, vitC = 133f),
        food("Thymian (getrocknet)", "Thyme (dried)", "Gewuerze & Kraeuter", 276f, 9f, 64f, 7.4f, fiber = 37f, iron = 124f, calcium = 1890f, magnesium = 220f, potassium = 814f, vitC = 0f),
        food("Rosmarin (getrocknet)", "Rosemary (dried)", "Gewuerze & Kraeuter", 331f, 5f, 64f, 15f, fiber = 43f, iron = 29.3f, calcium = 1280f, magnesium = 220f, potassium = 955f, vitC = 61f),
        food("Zimt (gemahlen)", "Cinnamon (ground)", "Gewuerze & Kraeuter", 247f, 4f, 81f, 1.2f, fiber = 53f, iron = 8.3f, calcium = 1002f, magnesium = 60f, potassium = 431f),
        food("Muskatnuss (gemahlen)", "Nutmeg (ground)", "Gewuerze & Kraeuter", 525f, 6f, 49f, 36f, fiber = 21f, iron = 3f, calcium = 184f, magnesium = 183f, potassium = 350f, zinc = 2.2f),
        food("Salz", "Salt", "Gewuerze & Kraeuter", 0f, 0f, 0f, 0f),
        food("Pfeffer (schwarz, gemahlen)", "Black Pepper (ground)", "Gewuerze & Kraeuter", 251f, 10f, 64f, 3.3f, fiber = 25f, iron = 9.7f, calcium = 443f, magnesium = 171f, potassium = 1329f),

        // ─────────────────────────────────────────────────────────
        //  SAUCEN & WUERZMITTEL  (16 items)
        // ─────────────────────────────────────────────────────────
        food("Sojasauce", "Soy Sauce", "Saucen & Wuerzmittel", 53f, 8f, 5f, 0.1f, iron = 2f, potassium = 212f, magnesium = 40f),
        food("Sriracha", "Sriracha Sauce", "Saucen & Wuerzmittel", 93f, 2f, 19f, 1f, vitC = 22f, potassium = 100f, iron = 0.5f),
        food("Tabasco", "Tabasco Sauce", "Saucen & Wuerzmittel", 12f, 0.8f, 1.5f, 0.3f, vitC = 4f, potassium = 150f, iron = 1.8f),
        food("Balsamico-Essig", "Balsamic Vinegar", "Saucen & Wuerzmittel", 88f, 0.5f, 17f, 0f, iron = 0.7f, potassium = 112f, magnesium = 12f, calcium = 27f),
        food("Apfelessig", "Apple Cider Vinegar", "Saucen & Wuerzmittel", 21f, 0f, 0.9f, 0f, potassium = 73f, calcium = 7f, iron = 0.2f),
        food("Senf (mittelscharf)", "Mustard (medium)", "Saucen & Wuerzmittel", 66f, 4f, 6f, 3f, fiber = 2f, iron = 2f, magnesium = 48f, potassium = 138f, calcium = 58f),
        food("Ketchup", "Ketchup", "Saucen & Wuerzmittel", 112f, 1.7f, 26f, 0.1f, fiber = 0.3f, potassium = 315f, vitC = 4f),
        food("Mayonnaise", "Mayonnaise", "Saucen & Wuerzmittel", 680f, 1f, 0.6f, 75f, potassium = 20f),
        food("Mayonnaise (light)", "Light Mayonnaise", "Saucen & Wuerzmittel", 325f, 0.5f, 5f, 33f, potassium = 15f),
        food("Tahini / Sesammus", "Tahini", "Saucen & Wuerzmittel", 595f, 17f, 21f, 54f, fiber = 9f, calcium = 426f, magnesium = 95f, iron = 9f, zinc = 5f, potassium = 414f),
        food("Pesto (Basilikum)", "Basil Pesto", "Saucen & Wuerzmittel", 387f, 5f, 6f, 39f, calcium = 180f, magnesium = 30f, potassium = 120f, iron = 1.5f),
        food("Tomatenmark", "Tomato Paste", "Saucen & Wuerzmittel", 82f, 4.3f, 19f, 0.5f, fiber = 4.1f, iron = 2.3f, potassium = 1014f, magnesium = 42f, vitC = 21f),
        food("BBQ-Sauce", "BBQ Sauce", "Saucen & Wuerzmittel", 172f, 0.8f, 40f, 0.6f, potassium = 200f, iron = 0.5f),
        food("Sambal Oelek", "Sambal Oelek", "Saucen & Wuerzmittel", 72f, 2f, 12f, 1.5f, vitC = 45f, potassium = 180f, iron = 0.8f),
        food("Tomatensauce (fertig)", "Ready Tomato Sauce", "Saucen & Wuerzmittel", 45f, 1.5f, 7f, 1f, fiber = 1.5f, vitC = 8f, potassium = 260f, magnesium = 12f, iron = 0.5f),
        food("Worcestersauce", "Worcestershire Sauce", "Saucen & Wuerzmittel", 78f, 0f, 19f, 0f, iron = 4.6f, potassium = 800f, magnesium = 22f),

        // ─────────────────────────────────────────────────────────
        //  SNACKS & CONVENIENCE  (16 items)
        // ─────────────────────────────────────────────────────────
        food("Proteinriegel (Durchschnitt)", "Protein Bar (average)", "Snacks & Convenience", 380f, 30f, 35f, 12f, fiber = 5f, calcium = 200f, iron = 3f, potassium = 200f),
        food("Zartbitterschokolade 70%", "Dark Chocolate 70%", "Snacks & Convenience", 598f, 8f, 46f, 43f, fiber = 11f, iron = 12f, magnesium = 228f, potassium = 715f, zinc = 3.3f, calcium = 73f),
        food("Vollmilchschokolade", "Milk Chocolate", "Snacks & Convenience", 535f, 8f, 59f, 30f, fiber = 3.4f, calcium = 189f, magnesium = 63f, potassium = 372f, iron = 2.3f),
        food("Studentenfutter / Trail Mix", "Trail Mix", "Snacks & Convenience", 462f, 13f, 47f, 27f, fiber = 4f, iron = 2.5f, magnesium = 100f, potassium = 500f, zinc = 2.0f),
        food("Hummus", "Hummus", "Snacks & Convenience", 166f, 8f, 14f, 10f, fiber = 6f, iron = 2.4f, magnesium = 71f, potassium = 228f, calcium = 38f),
        food("Guacamole", "Guacamole", "Snacks & Convenience", 160f, 2f, 9f, 15f, fiber = 6f, vitC = 8f, potassium = 485f, magnesium = 29f, iron = 0.6f),
        food("Maiswaffeln", "Corn Cakes", "Snacks & Convenience", 387f, 8f, 80f, 3.5f, fiber = 2f, iron = 0.5f, potassium = 100f),
        food("Muesli-Riegel", "Granola Bar", "Snacks & Convenience", 471f, 7f, 62f, 21f, fiber = 4f, iron = 2f, magnesium = 50f, potassium = 200f),
        food("Cracker (Vollkorn)", "Whole Grain Crackers", "Snacks & Convenience", 413f, 10f, 67f, 12f, fiber = 6f, iron = 3.5f, magnesium = 75f, potassium = 250f, zinc = 2.0f),
        food("Beef Jerky", "Beef Jerky", "Snacks & Convenience", 410f, 33f, 11f, 25f, iron = 3.5f, zinc = 7f, potassium = 597f, magnesium = 27f),
        food("Popcorn (ohne Butter)", "Popcorn (plain)", "Snacks & Convenience", 387f, 13f, 78f, 4.5f, fiber = 15f, iron = 3.2f, magnesium = 144f, potassium = 329f, zinc = 3.1f),
        food("Trockenfrüchte-Mix", "Dried Fruit Mix", "Snacks & Convenience", 290f, 2.5f, 72f, 0.4f, fiber = 5f, iron = 1.5f, potassium = 600f, magnesium = 35f),
        food("Energie-Riegel (Hafer)", "Oat Energy Bar", "Snacks & Convenience", 420f, 8f, 60f, 16f, fiber = 5f, iron = 2.5f, magnesium = 55f, potassium = 200f),
        food("Oliven (gruen)", "Green Olives", "Snacks & Convenience", 145f, 1f, 3.8f, 15f, fiber = 3.3f, iron = 0.5f, calcium = 52f, potassium = 42f),
        food("Oliven (schwarz)", "Black Olives", "Snacks & Convenience", 116f, 0.8f, 6f, 11f, fiber = 3.2f, iron = 3.3f, calcium = 88f, potassium = 8f),
        food("Salzstangen / Brezel", "Pretzel Sticks", "Snacks & Convenience", 381f, 10f, 75f, 3.5f, fiber = 2.5f, iron = 3.0f, magnesium = 20f, potassium = 90f),

        // ─────────────────────────────────────────────────────────
        //  GETRAENKE  (12 items)
        // ─────────────────────────────────────────────────────────
        food("Orangensaft", "Orange Juice", "Getraenke", 45f, 0.7f, 10f, 0.2f, vitC = 50f, potassium = 200f, magnesium = 11f, calcium = 11f),
        food("Apfelsaft", "Apple Juice", "Getraenke", 46f, 0.1f, 11f, 0.1f, vitC = 1f, potassium = 101f, magnesium = 5f),
        food("Proteinshake (fertig)", "Ready Protein Shake", "Getraenke", 72f, 12f, 4f, 1.5f, calcium = 200f, potassium = 200f, magnesium = 30f, zinc = 1.5f),
        food("Kokoswasser", "Coconut Water", "Getraenke", 19f, 0.7f, 3.7f, 0.2f, potassium = 250f, magnesium = 25f, calcium = 24f),
        food("Hafermilch", "Oat Milk", "Getraenke", 46f, 1f, 6.5f, 1.5f, fiber = 0.8f, calcium = 120f, potassium = 65f, magnesium = 5f),
        food("Sojamilch", "Soy Milk", "Getraenke", 33f, 2.9f, 0.6f, 1.8f, calcium = 120f, potassium = 118f, magnesium = 15f),
        food("Mandelmilch", "Almond Milk", "Getraenke", 17f, 0.5f, 0.8f, 1.1f, calcium = 120f, potassium = 67f, magnesium = 7f),
        food("Milchkaffee (3.5% Milch)", "Latte (whole milk)", "Getraenke", 40f, 2.1f, 3f, 2.2f, calcium = 76f, potassium = 95f, magnesium = 7f),
        food("Eiskaffee (Fertiggetraenk)", "Iced Coffee Drink", "Getraenke", 54f, 1.5f, 9f, 1.5f, calcium = 50f, potassium = 70f),
        food("Smoothie (Beeren)", "Berry Smoothie", "Getraenke", 55f, 0.8f, 12f, 0.4f, fiber = 1.5f, vitC = 25f, potassium = 130f, magnesium = 10f),
        food("Traubensaft", "Grape Juice", "Getraenke", 60f, 0.4f, 15f, 0.1f, potassium = 104f, magnesium = 10f, calcium = 11f),
        food("Tomatensaft", "Tomato Juice", "Getraenke", 17f, 0.8f, 3.5f, 0.1f, vitC = 18f, potassium = 229f, magnesium = 11f, calcium = 10f, iron = 0.4f),

        // ─────────────────────────────────────────────────────────
        //  TIEFKUEHL  (9 items)
        // ─────────────────────────────────────────────────────────
        food("TK Erbsen", "Frozen Peas", "Tiefkuehl", 77f, 5f, 14f, 0.4f, fiber = 5f, vitC = 18f, potassium = 200f, magnesium = 30f, iron = 1.5f),
        food("TK Spinat", "Frozen Spinach", "Tiefkuehl", 23f, 2.5f, 3.8f, 0.3f, fiber = 2f, vitC = 10f, iron = 2.5f, calcium = 90f, magnesium = 70f, potassium = 500f),
        food("TK Beeren-Mix", "Frozen Berry Mix", "Tiefkuehl", 48f, 0.9f, 11f, 0.4f, fiber = 3f, vitC = 20f, potassium = 130f, magnesium = 12f),
        food("TK Mango (Stücke)", "Frozen Mango Chunks", "Tiefkuehl", 60f, 0.8f, 15f, 0.4f, fiber = 1.6f, vitC = 30f, potassium = 168f, magnesium = 10f),
        food("TK Brokkoli", "Frozen Broccoli", "Tiefkuehl", 34f, 2.8f, 7f, 0.4f, fiber = 2.6f, vitC = 65f, calcium = 47f, iron = 0.7f, potassium = 290f, magnesium = 21f),
        food("TK Garnelen", "Frozen Shrimp", "Tiefkuehl", 85f, 18f, 0.9f, 0.5f, iron = 1.8f, zinc = 1.3f, potassium = 200f, magnesium = 30f, calcium = 60f),
        food("TK Edamame", "Frozen Edamame", "Tiefkuehl", 121f, 12f, 8.9f, 5.2f, fiber = 5f, iron = 2.3f, magnesium = 64f, potassium = 436f, zinc = 1.4f, calcium = 63f),
        food("TK Blumenkohl-Reis", "Frozen Cauliflower Rice", "Tiefkuehl", 25f, 2f, 5f, 0.3f, fiber = 2f, vitC = 40f, potassium = 250f, magnesium = 15f, calcium = 20f),
        food("TK Himbeeren", "Frozen Raspberries", "Tiefkuehl", 52f, 1.2f, 12f, 0.7f, fiber = 6.5f, vitC = 22f, potassium = 151f, magnesium = 22f, iron = 0.7f),

        // ─────────────────────────────────────────────────────────
        //  KONSERVEN  (10 items)
        // ─────────────────────────────────────────────────────────
        food("Tomaten (Dose, ganz)", "Canned Whole Tomatoes", "Konserven", 20f, 1f, 3.5f, 0.2f, fiber = 1f, vitC = 10f, potassium = 220f, magnesium = 10f, calcium = 12f, iron = 0.5f),
        food("Kokosmilch (Dose)", "Canned Coconut Milk", "Konserven", 197f, 2.3f, 2.8f, 21f, iron = 1.6f, magnesium = 37f, potassium = 263f, zinc = 0.7f),
        food("Kokosmilch (Dose, light)", "Canned Coconut Milk (light)", "Konserven", 89f, 0.9f, 2.5f, 9f, iron = 0.8f, magnesium = 20f, potassium = 140f),
        food("Mais (Dose)", "Canned Corn", "Konserven", 86f, 2.3f, 19f, 1.0f, fiber = 2f, vitC = 2f, potassium = 195f, magnesium = 26f, iron = 0.5f),
        food("Thunfisch (Dose, Oel)", "Canned Tuna in Oil", "Konserven", 198f, 29f, 0f, 8f, vitD = 2f, omega3 = 300f, iron = 1.4f, potassium = 237f, magnesium = 30f),
        food("Sardinen (Dose, Oel)", "Canned Sardines in Oil", "Konserven", 208f, 25f, 0f, 11f, vitD = 4.8f, omega3 = 1400f, calcium = 382f, iron = 2.9f, potassium = 397f, magnesium = 39f),
        food("Kidneybohnen (Dose)", "Canned Kidney Beans", "Konserven", 127f, 9f, 22f, 0.5f, fiber = 7f, iron = 2.9f, magnesium = 45f, potassium = 403f, zinc = 1.1f, calcium = 35f),
        food("Weisse Bohnen (Dose)", "Canned White Beans", "Konserven", 114f, 8f, 20f, 0.4f, fiber = 6f, iron = 2.5f, magnesium = 44f, potassium = 454f, calcium = 65f),
        food("Linsen (Dose)", "Canned Lentils", "Konserven", 116f, 9f, 20f, 0.4f, fiber = 7.9f, iron = 3.3f, magnesium = 36f, potassium = 369f, zinc = 1.3f),
        food("Ananas (Dose, eigener Saft)", "Canned Pineapple (in juice)", "Konserven", 53f, 0.4f, 14f, 0.1f, fiber = 1f, vitC = 10f, potassium = 100f, magnesium = 12f),

        // ─────────────────────────────────────────────────────────
        //  SONSTIGES  (Honey, Spreads, Superfoods, etc.)  (14 items)
        // ─────────────────────────────────────────────────────────
        food("Honig", "Honey", "Sonstiges", 304f, 0.3f, 82f, 0f, fiber = 0.2f, iron = 0.4f, potassium = 52f, magnesium = 2f, calcium = 6f),
        food("Ahornsirup", "Maple Syrup", "Sonstiges", 260f, 0f, 67f, 0.1f, calcium = 102f, potassium = 212f, magnesium = 21f, zinc = 1.5f, iron = 0.1f),
        food("Agavendicksaft", "Agave Syrup", "Sonstiges", 310f, 0f, 76f, 0.5f, potassium = 4f, magnesium = 1f),
        food("Marmelade / Konfituere", "Jam / Jelly", "Sonstiges", 250f, 0.4f, 63f, 0.1f, fiber = 0.5f, potassium = 40f),
        food("Nutella / Nuss-Nougat-Creme", "Chocolate Hazelnut Spread", "Sonstiges", 539f, 6f, 58f, 31f, calcium = 73f, magnesium = 50f, iron = 2.5f, potassium = 300f),
        food("Kokosraspeln", "Shredded Coconut", "Sonstiges", 660f, 6.9f, 24f, 65f, fiber = 16f, iron = 2.4f, magnesium = 90f, potassium = 543f, zinc = 2.0f),
        food("Spirulina (Pulver)", "Spirulina Powder", "Sonstiges", 290f, 57f, 24f, 8f, fiber = 3.6f, iron = 28.5f, calcium = 120f, magnesium = 195f, zinc = 2.0f, potassium = 1363f, vitC = 10f),
        food("Gelatine (Pulver)", "Gelatin Powder", "Sonstiges", 335f, 86f, 0f, 0.1f, calcium = 11f, iron = 0.3f),
        food("Agar-Agar", "Agar-Agar", "Sonstiges", 26f, 0.5f, 6.8f, 0f, fiber = 7.7f, iron = 1.8f, calcium = 54f, magnesium = 67f, potassium = 226f),
        food("Kokosmilch (Tetrapack)", "Coconut Milk (carton)", "Sonstiges", 27f, 0.3f, 3.4f, 1.4f, calcium = 120f, potassium = 60f),
        food("Erdnussbutter (crunchy)", "Crunchy Peanut Butter", "Sonstiges", 590f, 24f, 22f, 50f, fiber = 7f, magnesium = 170f, iron = 2.0f, zinc = 2.9f, potassium = 650f, calcium = 45f),
        food("Mandelmus (braun)", "Brown Almond Butter", "Sonstiges", 633f, 21f, 11f, 58f, fiber = 10f, calcium = 270f, magnesium = 270f, iron = 3.7f, zinc = 3.1f, potassium = 733f),
        food("Apfelmus (ohne Zucker)", "Apple Sauce (unsweetened)", "Sonstiges", 42f, 0.2f, 11f, 0.1f, fiber = 1.1f, vitC = 1.2f, potassium = 74f, magnesium = 3f),
        food("Cranberries (getrocknet)", "Dried Cranberries", "Sonstiges", 308f, 0.1f, 82f, 1.4f, fiber = 5.7f, vitC = 0.2f, potassium = 40f, iron = 0.4f),

        // ─────────────────────────────────────────────────────────
        //  FERTIGGERICHTE & INTERNATIONAL  (20 items)
        // ─────────────────────────────────────────────────────────
        food("Falafel (gebacken)", "Falafel (baked)", "Fertiggerichte", 333f, 13f, 32f, 18f, fiber = 5f, iron = 3.5f, magnesium = 60f, potassium = 350f, calcium = 54f),
        food("Pizza Margherita (TK)", "Frozen Pizza Margherita", "Fertiggerichte", 234f, 9f, 30f, 9f, fiber = 1.5f, calcium = 160f, iron = 1.5f, potassium = 180f, magnesium = 18f),
        food("Sushi-Reis (gekocht)", "Sushi Rice (cooked)", "Fertiggerichte", 140f, 2.5f, 31f, 0.3f, fiber = 0.4f, iron = 0.2f, magnesium = 12f, potassium = 35f),
        food("Ramen-Nudeln (roh)", "Ramen Noodles (raw)", "Fertiggerichte", 436f, 10f, 64f, 16f, fiber = 2f, iron = 4.0f, magnesium = 20f, potassium = 100f),
        food("Miso-Paste", "Miso Paste", "Fertiggerichte", 199f, 12f, 26f, 6f, fiber = 5.4f, iron = 2.5f, calcium = 57f, magnesium = 48f, potassium = 210f, zinc = 2.6f),
        food("Kimchi", "Kimchi", "Fertiggerichte", 15f, 1.1f, 2.4f, 0.5f, fiber = 1.6f, vitC = 0f, iron = 0.5f, calcium = 33f, potassium = 151f),
        food("Sauerkraut", "Sauerkraut", "Fertiggerichte", 19f, 0.9f, 4.3f, 0.1f, fiber = 2.9f, vitC = 15f, iron = 1.5f, calcium = 30f, potassium = 170f, magnesium = 13f),
        food("Tzatziki", "Tzatziki", "Fertiggerichte", 55f, 3.5f, 4f, 3f, calcium = 80f, potassium = 130f, magnesium = 10f),
        food("Curry-Paste (rot)", "Red Curry Paste", "Fertiggerichte", 120f, 2.5f, 15f, 6f, iron = 2.5f, potassium = 150f, magnesium = 15f, vitC = 5f),
        food("Curry-Paste (gruen)", "Green Curry Paste", "Fertiggerichte", 95f, 2f, 8f, 7f, iron = 2f, potassium = 140f, magnesium = 12f, vitC = 3f),
        food("Harissa", "Harissa Paste", "Fertiggerichte", 89f, 2.5f, 12f, 3.5f, fiber = 5f, iron = 2f, vitC = 15f, potassium = 200f),
        food("Gnocchi (Kartoffel)", "Potato Gnocchi", "Fertiggerichte", 163f, 4f, 33f, 1f, fiber = 2f, iron = 0.5f, potassium = 150f, magnesium = 12f, calcium = 8f),
        food("Fruehlingszwiebeln", "Spring Onions", "Fertiggerichte", 32f, 1.8f, 7.3f, 0.2f, fiber = 2.6f, vitC = 19f, calcium = 72f, potassium = 276f, magnesium = 20f, iron = 1.5f),
        food("Seitan", "Seitan", "Fertiggerichte", 370f, 75f, 14f, 2f, fiber = 0.6f, iron = 5.2f, calcium = 53f, magnesium = 22f, potassium = 100f, zinc = 1.5f),
        food("Jackfruit (Dose, natur)", "Canned Jackfruit (young)", "Fertiggerichte", 95f, 1.7f, 23f, 0.6f, fiber = 1.5f, vitC = 7f, potassium = 303f, magnesium = 29f, calcium = 24f),
        food("Reis-Papier", "Rice Paper", "Fertiggerichte", 325f, 0.8f, 80f, 0.1f, iron = 0.3f, potassium = 20f),
        food("Wonton-Blaetter", "Wonton Wrappers", "Fertiggerichte", 291f, 8f, 55f, 2f, iron = 2.5f, potassium = 80f, magnesium = 15f),
        food("Paniermehl / Semmelbrösel", "Breadcrumbs", "Fertiggerichte", 395f, 13f, 72f, 5f, fiber = 4.5f, iron = 4.8f, magnesium = 43f, potassium = 196f, zinc = 1.4f, calcium = 75f),
        food("Tortilla-Chips", "Tortilla Chips", "Fertiggerichte", 489f, 7f, 63f, 24f, fiber = 4.5f, iron = 1.5f, calcium = 120f, potassium = 200f, magnesium = 35f),
        food("Croutons", "Croutons", "Fertiggerichte", 407f, 11f, 64f, 13f, fiber = 3f, iron = 3.5f, magnesium = 25f, potassium = 120f),

        // ─────────────────────────────────────────────────────────
        //  SUESSUNGSMITTEL & AUFSTRICHE  (8 items)
        // ─────────────────────────────────────────────────────────
        food("Erythrit", "Erythritol", "Suessungsmittel", 0f, 0f, 100f, 0f),
        food("Xylit / Birkenzucker", "Xylitol", "Suessungsmittel", 240f, 0f, 100f, 0f),
        food("Stevia (Tropfen)", "Stevia Drops", "Suessungsmittel", 0f, 0f, 0f, 0f),
        food("Reissirup", "Rice Syrup", "Suessungsmittel", 316f, 0.2f, 79f, 0f, potassium = 23f, magnesium = 6f),
        food("Dattelsirup", "Date Syrup", "Suessungsmittel", 290f, 1.5f, 73f, 0.1f, fiber = 1f, iron = 1.2f, potassium = 350f, magnesium = 30f, calcium = 35f),
        food("Zuckerrübensirup", "Sugar Beet Syrup", "Suessungsmittel", 288f, 1f, 68f, 0.1f, iron = 10f, potassium = 1500f, magnesium = 80f, calcium = 100f),
        food("Kokosblütenzucker", "Coconut Palm Sugar", "Suessungsmittel", 375f, 1f, 94f, 0f, potassium = 625f, magnesium = 29f, iron = 2.5f, zinc = 2f, calcium = 8f),
        food("Fruchtaufstrich (zuckerreduziert)", "Fruit Spread (reduced sugar)", "Suessungsmittel", 148f, 0.3f, 36f, 0.1f, fiber = 1f, vitC = 5f, potassium = 50f),

        // ─────────────────────────────────────────────────────────
        //  PFLANZLICHE PROTEINE  (8 items)
        // ─────────────────────────────────────────────────────────
        food("Erbsenprotein Pulver", "Pea Protein Powder", "Pflanzliche Proteine", 370f, 80f, 4f, 2f, iron = 15f, potassium = 100f, magnesium = 50f),
        food("Sojaprotein Isolat", "Soy Protein Isolate", "Pflanzliche Proteine", 338f, 88f, 0f, 1f, iron = 14f, calcium = 200f, potassium = 200f, magnesium = 50f),
        food("Reisprotein Pulver", "Rice Protein Powder", "Pflanzliche Proteine", 370f, 80f, 6f, 3f, iron = 6f, potassium = 100f, magnesium = 60f),
        food("Hanfprotein Pulver", "Hemp Protein Powder", "Pflanzliche Proteine", 370f, 50f, 12f, 12f, fiber = 18f, iron = 15f, magnesium = 500f, potassium = 800f, zinc = 8f, omega3 = 3000f),
        food("Lupinenprotein", "Lupine Protein", "Pflanzliche Proteine", 348f, 62f, 10f, 6f, fiber = 12f, iron = 6f, magnesium = 100f, potassium = 400f, calcium = 50f),
        food("Haehnchenbrust-Aufschnitt", "Chicken Breast Deli Slices", "Pflanzliche Proteine", 105f, 18f, 3f, 2f, iron = 0.5f, zinc = 0.7f, potassium = 200f, magnesium = 15f),
        food("Raeucher-Tofu", "Smoked Tofu", "Pflanzliche Proteine", 175f, 19f, 1.5f, 11f, fiber = 1.5f, iron = 3.0f, calcium = 400f, magnesium = 60f, potassium = 240f, zinc = 1.8f),
        food("Soja-Granulat (TVP)", "Textured Soy Protein (TVP)", "Pflanzliche Proteine", 331f, 52f, 33f, 1f, fiber = 18f, iron = 10f, calcium = 200f, magnesium = 160f, potassium = 1700f, zinc = 3.5f),

        // ─────────────────────────────────────────────────────────
        //  AUFSCHNITT & WURSTWAREN  (10 items)
        // ─────────────────────────────────────────────────────────
        food("Putenbrust-Aufschnitt", "Turkey Breast Deli Slices", "Aufschnitt & Wurstwaren", 104f, 18f, 2.5f, 2f, iron = 0.5f, zinc = 1.0f, potassium = 250f, magnesium = 20f),
        food("Schinken (roh, Serrano)", "Serrano Ham", "Aufschnitt & Wurstwaren", 241f, 31f, 0.5f, 12f, iron = 1.3f, zinc = 2.5f, potassium = 400f, magnesium = 20f),
        food("Mortadella", "Mortadella", "Aufschnitt & Wurstwaren", 311f, 14f, 3f, 27f, iron = 1.2f, zinc = 1.8f, potassium = 200f, magnesium = 14f),
        food("Lyoner / Fleischwurst", "Bologna Sausage", "Aufschnitt & Wurstwaren", 290f, 12f, 2f, 26f, iron = 1.0f, zinc = 1.5f, potassium = 180f, magnesium = 12f),
        food("Leberwurst", "Liverwurst", "Aufschnitt & Wurstwaren", 327f, 14f, 3f, 29f, iron = 6.5f, zinc = 2.5f, potassium = 170f, magnesium = 12f, vitD = 2.5f),
        food("Cervelat", "Cervelat (Swiss)", "Aufschnitt & Wurstwaren", 290f, 13f, 1.5f, 25f, iron = 1.2f, zinc = 2.0f, potassium = 210f, magnesium = 14f),
        food("Landjäger", "Landjäger (Swiss dried sausage)", "Aufschnitt & Wurstwaren", 428f, 25f, 1f, 36f, iron = 2.5f, zinc = 4f, potassium = 350f, magnesium = 18f),
        food("Bündnerfleisch", "Bündnerfleisch (Swiss air-dried beef)", "Aufschnitt & Wurstwaren", 213f, 39f, 0.5f, 6f, iron = 3.8f, zinc = 6.5f, potassium = 400f, magnesium = 25f),
        food("Chorizo", "Chorizo", "Aufschnitt & Wurstwaren", 455f, 24f, 2f, 38f, iron = 1.8f, zinc = 2.8f, potassium = 280f, magnesium = 16f),
        food("Prosciutto / Parmaschinken", "Prosciutto", "Aufschnitt & Wurstwaren", 195f, 28f, 0.3f, 8.5f, iron = 1.2f, zinc = 2.4f, potassium = 360f, magnesium = 18f),

        // ─────────────────────────────────────────────────────────
        //  FRUEHSTUECK & CEREALIEN  (10 items)
        // ─────────────────────────────────────────────────────────
        food("Granola (Nuss-Mix)", "Granola (Nut Mix)", "Fruehstueck & Cerealien", 471f, 10f, 55f, 24f, fiber = 7f, iron = 3.5f, magnesium = 100f, potassium = 350f, zinc = 2.5f),
        food("Protein-Muesli", "Protein Muesli", "Fruehstueck & Cerealien", 380f, 25f, 42f, 12f, fiber = 8f, iron = 4f, magnesium = 100f, potassium = 400f, zinc = 3f, calcium = 150f),
        food("Instant Haferbrei", "Instant Oatmeal", "Fruehstueck & Cerealien", 375f, 12f, 68f, 6.5f, fiber = 8f, iron = 4f, magnesium = 120f, potassium = 340f, zinc = 3f),
        food("Weizen-Kleie", "Wheat Bran", "Fruehstueck & Cerealien", 216f, 16f, 65f, 4.3f, fiber = 42.8f, iron = 10.6f, magnesium = 611f, potassium = 1182f, zinc = 7.3f),
        food("Dinkel-Flocken", "Spelt Flakes", "Fruehstueck & Cerealien", 364f, 14.5f, 67f, 3f, fiber = 8.5f, iron = 4.2f, magnesium = 130f, potassium = 388f, zinc = 3f),
        food("Vollkorn-Flakes", "Whole Grain Flakes", "Fruehstueck & Cerealien", 355f, 10f, 72f, 3f, fiber = 10f, iron = 5f, magnesium = 80f, potassium = 300f, zinc = 2.5f),
        food("Chia-Pudding (Basis)", "Chia Pudding (base)", "Fruehstueck & Cerealien", 105f, 3.5f, 9f, 7f, fiber = 7f, omega3 = 3500f, calcium = 130f, magnesium = 70f, iron = 1.5f, potassium = 100f),
        food("Porridge (zubereitet)", "Porridge (prepared)", "Fruehstueck & Cerealien", 71f, 2.5f, 12f, 1.5f, fiber = 1.7f, iron = 0.8f, magnesium = 25f, potassium = 60f, calcium = 15f),
        food("Acai-Pulver", "Acai Powder", "Fruehstueck & Cerealien", 534f, 8f, 52f, 33f, fiber = 33f, iron = 4.4f, calcium = 260f, potassium = 900f, magnesium = 260f, vitC = 15f),
        food("Overnight Oats (Basis)", "Overnight Oats (base)", "Fruehstueck & Cerealien", 150f, 5f, 22f, 4.5f, fiber = 3.5f, iron = 1.5f, magnesium = 50f, potassium = 130f, calcium = 60f),

        // ─────────────────────────────────────────────────────────
        //  KAESE (Schweizer Spezialitäten)  (8 items)
        // ─────────────────────────────────────────────────────────
        food("Gruyère / Greyerzer", "Gruyère Cheese", "Kaese", 413f, 30f, 0.4f, 32f, calcium = 1011f, zinc = 3.9f, potassium = 81f, magnesium = 36f, vitD = 0.6f),
        food("Appenzeller", "Appenzeller Cheese", "Kaese", 382f, 28f, 0.5f, 30f, calcium = 850f, zinc = 4.0f, potassium = 95f, magnesium = 30f),
        food("Sbrinz", "Sbrinz Cheese", "Kaese", 450f, 38f, 0f, 32f, calcium = 1200f, zinc = 4.5f, potassium = 80f, magnesium = 40f),
        food("Tilsiter", "Tilsit Cheese", "Kaese", 360f, 27f, 0.5f, 28f, calcium = 750f, zinc = 3.5f, potassium = 110f, magnesium = 28f),
        food("Edamer", "Edam Cheese", "Kaese", 357f, 25f, 1.4f, 28f, calcium = 731f, zinc = 3.8f, potassium = 188f, magnesium = 30f),
        food("Brie", "Brie Cheese", "Kaese", 334f, 21f, 0.5f, 28f, calcium = 184f, zinc = 2.4f, potassium = 152f, magnesium = 20f),
        food("Camembert", "Camembert Cheese", "Kaese", 300f, 20f, 0.5f, 24f, calcium = 388f, zinc = 2.4f, potassium = 187f, magnesium = 20f, vitD = 0.4f),
        food("Bergkaese", "Mountain Cheese", "Kaese", 395f, 29f, 0.5f, 30f, calcium = 900f, zinc = 4.0f, potassium = 100f, magnesium = 35f),

        // ─────────────────────────────────────────────────────────
        //  NAHRUNGSERGAENZUNG  (8 items)
        // ─────────────────────────────────────────────────────────
        food("Kreatin-Monohydrat", "Creatine Monohydrate", "Nahrungsergaenzung", 0f, 0f, 0f, 0f),
        food("BCAA Pulver", "BCAA Powder", "Nahrungsergaenzung", 0f, 100f, 0f, 0f),
        food("Kollagen Pulver", "Collagen Powder", "Nahrungsergaenzung", 350f, 90f, 0f, 0f, calcium = 20f),
        food("Flohsamenschalen", "Psyllium Husk", "Nahrungsergaenzung", 192f, 2.4f, 85f, 0.5f, fiber = 80f, iron = 12f, calcium = 40f, magnesium = 60f, potassium = 300f),
        food("Weizenkeime", "Wheat Germ", "Nahrungsergaenzung", 382f, 24f, 52f, 10f, fiber = 13f, iron = 6.3f, magnesium = 239f, potassium = 892f, zinc = 12.3f),
        food("Bierhefe (Flocken)", "Nutritional Yeast Flakes", "Nahrungsergaenzung", 325f, 50f, 36f, 4f, fiber = 18f, iron = 5f, magnesium = 80f, potassium = 600f, zinc = 6f),
        food("Chlorella (Pulver)", "Chlorella Powder", "Nahrungsergaenzung", 411f, 58f, 23f, 9f, fiber = 12f, iron = 130f, calcium = 220f, magnesium = 315f, potassium = 890f, zinc = 7f),
        food("Gerstengras-Pulver", "Barley Grass Powder", "Nahrungsergaenzung", 290f, 25f, 44f, 4f, fiber = 20f, iron = 20f, calcium = 500f, magnesium = 100f, potassium = 1500f, vitC = 50f),

        // ─────────────────────────────────────────────────────────
        //  GEMUESE (erweitert)  (15 items)
        // ─────────────────────────────────────────────────────────
        food("Weisskohl", "White Cabbage", "Gemuese", 25f, 1.3f, 6f, 0.1f, fiber = 2.5f, vitC = 36f, calcium = 40f, potassium = 170f, magnesium = 12f, iron = 0.5f),
        food("Rotkohl", "Red Cabbage", "Gemuese", 31f, 1.4f, 7.4f, 0.2f, fiber = 2.1f, vitC = 57f, calcium = 45f, potassium = 243f, magnesium = 16f, iron = 0.5f),
        food("Chinakohl", "Napa Cabbage", "Gemuese", 12f, 1.2f, 2.2f, 0.2f, fiber = 1f, vitC = 27f, calcium = 77f, potassium = 238f, magnesium = 13f),
        food("Mangold", "Swiss Chard", "Gemuese", 19f, 1.8f, 3.7f, 0.2f, fiber = 1.6f, vitC = 30f, iron = 1.8f, calcium = 51f, magnesium = 81f, potassium = 379f),
        food("Okra / Bamja", "Okra", "Gemuese", 33f, 1.9f, 7f, 0.2f, fiber = 3.2f, vitC = 23f, calcium = 82f, potassium = 299f, magnesium = 57f, iron = 0.6f),
        food("Topinambur", "Jerusalem Artichoke", "Gemuese", 73f, 2f, 17.4f, 0f, fiber = 1.6f, iron = 3.4f, potassium = 429f, magnesium = 17f, vitC = 4f),
        food("Pastinake", "Parsnip", "Gemuese", 75f, 1.2f, 18f, 0.3f, fiber = 4.9f, vitC = 17f, potassium = 375f, magnesium = 29f, calcium = 36f, iron = 0.6f),
        food("Meerrettich / Kren", "Horseradish", "Gemuese", 48f, 1.2f, 11.3f, 0.7f, fiber = 3.3f, vitC = 25f, potassium = 246f, magnesium = 27f, calcium = 56f, iron = 0.4f),
        food("Schwarzwurzel", "Salsify", "Gemuese", 82f, 3.3f, 19f, 0.2f, fiber = 3.3f, vitC = 8f, potassium = 380f, magnesium = 23f, calcium = 60f, iron = 0.7f),
        food("Endiviensalat", "Endive", "Gemuese", 17f, 1.3f, 3.4f, 0.2f, fiber = 3.1f, vitC = 6.5f, calcium = 52f, potassium = 314f, magnesium = 15f, iron = 0.8f),
        food("Romanesco", "Romanesco", "Gemuese", 25f, 2.5f, 4.1f, 0.3f, fiber = 2.4f, vitC = 70f, calcium = 26f, potassium = 300f, magnesium = 15f, iron = 0.4f),
        food("Loewenzahn (Blätter)", "Dandelion Greens", "Gemuese", 45f, 2.7f, 9.2f, 0.7f, fiber = 3.5f, vitC = 35f, iron = 3.1f, calcium = 187f, magnesium = 36f, potassium = 397f),
        food("Portulak", "Purslane", "Gemuese", 20f, 2f, 3.4f, 0.4f, fiber = 0.9f, vitC = 21f, omega3 = 400f, calcium = 65f, potassium = 494f, magnesium = 68f, iron = 2f),
        food("Zuckerschoten / Kaiserschoten", "Snow Peas / Sugar Snap Peas", "Gemuese", 42f, 2.8f, 7.6f, 0.2f, fiber = 2.6f, vitC = 60f, calcium = 43f, potassium = 200f, magnesium = 24f, iron = 2.1f),
        food("Bambussprossen (Dose)", "Canned Bamboo Shoots", "Gemuese", 19f, 2.6f, 3f, 0.3f, fiber = 1.7f, potassium = 533f, magnesium = 3f, calcium = 13f, iron = 0.5f),

        // ─────────────────────────────────────────────────────────
        //  OBST (erweitert)  (12 items)
        // ─────────────────────────────────────────────────────────
        food("Aprikose", "Apricot", "Obst", 48f, 1.4f, 11f, 0.4f, fiber = 2f, vitC = 10f, potassium = 259f, magnesium = 10f, iron = 0.4f, calcium = 13f),
        food("Kirschen", "Cherries", "Obst", 63f, 1.1f, 16f, 0.2f, fiber = 2.1f, vitC = 7f, potassium = 222f, magnesium = 11f, iron = 0.4f, calcium = 13f),
        food("Stachelbeeren", "Gooseberries", "Obst", 44f, 0.9f, 10f, 0.6f, fiber = 4.3f, vitC = 28f, potassium = 198f, magnesium = 10f, calcium = 25f, iron = 0.3f),
        food("Mirabellen", "Mirabelle Plums", "Obst", 63f, 0.7f, 14f, 0.2f, fiber = 1.5f, vitC = 5f, potassium = 160f, magnesium = 8f),
        food("Rhabarber", "Rhubarb", "Obst", 21f, 0.9f, 4.5f, 0.2f, fiber = 1.8f, vitC = 8f, potassium = 288f, magnesium = 12f, calcium = 86f, iron = 0.2f),
        food("Quitte", "Quince", "Obst", 57f, 0.4f, 15f, 0.1f, fiber = 1.9f, vitC = 15f, potassium = 197f, magnesium = 8f, calcium = 11f),
        food("Physalis / Kapstachelbeere", "Physalis / Cape Gooseberry", "Obst", 53f, 1.9f, 11f, 0.7f, fiber = 4.9f, vitC = 11f, potassium = 210f, magnesium = 23f, iron = 1f, calcium = 9f),
        food("Kumquat", "Kumquat", "Obst", 71f, 1.9f, 16f, 0.9f, fiber = 6.5f, vitC = 44f, potassium = 186f, magnesium = 20f, calcium = 62f),
        food("Tamarinde", "Tamarind", "Obst", 239f, 2.8f, 63f, 0.6f, fiber = 5.1f, iron = 2.8f, potassium = 628f, magnesium = 92f, calcium = 74f),
        food("Cranberry (frisch)", "Fresh Cranberry", "Obst", 46f, 0.4f, 12f, 0.1f, fiber = 4.6f, vitC = 14f, potassium = 85f, magnesium = 6f, calcium = 8f, iron = 0.3f),
        food("Guave", "Guava", "Obst", 68f, 2.6f, 14f, 1f, fiber = 5.4f, vitC = 228f, potassium = 417f, magnesium = 22f, calcium = 18f, iron = 0.3f),
        food("Zwetschge (getrocknet / Pflaume)", "Dried Prune", "Obst", 240f, 2.2f, 64f, 0.4f, fiber = 7.1f, iron = 0.9f, potassium = 732f, magnesium = 41f, calcium = 43f),

        // ─────────────────────────────────────────────────────────
        //  FLEISCH & FISCH (erweitert)  (12 items)
        // ─────────────────────────────────────────────────────────
        food("Poulet ganz (mit Haut)", "Whole Chicken (with skin)", "Fleisch & Fisch", 239f, 24f, 0f, 15f, iron = 1.2f, zinc = 1.5f, potassium = 230f, magnesium = 22f),
        food("Kaninchenkeule", "Rabbit Leg", "Fleisch & Fisch", 136f, 21f, 0f, 5.6f, iron = 1.1f, zinc = 1.8f, potassium = 330f, magnesium = 27f),
        food("Reh (Rücken)", "Roe Deer (saddle)", "Fleisch & Fisch", 120f, 23f, 0f, 3f, iron = 3.5f, zinc = 3.0f, potassium = 310f, magnesium = 25f),
        food("Wachtelbrust", "Quail Breast", "Fleisch & Fisch", 134f, 25f, 0f, 3.4f, iron = 1.6f, zinc = 2.5f, potassium = 290f, magnesium = 22f),
        food("Strauss (Steak)", "Ostrich Steak", "Fleisch & Fisch", 145f, 27f, 0f, 3f, iron = 3.2f, zinc = 4.5f, potassium = 320f, magnesium = 24f),
        food("Wolfsbarsch / Loup de Mer", "Sea Bass", "Fleisch & Fisch", 97f, 18f, 0f, 2f, vitD = 3f, omega3 = 600f, iron = 0.3f, potassium = 350f, magnesium = 30f, calcium = 10f),
        food("Zander", "Pike Perch / Zander", "Fleisch & Fisch", 84f, 19f, 0f, 0.7f, vitD = 1f, omega3 = 200f, iron = 0.5f, potassium = 370f, magnesium = 28f),
        food("Heilbutt", "Halibut", "Fleisch & Fisch", 111f, 23f, 0f, 1.6f, vitD = 5f, omega3 = 500f, iron = 0.2f, potassium = 435f, magnesium = 28f),
        food("Schwertfisch", "Swordfish", "Fleisch & Fisch", 144f, 24f, 0f, 5f, vitD = 14f, omega3 = 800f, iron = 0.5f, potassium = 418f, magnesium = 29f),
        food("Flusskrebse", "Crayfish", "Fleisch & Fisch", 77f, 16f, 0f, 1f, iron = 1.1f, zinc = 1.5f, calcium = 51f, potassium = 260f, magnesium = 27f),
        food("Jakobsmuscheln", "Scallops", "Fleisch & Fisch", 88f, 17f, 2.4f, 0.8f, iron = 0.4f, zinc = 1.0f, calcium = 24f, potassium = 205f, magnesium = 22f),
        food("Saibling", "Arctic Char", "Fleisch & Fisch", 140f, 20f, 0f, 6f, vitD = 4f, omega3 = 1200f, iron = 0.4f, potassium = 350f, magnesium = 26f),

        // ─────────────────────────────────────────────────────────
        //  MILCHPRODUKTE (erweitert)  (6 items)
        // ─────────────────────────────────────────────────────────
        food("Saure Sahne / Schmand", "Sour Cream", "Milchprodukte", 193f, 2.1f, 4.6f, 19f, calcium = 100f, potassium = 125f, magnesium = 9f),
        food("Kondensmilch (gezuckert)", "Sweetened Condensed Milk", "Milchprodukte", 321f, 8f, 54f, 8.7f, calcium = 284f, potassium = 371f, magnesium = 26f),
        food("Kondensmilch (ungezuckert)", "Evaporated Milk", "Milchprodukte", 134f, 7f, 10f, 7.6f, calcium = 261f, potassium = 303f, magnesium = 24f),
        food("Joghurt (1.5%)", "Low-Fat Yogurt (1.5%)", "Milchprodukte", 49f, 4.1f, 5.2f, 1.5f, calcium = 130f, potassium = 170f, magnesium = 13f),
        food("Quark-Joghurt-Creme", "Quark Yogurt Cream", "Milchprodukte", 85f, 8f, 7f, 2.5f, calcium = 100f, potassium = 155f, magnesium = 10f),
        food("Ziger / Ricotta Suisse", "Swiss Ricotta", "Milchprodukte", 168f, 10f, 3f, 13f, calcium = 200f, potassium = 100f, magnesium = 10f, zinc = 1.0f),

        // ─────────────────────────────────────────────────────────
        //  GETREIDE (erweitert)  (10 items)
        // ─────────────────────────────────────────────────────────
        food("Dinkel (ganz, roh)", "Spelt (whole grain, raw)", "Getreide & Huelsenfruechte", 338f, 15f, 70f, 2.4f, fiber = 11f, iron = 4.4f, magnesium = 136f, potassium = 388f, zinc = 3.3f),
        food("Emmer / Zweikorn", "Emmer Wheat", "Getreide & Huelsenfruechte", 335f, 14f, 68f, 2.5f, fiber = 9f, iron = 3.8f, magnesium = 120f, potassium = 370f, zinc = 3.0f),
        food("Einkorn", "Einkorn Wheat", "Getreide & Huelsenfruechte", 340f, 18f, 62f, 3.5f, fiber = 9f, iron = 3.6f, magnesium = 115f, potassium = 400f, zinc = 3.5f),
        food("Kamut / Khorasan-Weizen", "Kamut / Khorasan Wheat", "Getreide & Huelsenfruechte", 337f, 15f, 68f, 2.1f, fiber = 8.5f, iron = 3.8f, magnesium = 130f, potassium = 403f, zinc = 3.5f),
        food("Teff", "Teff", "Getreide & Huelsenfruechte", 367f, 13f, 73f, 2.4f, fiber = 8f, iron = 7.6f, calcium = 180f, magnesium = 184f, potassium = 427f, zinc = 3.6f),
        food("Graupen / Gerste", "Pearl Barley", "Getreide & Huelsenfruechte", 352f, 10f, 78f, 1.2f, fiber = 15.6f, iron = 2.5f, magnesium = 79f, potassium = 280f, zinc = 2.1f),
        food("Linsen-Pasta (roh)", "Lentil Pasta (raw)", "Getreide & Huelsenfruechte", 345f, 24f, 52f, 2f, fiber = 9f, iron = 5f, magnesium = 60f, potassium = 500f, zinc = 2.5f, calcium = 30f),
        food("Kichererbsen-Pasta (roh)", "Chickpea Pasta (raw)", "Getreide & Huelsenfruechte", 355f, 20f, 55f, 5f, fiber = 8f, iron = 4.5f, magnesium = 80f, potassium = 600f, zinc = 2.5f),
        food("Reis-Nudeln (roh)", "Rice Noodles (raw)", "Getreide & Huelsenfruechte", 360f, 3.4f, 83f, 0.6f, fiber = 1.6f, iron = 0.7f, magnesium = 12f, potassium = 30f),
        food("Tapioka-Perlen", "Tapioca Pearls", "Getreide & Huelsenfruechte", 358f, 0.2f, 89f, 0f, iron = 1.6f, calcium = 20f, potassium = 11f, magnesium = 1f),

        // ─────────────────────────────────────────────────────────
        //  HUELSENFRUECHTE (erweitert)  (6 items)
        // ─────────────────────────────────────────────────────────
        food("Mungobohnen (roh)", "Mung Beans (raw)", "Getreide & Huelsenfruechte", 347f, 24f, 63f, 1.2f, fiber = 16f, iron = 6.7f, magnesium = 189f, potassium = 1246f, zinc = 2.7f, calcium = 132f),
        food("Adzukibohnen (roh)", "Adzuki Beans (raw)", "Getreide & Huelsenfruechte", 329f, 20f, 63f, 0.5f, fiber = 13f, iron = 5f, magnesium = 127f, potassium = 1254f, zinc = 5f, calcium = 66f),
        food("Limabohnen (roh)", "Lima Beans (raw)", "Getreide & Huelsenfruechte", 338f, 21f, 64f, 0.7f, fiber = 19f, iron = 7.5f, magnesium = 224f, potassium = 1724f, zinc = 2.8f, calcium = 81f),
        food("Gelbe Erbsen (roh)", "Yellow Split Peas (raw)", "Getreide & Huelsenfruechte", 341f, 25f, 60f, 1.2f, fiber = 26f, iron = 4.4f, magnesium = 115f, potassium = 981f, zinc = 3.0f, calcium = 55f),
        food("Augenbohnen / Black-Eyed Peas", "Black-Eyed Peas (raw)", "Getreide & Huelsenfruechte", 336f, 24f, 60f, 1.3f, fiber = 11f, iron = 8.3f, magnesium = 184f, potassium = 1112f, zinc = 3.4f, calcium = 110f),
        food("Lupinenkerne (gekocht)", "Cooked Lupini Beans", "Getreide & Huelsenfruechte", 119f, 16f, 10f, 2.9f, fiber = 2.8f, iron = 1.2f, magnesium = 54f, potassium = 407f, zinc = 1.4f, calcium = 51f),

        // ─────────────────────────────────────────────────────────
        //  PILZE (erweitert)  (6 items)
        // ─────────────────────────────────────────────────────────
        food("Steinpilze (frisch)", "Porcini Mushrooms (fresh)", "Gemuese", 26f, 3.7f, 1.5f, 0.5f, fiber = 2.1f, vitD = 0.3f, potassium = 470f, magnesium = 15f, iron = 0.8f, zinc = 0.9f),
        food("Pfifferlinge (frisch)", "Chanterelle Mushrooms (fresh)", "Gemuese", 32f, 1.5f, 6.9f, 0.5f, fiber = 3.8f, vitD = 5.3f, potassium = 506f, magnesium = 13f, iron = 3.5f, zinc = 0.7f),
        food("Shiitake (getrocknet)", "Dried Shiitake Mushrooms", "Gemuese", 296f, 10f, 75f, 1f, fiber = 11f, vitD = 3.9f, potassium = 1534f, magnesium = 132f, iron = 1.7f, zinc = 7.7f),
        food("Austernpilze", "Oyster Mushrooms", "Gemuese", 33f, 3.3f, 6.1f, 0.4f, fiber = 2.3f, vitD = 0.7f, potassium = 420f, magnesium = 18f, iron = 1.3f, zinc = 0.8f),
        food("Kraeuterseitlinge", "King Oyster Mushrooms", "Gemuese", 35f, 3.3f, 6f, 0.4f, fiber = 2.5f, vitD = 0.5f, potassium = 380f, magnesium = 15f, iron = 0.6f),
        food("Enoki-Pilze", "Enoki Mushrooms", "Gemuese", 37f, 2.7f, 7.8f, 0.3f, fiber = 2.7f, vitD = 0.1f, potassium = 359f, magnesium = 16f, iron = 1.1f, zinc = 0.7f),

        // ─────────────────────────────────────────────────────────
        //  SPROSSEN & KEIMLINGE  (5 items)
        // ─────────────────────────────────────────────────────────
        food("Sojasprossen", "Bean Sprouts", "Gemuese", 31f, 3.1f, 5.9f, 0.2f, fiber = 1.1f, vitC = 13f, potassium = 149f, magnesium = 21f, iron = 0.9f),
        food("Alfalfa-Sprossen", "Alfalfa Sprouts", "Gemuese", 23f, 4f, 2.1f, 0.7f, fiber = 1.9f, vitC = 8.2f, calcium = 32f, potassium = 79f, magnesium = 27f, iron = 1f),
        food("Linsensprossen", "Lentil Sprouts", "Gemuese", 106f, 9f, 22f, 0.6f, fiber = 8f, vitC = 17f, iron = 3.2f, potassium = 322f, magnesium = 37f),
        food("Brokkolisprossen", "Broccoli Sprouts", "Gemuese", 29f, 3f, 5f, 0.6f, fiber = 2f, vitC = 60f, calcium = 40f, potassium = 250f, magnesium = 20f),
        food("Kresse", "Garden Cress", "Gemuese", 32f, 2.6f, 5.5f, 0.7f, fiber = 1.1f, vitC = 69f, calcium = 81f, potassium = 606f, magnesium = 38f, iron = 1.3f),

        // ─────────────────────────────────────────────────────────
        //  TROCKENPRODUKTE & BACKEN (erweitert)  (10 items)
        // ─────────────────────────────────────────────────────────
        food("Sojamehl (entfettet)", "Defatted Soy Flour", "Backzutaten", 329f, 47f, 38f, 1.2f, fiber = 18f, iron = 9.2f, calcium = 241f, magnesium = 290f, potassium = 2515f, zinc = 2.5f),
        food("Mandelmehl", "Almond Flour", "Backzutaten", 571f, 21f, 10f, 50f, fiber = 11f, calcium = 269f, magnesium = 268f, iron = 3.7f, zinc = 3.1f, potassium = 733f),
        food("Kokosmehl", "Coconut Flour", "Backzutaten", 443f, 19f, 60f, 12f, fiber = 39f, iron = 3.6f, magnesium = 90f, potassium = 543f, zinc = 2.0f),
        food("Hafermehl", "Oat Flour", "Backzutaten", 404f, 15f, 66f, 9f, fiber = 7f, iron = 4.2f, magnesium = 128f, potassium = 350f, zinc = 3.2f),
        food("Buchweizenmehl", "Buckwheat Flour", "Backzutaten", 335f, 12f, 71f, 3f, fiber = 10f, iron = 2.5f, magnesium = 200f, potassium = 450f, zinc = 2.2f),
        food("Reismehl", "Rice Flour", "Backzutaten", 366f, 6f, 80f, 1f, fiber = 2.4f, iron = 0.4f, magnesium = 35f, potassium = 76f),
        food("Kichererbsenmehl / Besan", "Chickpea Flour / Gram Flour", "Backzutaten", 387f, 22f, 58f, 6.7f, fiber = 11f, iron = 4.9f, magnesium = 166f, potassium = 846f, zinc = 2.8f, calcium = 45f),
        food("Kartoffelmehl / Kartoffelstärke", "Potato Starch", "Backzutaten", 357f, 0.1f, 88f, 0f, potassium = 10f),
        food("Puderzucker", "Powdered Sugar", "Backzutaten", 389f, 0f, 100f, 0f),
        food("Natron", "Baking Soda", "Backzutaten", 0f, 0f, 0f, 0f),

        // ─────────────────────────────────────────────────────────
        //  SAUCEN (erweitert)  (8 items)
        // ─────────────────────────────────────────────────────────
        food("Fischsauce", "Fish Sauce", "Saucen & Wuerzmittel", 35f, 5f, 4f, 0f, iron = 0.5f, potassium = 250f),
        food("Austernsauce", "Oyster Sauce", "Saucen & Wuerzmittel", 51f, 1.4f, 11f, 0.3f, iron = 0.3f, calcium = 7f, potassium = 50f),
        food("Hoisinsauce", "Hoisin Sauce", "Saucen & Wuerzmittel", 220f, 3.3f, 44f, 3.4f, iron = 2f, potassium = 112f, magnesium = 20f),
        food("Teriyaki-Sauce", "Teriyaki Sauce", "Saucen & Wuerzmittel", 89f, 6f, 16f, 0f, iron = 1.5f, potassium = 168f, magnesium = 22f),
        food("Curryketchup", "Curry Ketchup", "Saucen & Wuerzmittel", 130f, 1.5f, 30f, 0.2f, potassium = 250f, vitC = 3f),
        food("Meerrettich-Sahne", "Horseradish Cream", "Saucen & Wuerzmittel", 115f, 2f, 8f, 8f, calcium = 40f, potassium = 120f, vitC = 5f),
        food("Gurkensud / Gewürzgurken-Saft", "Pickle Juice", "Saucen & Wuerzmittel", 10f, 0.1f, 2f, 0f, potassium = 50f, calcium = 3f),
        food("Aioli", "Aioli", "Saucen & Wuerzmittel", 610f, 1.5f, 2f, 65f, potassium = 30f),

        // ─────────────────────────────────────────────────────────
        //  GETREIDE FERTIG GEKOCHT  (8 items)
        // ─────────────────────────────────────────────────────────
        food("Couscous (gekocht)", "Couscous (cooked)", "Getreide & Huelsenfruechte", 112f, 3.8f, 23f, 0.2f, fiber = 1.4f, iron = 0.4f, magnesium = 8f, potassium = 58f),
        food("Bulgur (gekocht)", "Bulgur (cooked)", "Getreide & Huelsenfruechte", 83f, 3.1f, 19f, 0.2f, fiber = 4.5f, iron = 1f, magnesium = 32f, potassium = 68f),
        food("Quinoa (gekocht)", "Quinoa (cooked)", "Getreide & Huelsenfruechte", 120f, 4.4f, 21f, 1.9f, fiber = 2.8f, iron = 1.5f, magnesium = 64f, potassium = 172f, zinc = 1.1f),
        food("Hirse (gekocht)", "Millet (cooked)", "Getreide & Huelsenfruechte", 119f, 3.5f, 23f, 1f, fiber = 1.3f, iron = 0.6f, magnesium = 44f, potassium = 62f),
        food("Buchweizen (gekocht)", "Buckwheat (cooked)", "Getreide & Huelsenfruechte", 92f, 3.4f, 20f, 0.6f, fiber = 2.7f, iron = 0.8f, magnesium = 51f, potassium = 88f),
        food("Polenta (gekocht)", "Polenta (cooked)", "Getreide & Huelsenfruechte", 85f, 2f, 18f, 0.3f, fiber = 1f, iron = 0.6f, magnesium = 8f, potassium = 32f),
        food("Amaranth (gekocht)", "Amaranth (cooked)", "Getreide & Huelsenfruechte", 102f, 4f, 19f, 1.6f, fiber = 2.1f, iron = 2.1f, magnesium = 65f, potassium = 135f, calcium = 47f),
        food("Vollkornreis (gekocht)", "Brown Rice (cooked)", "Getreide & Huelsenfruechte", 111f, 2.6f, 23f, 0.9f, fiber = 1.8f, iron = 0.4f, magnesium = 44f, potassium = 79f),

        // ─────────────────────────────────────────────────────────
        //  EXOTISCHE SUPERFOODS  (8 items)
        // ─────────────────────────────────────────────────────────
        food("Matcha-Pulver", "Matcha Powder", "Nahrungsergaenzung", 310f, 30f, 39f, 5f, fiber = 39f, iron = 17f, calcium = 420f, magnesium = 230f, potassium = 2700f, vitC = 60f),
        food("Moringa-Pulver", "Moringa Powder", "Nahrungsergaenzung", 205f, 27f, 39f, 2.3f, fiber = 19f, iron = 28f, calcium = 2003f, magnesium = 368f, potassium = 1324f, vitC = 17f),
        food("Maca-Pulver", "Maca Powder", "Nahrungsergaenzung", 325f, 14f, 72f, 2.2f, fiber = 8f, iron = 14.7f, calcium = 250f, magnesium = 87f, potassium = 2000f, vitC = 285f),
        food("Kurkuma-Pulver (Bio)", "Organic Turmeric Powder", "Nahrungsergaenzung", 354f, 8f, 65f, 10f, fiber = 21f, iron = 41f, calcium = 183f, magnesium = 193f, potassium = 2525f),
        food("Camu-Camu-Pulver", "Camu Camu Powder", "Nahrungsergaenzung", 370f, 4f, 74f, 0.5f, vitC = 2145f, potassium = 500f, iron = 1.5f),
        food("Baobab-Pulver", "Baobab Powder", "Nahrungsergaenzung", 220f, 3f, 46f, 0.3f, fiber = 50f, vitC = 280f, calcium = 293f, magnesium = 148f, potassium = 2270f, iron = 6f),
        food("Lucuma-Pulver", "Lucuma Powder", "Nahrungsergaenzung", 329f, 4f, 75f, 2.4f, fiber = 9f, iron = 2.4f, calcium = 92f, magnesium = 56f, potassium = 740f),
        food("Ashwagandha-Pulver", "Ashwagandha Powder", "Nahrungsergaenzung", 245f, 4f, 50f, 0.3f, fiber = 32f, iron = 3.3f, calcium = 23f, magnesium = 18f, potassium = 350f),

        // ─────────────────────────────────────────────────────────
        //  DESSERT-ZUTATEN  (6 items)
        // ─────────────────────────────────────────────────────────
        food("Sahnesteif / Sahne-Pulver", "Whipped Cream Stabilizer", "Backzutaten", 395f, 0f, 99f, 0f),
        food("Schokotropfen / Schoko-Chips", "Chocolate Chips", "Backzutaten", 486f, 5f, 60f, 27f, fiber = 5f, iron = 3f, magnesium = 80f, potassium = 350f, calcium = 40f),
        food("Zitronensaft", "Lemon Juice", "Saucen & Wuerzmittel", 22f, 0.4f, 6.9f, 0.2f, vitC = 39f, potassium = 103f, calcium = 6f, magnesium = 6f),
        food("Limettensaft", "Lime Juice", "Saucen & Wuerzmittel", 25f, 0.4f, 8.4f, 0.1f, vitC = 30f, potassium = 117f, calcium = 14f, magnesium = 6f),
        food("Rosenwasser", "Rose Water", "Backzutaten", 0f, 0f, 0f, 0f),
        food("Orangenbluetenwasser", "Orange Blossom Water", "Backzutaten", 0f, 0f, 0f, 0f)
    )
}
