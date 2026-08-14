package com.example.messtracker.data.repository

import com.example.messtracker.data.dao.*
import com.example.messtracker.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

class MessRepository(
    private val mealRecordDao: MealRecordDao,
    private val menuDao: MenuDao,
    private val userSettingsDao: UserSettingsDao,
    private val foodDao: FoodDao,
    private val extraFoodDao: ExtraFoodDao,
    private val extraChargeDao: ExtraChargeDao
) {
    val userSettings: Flow<UserSettings?> = userSettingsDao.getUserSettings()
    val allMealRecords: Flow<List<MealRecord>> = mealRecordDao.getAllMealRecords()
    val allExtraCharges: Flow<List<ExtraCharge>> = extraChargeDao.getAllExtraCharges()
    val menuDays: Flow<List<MenuDay>> = menuDao.getAllMenuDays()
    val allFoodItems: Flow<List<FoodItem>> = foodDao.getAllFoodItems()
    val allExtraFoods: Flow<List<ExtraFoodRecord>> = extraFoodDao.getAllExtraFoods()

    fun getMealRecordsForDate(date: String): Flow<List<MealRecord>> =
        mealRecordDao.getMealRecordsForDate(date)

    fun getExtraChargesForDate(date: String): Flow<List<ExtraCharge>> =
        extraChargeDao.getExtraChargesForDate(date)

    fun getExtraFoodForDate(date: String): Flow<List<ExtraFoodRecord>> =
        extraFoodDao.getExtraFoodForDate(date)

    suspend fun getMenuForDate(date: String): StringPairMenu {
        val dayOfWeek = getDayOfWeekFromDate(date)
        val menuDay = menuDao.getMenuForDay(dayOfWeek)
        return StringPairMenu(
            breakfast = menuDay?.breakfastMenu ?: "Standard Breakfast",
            lunch = menuDay?.lunchMenu ?: "Standard Lunch",
            dinner = menuDay?.dinnerMenu ?: "Standard Dinner"
        )
    }

    suspend fun recordMeal(
        date: String,
        mealType: MealType,
        status: MealStatus,
        overridePrice: Double? = null,
        overrideMenu: String? = null
    ) {
        val settings = userSettingsDao.getUserSettingsSync() ?: UserSettings()
        val cost = when {
            status == MealStatus.SKIPPED || status == MealStatus.NOT_MARKED -> 0.0
            overridePrice != null -> overridePrice
            mealType == MealType.BREAKFAST -> if (status == MealStatus.CONSUMED) settings.breakfastPrice else 0.0
            mealType == MealType.LUNCH -> when (status) {
                MealStatus.VEG -> settings.lunchVegPrice
                MealStatus.NON_VEG -> settings.lunchNonVegPrice
                else -> 0.0
            }
            mealType == MealType.DINNER -> when (status) {
                MealStatus.VEG -> settings.dinnerVegPrice
                MealStatus.NON_VEG -> settings.dinnerNonVegPrice
                else -> 0.0
            }
            else -> 0.0
        }

        val menuText = overrideMenu ?: run {
            val dayOfWeek = getDayOfWeekFromDate(date)
            val menuDay = menuDao.getMenuForDay(dayOfWeek)
            when (mealType) {
                MealType.BREAKFAST -> menuDay?.breakfastMenu ?: "Puri Bhaji / Tea / Milk"
                MealType.LUNCH -> menuDay?.lunchMenu ?: "Dal, Rice, Chapatti, Salad"
                MealType.DINNER -> menuDay?.dinnerMenu ?: "Dal, Rice, Chapatti, Veg / Special"
            }
        }

        val recordId = "${date}_${mealType.name}"
        val record = MealRecord(
            id = recordId,
            date = date,
            mealType = mealType.name,
            status = status.name,
            cost = cost,
            menuDescription = menuText,
            timestamp = System.currentTimeMillis()
        )
        mealRecordDao.insertOrUpdate(record)
    }

    suspend fun saveUserSettings(settings: UserSettings) {
        userSettingsDao.saveUserSettings(settings)
    }

    suspend fun updateMenuDays(days: List<MenuDay>) {
        menuDao.insertOrUpdateMenuDays(days)
    }

    suspend fun addExtraFood(record: ExtraFoodRecord) {
        extraFoodDao.insertExtraFood(record)
    }

    suspend fun deleteExtraFood(id: Int) {
        extraFoodDao.deleteExtraFood(id)
    }

    suspend fun addExtraCharge(date: String, itemName: String, amount: Double) {
        val charge = ExtraCharge(date = date, itemName = itemName, amount = amount)
        extraChargeDao.insertExtraCharge(charge)
    }

    suspend fun deleteExtraCharge(id: Int) {
        extraChargeDao.deleteExtraCharge(id)
    }

    suspend fun resetAllData() {
        mealRecordDao.deleteAll()
        extraFoodDao.deleteAll()
        extraChargeDao.deleteAll()
        userSettingsDao.saveUserSettings(UserSettings())
    }

    private fun getDayOfWeekFromDate(dateStr: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = sdf.parse(dateStr) ?: return "MONDAY"
            val cal = Calendar.getInstance().apply { time = date }
            when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> "MONDAY"
                Calendar.TUESDAY -> "TUESDAY"
                Calendar.WEDNESDAY -> "WEDNESDAY"
                Calendar.THURSDAY -> "THURSDAY"
                Calendar.FRIDAY -> "FRIDAY"
                Calendar.SATURDAY -> "SATURDAY"
                Calendar.SUNDAY -> "SUNDAY"
                else -> "MONDAY"
            }
        } catch (e: Exception) {
            "MONDAY"
        }
    }
}

data class StringPairMenu(
    val breakfast: String,
    val lunch: String,
    val dinner: String
)
