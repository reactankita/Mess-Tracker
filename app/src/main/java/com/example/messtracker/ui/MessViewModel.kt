package com.example.messtracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.messtracker.data.db.MessDatabase
import com.example.messtracker.data.model.*
import com.example.messtracker.data.repository.MessRepository
import com.example.messtracker.reminder.MealReminderScheduler
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.max

data class HomeSummaryState(
    val prepaidBudget: Double = 16500.0,
    val totalSpent: Double = 0.0,
    val remainingBudget: Double = 16500.0,
    val percentUsed: Int = 0,
    val todaySpending: Double = 0.0,
    val averageDailySpending: Double = 0.0,
    val recommendedDailySpending: Double = 0.0,
    val projectedTotalSpending: Double = 0.0,
    val projectedDifference: Double = 0.0, // positive if exceeding budget
    val isOnTrack: Boolean = true,
    val completedDays: Long = 1,
    val remainingDays: Long = 1,
    val totalSemesterDays: Long = 137,
    val todayDateStr: String = "",
    val userName: String = "Student"
)

data class DayDietBreakdown(
    val date: String,
    val selectedNutrient: String, // "Protein", "Carbohydrates", etc.
    val totalValue: Float,        // Total for selected date
    val unit: String,            // "g", "kcal", "mg"
    val targetValue: Float,
    val percentOfTarget: Int,
    val breakfastVal: Float,
    val lunchVal: Float,
    val dinnerVal: Float,
    val extraVal: Float,
    val weeklyHistory: List<Pair<String, Float>> // 7 days (dayName, value)
)

class MessViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MessRepository

    init {
        val db = MessDatabase.getDatabase(application, viewModelScope)
        repository = MessRepository(
            mealRecordDao = db.mealRecordDao(),
            menuDao = db.menuDao(),
            userSettingsDao = db.userSettingsDao(),
            foodDao = db.foodDao(),
            extraFoodDao = db.extraFoodDao(),
            extraChargeDao = db.extraChargeDao()
        )
    }

    val todayDateStr: String = getTodayDateString()

    // State Holders
    val userSettings: StateFlow<UserSettings> = repository.userSettings
        .filterNotNull()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val allMealRecords: StateFlow<List<MealRecord>> = repository.allMealRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExtraCharges: StateFlow<List<ExtraCharge>> = repository.allExtraCharges
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val menuDays: StateFlow<List<MenuDay>> = repository.menuDays
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val foodItems: StateFlow<List<FoodItem>> = repository.allFoodItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExtraFoods: StateFlow<List<ExtraFoodRecord>> = repository.allExtraFoods
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Date for History & Diet (default: today)
    private val _selectedDate = MutableStateFlow(todayDateStr)
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Selected Nutrient for Diet screen
    private val _selectedNutrient = MutableStateFlow("Protein")
    val selectedNutrient: StateFlow<String> = _selectedNutrient.asStateFlow()

    // Selected Date's Meal Records
    val selectedDateMeals: StateFlow<List<MealRecord>> = _selectedDate
        .flatMapLatest { date -> repository.getMealRecordsForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Date's Extra Charges
    val selectedDateExtraCharges: StateFlow<List<ExtraCharge>> = _selectedDate
        .flatMapLatest { date -> repository.getExtraChargesForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Date's Extra Foods
    val selectedDateExtraFoods: StateFlow<List<ExtraFoodRecord>> = _selectedDate
        .flatMapLatest { date -> repository.getExtraFoodForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Today's Meals
    val todayMeals: StateFlow<List<MealRecord>> = repository.getMealRecordsForDate(todayDateStr)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Today's Extra Charges
    val todayExtraCharges: StateFlow<List<ExtraCharge>> = repository.getExtraChargesForDate(todayDateStr)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Home Summary calculation
    val homeSummary: StateFlow<HomeSummaryState> = combine(
        userSettings,
        allMealRecords,
        allExtraCharges,
        todayMeals,
        todayExtraCharges
    ) { settings, records, extraCharges, todayRecs, todayExtras ->
        calculateHomeSummary(settings, records, extraCharges, todayRecs, todayExtras, todayDateStr)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeSummaryState())

    // Diet activity breakdown for selected date & selected nutrient
    val dietBreakdown: StateFlow<DayDietBreakdown> = combine(
        _selectedDate,
        _selectedNutrient,
        userSettings,
        allMealRecords,
        allExtraFoods
    ) { date, nutrient, settings, records, extraFoodsList ->
        calculateDietBreakdown(date, nutrient, settings, records, extraFoodsList)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), calculateDietBreakdown(todayDateStr, "Protein", UserSettings(), emptyList(), emptyList()))

    fun setSelectedDate(dateStr: String) {
        _selectedDate.value = dateStr
    }

    fun setSelectedNutrient(nutrient: String) {
        _selectedNutrient.value = nutrient
    }

    fun recordMeal(date: String, mealType: MealType, status: MealStatus) {
        viewModelScope.launch {
            repository.recordMeal(date, mealType, status)
        }
    }

    fun saveUserSettings(settings: UserSettings) {
        viewModelScope.launch {
            repository.saveUserSettings(settings)
            MealReminderScheduler.scheduleDailyReminder(
                getApplication<Application>().applicationContext,
                settings
            )
        }
    }

    fun updateMenuDays(days: List<MenuDay>) {
        viewModelScope.launch {
            repository.updateMenuDays(days)
        }
    }

    fun addExtraCharge(date: String, itemName: String, amount: Double) {
        viewModelScope.launch {
            repository.addExtraCharge(date, itemName, amount)
        }
    }

    fun deleteExtraCharge(id: Int) {
        viewModelScope.launch {
            repository.deleteExtraCharge(id)
        }
    }

    fun addExtraFood(record: ExtraFoodRecord) {
        viewModelScope.launch {
            repository.addExtraFood(record)
        }
    }

    fun deleteExtraFood(id: Int) {
        viewModelScope.launch {
            repository.deleteExtraFood(id)
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
        }
    }

    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    private fun calculateHomeSummary(
        settings: UserSettings,
        records: List<MealRecord>,
        extraCharges: List<ExtraCharge>,
        todayRecords: List<MealRecord>,
        todayExtraCharges: List<ExtraCharge>,
        todayStr: String
    ): HomeSummaryState {
        val prepaid = settings.prepaidBudget
        val totalSpent = records.sumOf { it.cost } + extraCharges.sumOf { it.amount }
        val remaining = prepaid - totalSpent
        val percentUsed = if (prepaid > 0) ((totalSpent / prepaid) * 100).toInt().coerceIn(0, 100) else 0

        val todaySpending = todayRecords.sumOf { it.cost } + todayExtraCharges.sumOf { it.amount }

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val startDate = try { sdf.parse(settings.startDate) ?: Date() } catch (e: Exception) { Date() }
        val endDate = try { sdf.parse(settings.endDate) ?: Date() } catch (e: Exception) { Date() }
        val today = try { sdf.parse(todayStr) ?: Date() } catch (e: Exception) { Date() }

        val msPerDay = 1000L * 60 * 60 * 24
        val totalSemesterDays = max(1L, (endDate.time - startDate.time) / msPerDay + 1)
        val completedDays = max(1L, (today.time - startDate.time) / msPerDay + 1)
        val remainingDays = max(1L, (endDate.time - today.time) / msPerDay)

        val averageDailySpending = if (completedDays > 0) totalSpent / completedDays else 0.0
        val recommendedDailySpending = if (remainingDays > 0) max(0.0, remaining / remainingDays) else 0.0
        val projectedTotalSpending = averageDailySpending * totalSemesterDays
        val projectedDiff = projectedTotalSpending - prepaid

        return HomeSummaryState(
            prepaidBudget = prepaid,
            totalSpent = totalSpent,
            remainingBudget = remaining,
            percentUsed = percentUsed,
            todaySpending = todaySpending,
            averageDailySpending = averageDailySpending,
            recommendedDailySpending = recommendedDailySpending,
            projectedTotalSpending = projectedTotalSpending,
            projectedDifference = projectedDiff,
            isOnTrack = projectedDiff <= 0,
            completedDays = completedDays,
            remainingDays = remainingDays,
            totalSemesterDays = totalSemesterDays,
            todayDateStr = todayStr,
            userName = settings.userName
        )
    }

    private fun calculateDietBreakdown(
        dateStr: String,
        nutrient: String,
        settings: UserSettings,
        allRecords: List<MealRecord>,
        allExtraFoods: List<ExtraFoodRecord>
    ): DayDietBreakdown {
        val target = when (nutrient) {
            "Protein" -> settings.targetProtein
            "Carbohydrates" -> settings.targetCarbs
            "Fibre" -> settings.targetFibre
            "Fat" -> settings.targetFat
            "Calories" -> settings.targetCalories
            "Calcium" -> settings.targetCalcium
            "Iron" -> settings.targetIron
            else -> settings.targetProtein
        }

        val unit = when (nutrient) {
            "Calories" -> "kcal"
            "Calcium", "Iron" -> "mg"
            else -> "g"
        }

        // Helper to get nutrition estimate for a recorded meal
        fun getMealNutrientVal(meal: MealRecord?, nutrientName: String): Float {
            if (meal == null || meal.status == MealStatus.SKIPPED.name || meal.status == MealStatus.NOT_MARKED.name) return 0f
            val isVeg = meal.status == MealStatus.VEG.name || meal.status == MealStatus.CONSUMED.name
            return when (meal.mealType) {
                "BREAKFAST" -> when (nutrientName) {
                    "Protein" -> 22f
                    "Carbohydrates" -> 55f
                    "Fibre" -> 4f
                    "Fat" -> 16f
                    "Calories" -> 420f
                    "Calcium" -> 320f
                    "Iron" -> 3.5f
                    else -> 0f
                }
                "LUNCH" -> if (isVeg) {
                    when (nutrientName) {
                        "Protein" -> 25f
                        "Carbohydrates" -> 85f
                        "Fibre" -> 10f
                        "Fat" -> 14f
                        "Calories" -> 580f
                        "Calcium" -> 210f
                        "Iron" -> 4.2f
                        else -> 0f
                    }
                } else {
                    when (nutrientName) {
                        "Protein" -> 38f
                        "Carbohydrates" -> 80f
                        "Fibre" -> 8f
                        "Fat" -> 20f
                        "Calories" -> 680f
                        "Calcium" -> 180f
                        "Iron" -> 4.8f
                        else -> 0f
                    }
                }
                "DINNER" -> if (isVeg) {
                    when (nutrientName) {
                        "Protein" -> 21f
                        "Carbohydrates" -> 80f
                        "Fibre" -> 8f
                        "Fat" -> 12f
                        "Calories" -> 520f
                        "Calcium" -> 190f
                        "Iron" -> 3.8f
                        else -> 0f
                    }
                } else {
                    when (nutrientName) {
                        "Protein" -> 30f
                        "Carbohydrates" -> 75f
                        "Fibre" -> 7f
                        "Fat" -> 18f
                        "Calories" -> 600f
                        "Calcium" -> 160f
                        "Iron" -> 4.0f
                        else -> 0f
                    }
                }
                else -> 0f
            }
        }

        fun getExtraNutrientVal(records: List<ExtraFoodRecord>, nutrientName: String): Float {
            return records.sumOf { record ->
                when (nutrientName) {
                    "Protein" -> record.protein.toDouble()
                    "Carbohydrates" -> record.carbs.toDouble()
                    "Fibre" -> record.fibre.toDouble()
                    "Fat" -> record.fat.toDouble()
                    "Calories" -> record.calories.toDouble()
                    "Calcium" -> record.calcium.toDouble()
                    "Iron" -> record.iron.toDouble()
                    else -> 0.0
                }
            }.toFloat()
        }

        val selectedDateRecs = allRecords.filter { it.date == dateStr }
        val bfastMeal = selectedDateRecs.find { it.mealType == "BREAKFAST" }
        val lunchMeal = selectedDateRecs.find { it.mealType == "LUNCH" }
        val dinnerMeal = selectedDateRecs.find { it.mealType == "DINNER" }

        val bfastVal = getMealNutrientVal(bfastMeal, nutrient)
        val lunchVal = getMealNutrientVal(lunchMeal, nutrient)
        val dinnerVal = getMealNutrientVal(dinnerMeal, nutrient)

        val selectedDateExtras = allExtraFoods.filter { it.date == dateStr }
        val extraVal = getExtraNutrientVal(selectedDateExtras, nutrient)

        val totalVal = bfastVal + lunchVal + dinnerVal + extraVal
        val percentOfTarget = if (target > 0) ((totalVal / target) * 100).toInt().coerceIn(0, 200) else 0

        // Weekly history calculation (last 7 days ending at selected date)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayNameSdf = SimpleDateFormat("EEE", Locale.US)
        val weeklyHistory = mutableListOf<Pair<String, Float>>()

        try {
            val curDate = sdf.parse(dateStr) ?: Date()
            val cal = Calendar.getInstance().apply { time = curDate }
            cal.add(Calendar.DAY_OF_YEAR, -6)

            for (i in 0..6) {
                val loopDateStr = sdf.format(cal.time)
                val dayLabel = dayNameSdf.format(cal.time)

                val dayRecs = allRecords.filter { it.date == loopDateStr }
                val dayBfast = dayRecs.find { it.mealType == "BREAKFAST" }
                val dayLunch = dayRecs.find { it.mealType == "LUNCH" }
                val dayDinner = dayRecs.find { it.mealType == "DINNER" }

                val dayExtras = allExtraFoods.filter { it.date == loopDateStr }
                val dayExtraTotal = getExtraNutrientVal(dayExtras, nutrient)

                val dayTotal = getMealNutrientVal(dayBfast, nutrient) +
                        getMealNutrientVal(dayLunch, nutrient) +
                        getMealNutrientVal(dayDinner, nutrient) +
                        dayExtraTotal

                weeklyHistory.add(Pair(dayLabel, dayTotal))
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
        } catch (e: Exception) {
            weeklyHistory.addAll(
                listOf("Mon" to 0f, "Tue" to 0f, "Wed" to 0f, "Thu" to 0f, "Fri" to 0f, "Sat" to 0f, "Sun" to 0f)
            )
        }

        return DayDietBreakdown(
            date = dateStr,
            selectedNutrient = nutrient,
            totalValue = totalVal,
            unit = unit,
            targetValue = target,
            percentOfTarget = percentOfTarget,
            breakfastVal = bfastVal,
            lunchVal = lunchVal,
            dinnerVal = dinnerVal,
            extraVal = extraVal,
            weeklyHistory = weeklyHistory
        )
    }
}
