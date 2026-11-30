package com.example

import com.example.data.model.TrajectoryPoint
import com.example.ui.components.CapitalAxis
import com.example.ui.components.interpolateAccumulatedCapital
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FireTrajectoryChartTest {
    private fun point(age: Double, capital: Double) = TrajectoryPoint(
        age = age,
        yearOffset = age - 50.0,
        accumulatedCapital = capital,
        requiredCapital = 0.0,
        isRetired = false
    )

    @Test
    fun `fractional retirement age interpolates within neighboring ages`() {
        val trajectory = listOf(point(50.0, 100.0), point(52.0, 500.0), point(55.0, 200.0))
        assertEquals(200.0, interpolateAccumulatedCapital(trajectory, 50.5)!!, 0.000001)
        assertEquals(400.0, interpolateAccumulatedCapital(trajectory, 51.5)!!, 0.000001)
        assertEquals(350.0, interpolateAccumulatedCapital(trajectory, 53.5)!!, 0.000001)
    }

    @Test
    fun `exact ages and ages outside trajectory use endpoint capital`() {
        val trajectory = listOf(point(50.0, 100.0), point(52.0, 500.0), point(55.0, 200.0))
        assertEquals(100.0, interpolateAccumulatedCapital(trajectory, 50.0)!!, 0.0)
        assertEquals(500.0, interpolateAccumulatedCapital(trajectory, 52.0)!!, 0.0)
        assertEquals(200.0, interpolateAccumulatedCapital(trajectory, 55.0)!!, 0.0)
        assertEquals(100.0, interpolateAccumulatedCapital(trajectory, 49.0)!!, 0.0)
        assertEquals(200.0, interpolateAccumulatedCapital(trajectory, 56.0)!!, 0.0)
    }

    @Test
    fun `empty or single point trajectory does not divide by zero`() {
        assertNull(interpolateAccumulatedCapital(emptyList(), 50.0))
        val single = listOf(point(50.0, 0.0))
        for (age in listOf(49.0, 50.0, 51.0)) {
            assertEquals(0.0, interpolateAccumulatedCapital(single, age)!!, 0.0)
        }
    }

    @Test
    fun `signed axis positions min zero and max and includes the target`() {
        val axis = CapitalAxis(listOf(point(50.0, -100.0), point(51.0, 150.0).copy(requiredCapital = 300.0)))
        assertEquals(-100.0, axis.minCapital, 0.0)
        assertEquals(300.0, axis.maxCapital, 0.0)
        assertEquals(110f, axis.y(-100.0, 110f), 0f)
        assertEquals(85f, axis.y(0.0, 110f), 0f)
        assertEquals(10f, axis.y(300.0, 110f), 0f)
    }

    @Test
    fun `negative-only positive-only and zero axes keep a finite scale`() {
        val negative = CapitalAxis(listOf(point(50.0, -100.0), point(51.0, -50.0)))
        assertEquals(0.0, negative.maxCapital, 0.0)
        assertEquals(110f, negative.y(-100.0, 110f), 0f)
        assertEquals(60f, negative.y(-50.0, 110f), 0f)
        assertEquals(10f, negative.y(0.0, 110f), 0f)

        val positive = CapitalAxis(listOf(point(50.0, 50.0), point(51.0, 100.0)))
        assertEquals(0.0, positive.minCapital, 0.0)
        assertEquals(110f, positive.y(0.0, 110f), 0f)
        assertEquals(60f, positive.y(50.0, 110f), 0f)
        assertEquals(10f, positive.y(100.0, 110f), 0f)

        val zero = CapitalAxis(listOf(point(50.0, 0.0), point(51.0, 0.0)))
        assertEquals(0.0, zero.minCapital, 0.0)
        assertEquals(0.0, zero.maxCapital, 0.0)
        assertEquals(110f, zero.y(0.0, 110f), 0f)
    }

    @Test
    fun `interpolation preserves deficits and crosses zero`() {
        val trajectory = listOf(point(50.0, -300.0), point(52.0, 100.0))
        assertEquals(-200.0, interpolateAccumulatedCapital(trajectory, 50.5)!!, 0.0)
        assertEquals(0.0, interpolateAccumulatedCapital(trajectory, 51.5)!!, 0.0)
        assertEquals(50.0, interpolateAccumulatedCapital(trajectory, 51.75)!!, 0.0)
    }
}
