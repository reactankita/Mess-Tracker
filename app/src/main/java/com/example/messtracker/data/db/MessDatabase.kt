package com.example.messtracker.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.messtracker.data.dao.*
import com.example.messtracker.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        MealRecord::class,
        MenuDay::class,
        UserSettings::class,
        FoodItem::class,
        ExtraFoodRecord::class,
        ExtraCharge::class
    ],
    version = 4,
    exportSchema = false
)
abstract class MessDatabase : RoomDatabase() {
    abstract fun mealRecordDao(): MealRecordDao
    abstract fun menuDao(): MenuDao
    abstract fun userSettingsDao(): UserSettingsDao
    abstract fun foodDao(): FoodDao
    abstract fun extraFoodDao(): ExtraFoodDao
    abstract fun extraChargeDao(): ExtraChargeDao

    companion object {
        @Volatile
        private var INSTANCE: MessDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): MessDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MessDatabase::class.java,
                    "mess_tracker_database"
                )
                    .addCallback(MessDatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class MessDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database)
                }
            }
        }

        suspend fun populateDatabase(db: MessDatabase) {
            // Seed initial User Settings
            val settingsDao = db.userSettingsDao()
            if (settingsDao.getUserSettingsSync() == null) {
                settingsDao.saveUserSettings(UserSettings())
            }

            // Seed Menu
            val menuDao = db.menuDao()
            val initialMenu = listOf(
                MenuDay(
                    dayOfWeek = "MONDAY",
                    breakfastMenu = "PURI BHAJI + MILK + TEA",
                    lunchMenu = "DAL + RICE + CHAPATTI + SALAD + CHANAYA RAS + MIRCHI FRY + CURD",
                    dinnerMenu = "DAL + JEERA RICE + CHAPATTI + MIX VEG + KAPA + CUSTARD/KHEER/GULAAB JAMUN"
                ),
                MenuDay(
                    dayOfWeek = "TUESDAY",
                    breakfastMenu = "IDLI SAMBAR + CHUTNEY + TEA + MILK",
                    lunchMenu = "DAL + RICE + CHAPATTI + SALAD + PAPAD + RAJMA/FISH CURRY + SOLKADI",
                    dinnerMenu = "DAL + RICE + CHAPATTI + PAPAD + GOBI MANCHURIAN / EGG MASALA"
                ),
                MenuDay(
                    dayOfWeek = "WEDNESDAY",
                    breakfastMenu = "BREAD OMELET / SANDWICH + TEA + MILK",
                    lunchMenu = "DAL + RICE + CHAPATTI + SALAD + PAPAD + CHICKEN/PANEER + SOLKADI",
                    dinnerMenu = "DAL + RICE + CHAPATTI + PAPAD + EGG BHURJI / BHINDI FRY"
                ),
                MenuDay(
                    dayOfWeek = "THURSDAY",
                    breakfastMenu = "MISAL PAV + TEA + MILK + EGG / BANANA",
                    lunchMenu = "MASOOR DAL + RICE + CHAPATTI + SALAD + PAPAD + CABBAGE + CURD",
                    dinnerMenu = "PULAAV + PURI CHOLE + ICE CREAM / FRUIT"
                ),
                MenuDay(
                    dayOfWeek = "FRIDAY",
                    breakfastMenu = "POHA + TEA + MILK + BANANA",
                    lunchMenu = "DAL + RICE + CHAPATTI + SALAD + POTATO BHAJI/FISH CURRY + SOLKADI",
                    dinnerMenu = "FRIED RICE + CHILI POTATO/CHICKEN DRY FRY + PAPAD"
                ),
                MenuDay(
                    dayOfWeek = "SATURDAY",
                    breakfastMenu = "SET DOSA + TEA + MILK",
                    lunchMenu = "DAL + RICE + CHAPATTI + SALAD + LEAFY VEG / FISH CURRY + SOLKADI",
                    dinnerMenu = "DAL + RICE + CHAPATTI + PAPAD + BHINDI FRY"
                )
            )
            menuDao.insertOrUpdateMenuDays(initialMenu)

            // Seed Food Database
            val foodDao = db.foodDao()
            val initialFoods = listOf(
                FoodItem(name = "Puri", unit = "1 pc", protein = 2f, carbs = 15f, fibre = 1f, fat = 6f, calories = 120f, calcium = 10f, iron = 0.8f),
                FoodItem(name = "Bhaji", unit = "1 bowl", protein = 3f, carbs = 18f, fibre = 4f, fat = 5f, calories = 130f, calcium = 30f, iron = 1.5f),
                FoodItem(name = "Milk", unit = "1 cup", protein = 8f, carbs = 12f, fibre = 0f, fat = 8f, calories = 150f, calcium = 280f, iron = 0.1f),
                FoodItem(name = "Tea", unit = "1 cup", protein = 1f, carbs = 8f, fibre = 0f, fat = 2f, calories = 50f, calcium = 40f, iron = 0.1f),
                FoodItem(name = "Idli", unit = "1 pc", protein = 2f, carbs = 12f, fibre = 1f, fat = 0.2f, calories = 60f, calcium = 12f, iron = 0.5f),
                FoodItem(name = "Sambar", unit = "1 bowl", protein = 4f, carbs = 14f, fibre = 3f, fat = 3f, calories = 100f, calcium = 25f, iron = 1.2f),
                FoodItem(name = "Chutney", unit = "1 tbsp", protein = 0.5f, carbs = 2f, fibre = 1f, fat = 3f, calories = 35f, calcium = 10f, iron = 0.3f),
                FoodItem(name = "Bread Omelet", unit = "1 serving", protein = 12f, carbs = 22f, fibre = 1.5f, fat = 10f, calories = 230f, calcium = 60f, iron = 2.0f),
                FoodItem(name = "Misal Pav", unit = "1 plate", protein = 10f, carbs = 45f, fibre = 6f, fat = 12f, calories = 330f, calcium = 50f, iron = 3.0f),
                FoodItem(name = "Banana", unit = "1 medium", protein = 1.3f, carbs = 27f, fibre = 3.1f, fat = 0.3f, calories = 105f, calcium = 6f, iron = 0.3f),
                FoodItem(name = "Poha", unit = "1 bowl", protein = 4f, carbs = 35f, fibre = 2.5f, fat = 6f, calories = 210f, calcium = 20f, iron = 2.1f),
                FoodItem(name = "Set Dosa", unit = "1 serving", protein = 6f, carbs = 40f, fibre = 3f, fat = 7f, calories = 240f, calcium = 25f, iron = 1.8f),
                FoodItem(name = "Dal", unit = "1 bowl", protein = 7f, carbs = 20f, fibre = 5f, fat = 4f, calories = 140f, calcium = 35f, iron = 2.0f),
                FoodItem(name = "Rice / Jeera Rice", unit = "1 bowl", protein = 3f, carbs = 38f, fibre = 1f, fat = 1f, calories = 175f, calcium = 10f, iron = 0.4f),
                FoodItem(name = "Chapatti", unit = "1 pc", protein = 3f, carbs = 18f, fibre = 2.5f, fat = 1.5f, calories = 100f, calcium = 15f, iron = 1.2f),
                FoodItem(name = "Salad", unit = "1 bowl", protein = 1f, carbs = 5f, fibre = 2f, fat = 0.2f, calories = 25f, calcium = 20f, iron = 0.6f),
                FoodItem(name = "Papad", unit = "1 pc", protein = 1.5f, carbs = 4f, fibre = 0.8f, fat = 1f, calories = 30f, calcium = 15f, iron = 0.5f),
                FoodItem(name = "Rajma", unit = "1 bowl", protein = 9f, carbs = 24f, fibre = 7f, fat = 4f, calories = 170f, calcium = 45f, iron = 2.8f),
                FoodItem(name = "Fish Curry", unit = "1 bowl", protein = 18f, carbs = 6f, fibre = 1f, fat = 9f, calories = 180f, calcium = 50f, iron = 1.5f),
                FoodItem(name = "Chicken Curry", unit = "1 bowl", protein = 22f, carbs = 5f, fibre = 1f, fat = 11f, calories = 210f, calcium = 30f, iron = 1.8f),
                FoodItem(name = "Paneer Curry", unit = "1 bowl", protein = 12f, carbs = 8f, fibre = 2f, fat = 16f, calories = 230f, calcium = 220f, iron = 0.8f),
                FoodItem(name = "Curd / Solkadi", unit = "1 serving", protein = 4f, carbs = 6f, fibre = 0f, fat = 4f, calories = 75f, calcium = 140f, iron = 0.2f),
                FoodItem(name = "Fried Rice", unit = "1 bowl", protein = 5f, carbs = 42f, fibre = 2f, fat = 6f, calories = 240f, calcium = 20f, iron = 1.0f),
                FoodItem(name = "Puri Chole", unit = "1 plate", protein = 11f, carbs = 52f, fibre = 8f, fat = 14f, calories = 380f, calcium = 60f, iron = 3.2f),
                FoodItem(name = "Dessert / Sweet", unit = "1 serving", protein = 3f, carbs = 25f, fibre = 0.5f, fat = 7f, calories = 170f, calcium = 90f, iron = 0.3f)
            )
            foodDao.insertFoodItems(initialFoods)
        }
    }
}
