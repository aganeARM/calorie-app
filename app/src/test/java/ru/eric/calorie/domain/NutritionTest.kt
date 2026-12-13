package ru.eric.calorie.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionTest {

    @Test
    fun `bmr uses mifflin formula for male`() {
        assertEquals(1748.75, Nutrition.bmr(Sex.MALE, 75, 175, 20), 0.01)
    }

    @Test
    fun `bmr uses mifflin formula for female`() {
        assertEquals(1582.75, Nutrition.bmr(Sex.FEMALE, 75, 175, 20), 0.01)
    }

    @Test
    fun `daily norm for loss applies deficit`() {
        assertEquals(1679, Nutrition.dailyNorm(Sex.MALE, 75, 175, 20, Goal.LOSE))
    }

    @Test
    fun `daily norm for keeping equals energy need`() {
        assertEquals(2099, Nutrition.dailyNorm(Sex.MALE, 75, 175, 20, Goal.KEEP))
    }

    @Test
    fun `daily norm for gain applies surplus`() {
        assertEquals(2308, Nutrition.dailyNorm(Sex.MALE, 75, 175, 20, Goal.GAIN))
    }

    @Test
    fun `female norm is lower than male for same data`() {
        val male = Nutrition.dailyNorm(Sex.MALE, 75, 175, 20, Goal.KEEP)
        val female = Nutrition.dailyNorm(Sex.FEMALE, 75, 175, 20, Goal.KEEP)
        assertEquals(1899, female)
        assertTrue(female < male)
    }

    @Test
    fun `water norm is three percent of weight`() {
        assertEquals(2.3, Nutrition.waterNorm(75), 0.001)
    }

    @Test
    fun `portion calories are recalculated for grams`() {
        assertEquals(165, Nutrition.kcal(165.0, 100))
        assertEquals(248, Nutrition.kcal(165.0, 150))
    }

    @Test
    fun `macros are scaled for grams`() {
        assertEquals(46.5, Nutrition.scalePer100(31.0, 150), 0.001)
        assertEquals(5.4, Nutrition.scalePer100(3.6, 150), 0.001)
    }

    @Test
    fun `limit is exceeded only above the norm`() {
        assertFalse(Nutrition.isOverLimit(1679, 1679))
        assertTrue(Nutrition.isOverLimit(1680, 1679))
    }

    @Test
    fun `remaining never goes negative and excess starts above norm`() {
        assertEquals(0, Nutrition.remaining(2000, 1679))
        assertEquals(321, Nutrition.excess(2000, 1679))
        assertEquals(0, Nutrition.excess(1600, 1679))
    }

    @Test
    fun `validation rejects nonsense values`() {
        assertTrue(Nutrition.isValidWeight(75))
        assertFalse(Nutrition.isValidWeight(10))
        assertTrue(Nutrition.isValidAge(20))
        assertFalse(Nutrition.isValidAge(5))
        assertTrue(Nutrition.isValidHeight(175))
        assertFalse(Nutrition.isValidHeight(50))
        assertTrue(Nutrition.isValidName("Эрик"))
        assertFalse(Nutrition.isValidName("  "))
        assertTrue(Nutrition.isValidGrams(150))
        assertFalse(Nutrition.isValidGrams(0))
    }
}
