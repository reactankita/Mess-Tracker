package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.messtracker.data.model.ExtraCharge
import com.example.messtracker.data.model.MealRecord
import com.example.messtracker.data.model.MealStatus
import com.example.messtracker.data.model.MealType
import com.example.messtracker.data.model.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Mess Tracker", appName)
  }

  @Test
  fun `test meal price calculation with default settings`() {
    val settings = UserSettings()
    val bfast = MealRecord(
      id = "2026-08-14_BREAKFAST",
      date = "2026-08-14",
      mealType = MealType.BREAKFAST.name,
      status = MealStatus.CONSUMED.name,
      cost = settings.breakfastPrice,
      menuDescription = "Puri Bhaji"
    )
    val lunch = MealRecord(
      id = "2026-08-14_LUNCH",
      date = "2026-08-14",
      mealType = MealType.LUNCH.name,
      status = MealStatus.NON_VEG.name,
      cost = settings.lunchNonVegPrice,
      menuDescription = "Chicken Curry"
    )
    val dinner = MealRecord(
      id = "2026-08-14_DINNER",
      date = "2026-08-14",
      mealType = MealType.DINNER.name,
      status = MealStatus.SKIPPED.name,
      cost = 0.0,
      menuDescription = "Mix Veg"
    )
    val extraMilk = ExtraCharge(
      id = 1,
      date = "2026-08-14",
      itemName = "Milk",
      amount = 20.0
    )

    val dayMeals = listOf(bfast, lunch, dinner)
    val dayExtras = listOf(extraMilk)

    val totalDayCost = dayMeals.sumOf { it.cost } + dayExtras.sumOf { it.amount }
    // 50 (bfast) + 90 (non-veg lunch) + 0 (skipped dinner) + 20 (milk) = 160
    assertEquals(160.0, totalDayCost, 0.001)

    val remaining = settings.prepaidBudget - totalDayCost
    assertEquals(16500.0 - 160.0, remaining, 0.001)
  }
}

