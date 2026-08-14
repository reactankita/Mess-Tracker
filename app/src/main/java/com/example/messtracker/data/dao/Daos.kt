package com.example.messtracker.data.dao

import androidx.room.*
import com.example.messtracker.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MealRecordDao {
    @Query("SELECT * FROM meal_records WHERE date = :date")
    fun getMealRecordsForDate(date: String): Flow<List<MealRecord>>

    @Query("SELECT * FROM meal_records WHERE date = :date")
    suspend fun getMealRecordsForDateSync(date: String): List<MealRecord>

    @Query("SELECT * FROM meal_records")
    fun getAllMealRecords(): Flow<List<MealRecord>>

    @Query("SELECT * FROM meal_records")
    suspend fun getAllMealRecordsSync(): List<MealRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(record: MealRecord)

    @Query("DELETE FROM meal_records WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM meal_records")
    suspend fun deleteAll()
}

@Dao
interface MenuDao {
    @Query("SELECT * FROM menu_days")
    fun getAllMenuDays(): Flow<List<MenuDay>>

    @Query("SELECT * FROM menu_days WHERE dayOfWeek = :day")
    suspend fun getMenuForDay(day: String): MenuDay?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateMenuDays(days: List<MenuDay>)

    @Query("DELETE FROM menu_days")
    suspend fun deleteAll()
}

@Dao
interface UserSettingsDao {
    @Query("SELECT * FROM user_settings WHERE id = 1")
    fun getUserSettings(): Flow<UserSettings?>

    @Query("SELECT * FROM user_settings WHERE id = 1")
    suspend fun getUserSettingsSync(): UserSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserSettings(settings: UserSettings)

    @Query("DELETE FROM user_settings")
    suspend fun deleteAll()
}

@Dao
interface FoodDao {
    @Query("SELECT * FROM food_items ORDER BY name ASC")
    fun getAllFoodItems(): Flow<List<FoodItem>>

    @Query("SELECT * FROM food_items WHERE name LIKE :query LIMIT 10")
    suspend fun searchFoodItems(query: String): List<FoodItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItems(items: List<FoodItem>)

    @Query("DELETE FROM food_items")
    suspend fun deleteAll()
}

@Dao
interface ExtraChargeDao {
    @Query("SELECT * FROM extra_charges WHERE date = :date ORDER BY timestamp ASC")
    fun getExtraChargesForDate(date: String): Flow<List<ExtraCharge>>

    @Query("SELECT * FROM extra_charges ORDER BY timestamp ASC")
    fun getAllExtraCharges(): Flow<List<ExtraCharge>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtraCharge(charge: ExtraCharge)

    @Query("DELETE FROM extra_charges WHERE id = :id")
    suspend fun deleteExtraCharge(id: Int)

    @Query("DELETE FROM extra_charges")
    suspend fun deleteAll()
}

@Dao
interface ExtraFoodDao {
    @Query("SELECT * FROM extra_food_records WHERE date = :date")
    fun getExtraFoodForDate(date: String): Flow<List<ExtraFoodRecord>>

    @Query("SELECT * FROM extra_food_records WHERE date = :date")
    suspend fun getExtraFoodForDateSync(date: String): List<ExtraFoodRecord>

    @Query("SELECT * FROM extra_food_records")
    fun getAllExtraFoods(): Flow<List<ExtraFoodRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtraFood(record: ExtraFoodRecord)

    @Query("DELETE FROM extra_food_records WHERE id = :id")
    suspend fun deleteExtraFood(id: Int)

    @Query("DELETE FROM extra_food_records")
    suspend fun deleteAll()
}
