package com.example.messtracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MealType {
    BREAKFAST, LUNCH, DINNER
}

enum class MealStatus {
    NOT_MARKED,
    CONSUMED, // Used for Breakfast
    VEG,      // Used for Lunch/Dinner
    NON_VEG,  // Used for Lunch/Dinner
    SKIPPED   // ₹0 cost
}

@Entity(tableName = "meal_records")
data class MealRecord(
    @PrimaryKey val id: String, // format: "yyyy-MM-dd_MEAL_TYPE"
    val date: String,           // format: "yyyy-MM-dd"
    val mealType: String,       // "BREAKFAST", "LUNCH", "DINNER"
    val status: String,         // MealStatus name
    val cost: Double,           // Cost charged for this meal
    val menuDescription: String, // Menu text at the time of recording
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "menu_days")
data class MenuDay(
    @PrimaryKey val dayOfWeek: String, // "MONDAY", "TUESDAY", ... "SATURDAY"
    val breakfastMenu: String,
    val lunchMenu: String,
    val dinnerMenu: String,
    val breakfastTime: String = "8:00-9:00 am",
    val lunchTime: String = "1:00-2:00 pm",
    val dinnerTime: String = "8:00-9:00 pm"
)

@Entity(tableName = "user_settings")
data class UserSettings(
    @PrimaryKey val id: Int = 1,
    val userName: String = "Student",
    val startDate: String = "2026-08-01",
    val endDate: String = "2026-12-15",
    val prepaidBudget: Double = 16500.0,
    val breakfastPrice: Double = 50.0,
    val lunchVegPrice: Double = 80.0,
    val lunchNonVegPrice: Double = 90.0,
    val dinnerVegPrice: Double = 80.0,
    val dinnerNonVegPrice: Double = 90.0,
    val dailyReminderEnabled: Boolean = true,
    val dailyReminderTime: String = "21:00",
    val bfastTime: String = "09:15",
    val lunchTime: String = "14:15",
    val dinnerTime: String = "21:15",
    val bfastEnabled: Boolean = true,
    val lunchEnabled: Boolean = true,
    val dinnerEnabled: Boolean = true,
    val targetProtein: Float = 75f,
    val targetCarbs: Float = 250f,
    val targetFibre: Float = 25f,
    val targetFat: Float = 60f,
    val targetCalories: Float = 2000f,
    val targetCalcium: Float = 1000f,
    val targetIron: Float = 18f,
    val isDarkMode: Boolean = true
)

@Entity(tableName = "food_items")
data class FoodItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val unit: String = "serving",
    val protein: Float = 0f,    // in grams
    val carbs: Float = 0f,      // in grams
    val fibre: Float = 0f,      // in grams
    val fat: Float = 0f,        // in grams
    val calories: Float = 0f,   // kcal
    val calcium: Float = 0f,
    val iron: Float = 0f
)

@Entity(tableName = "extra_charges")
data class ExtraCharge(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // "yyyy-MM-dd"
    val itemName: String,
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "extra_food_records")
data class ExtraFoodRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // "yyyy-MM-dd"
    val foodName: String,
    val quantity: Int = 1,
    val protein: Float = 0f,
    val carbs: Float = 0f,
    val fibre: Float = 0f,
    val fat: Float = 0f,
    val calories: Float = 0f,
    val calcium: Float = 0f,
    val iron: Float = 0f
)
