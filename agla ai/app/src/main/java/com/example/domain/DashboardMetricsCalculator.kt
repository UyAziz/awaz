package com.example.domain

import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Pure offline dashboard metrics calculator computing real KPI stats,
 * 7-day lecture activity bars, and topic distribution donut segments from Room records.
 */
object DashboardMetricsCalculator {

    fun calculate(lectures: List<LectureRecord>, nowMillis: Long = System.currentTimeMillis()): DashboardMetrics {
        if (lectures.isEmpty()) {
            return DashboardMetrics()
        }

        val totalLectures = lectures.size
        val totalMinutes = (lectures.sumOf { it.durationSeconds } / 60L).toInt()
            .coerceAtLeast(if (lectures.any { it.durationSeconds > 0L }) 1 else 0)
        val totalKeyPoints = lectures.sumOf { it.keyPoints.size }

        // Compute active day streak ending today/most recent day
        val dayBuckets = lectures.map { startOfDayMillis(it.createdAtMillis) }.distinct().sortedDescending()
        var streak = 0
        if (dayBuckets.isNotEmpty()) {
            val today = startOfDayMillis(nowMillis)
            val oneDayMs = TimeUnit.DAYS.toMillis(1)
            var cursor = if (today - dayBuckets.first() <= oneDayMs) dayBuckets.first() else -1L
            if (cursor > 0L) {
                for (day in dayBuckets) {
                    if (day == cursor) {
                        streak++
                        cursor -= oneDayMs
                    } else if (day < cursor) {
                        break
                    }
                }
            }
        }

        // Compute weekly distribution (Mon=0 .. Sun=6)
        val weekCounts = MutableList(7) { 0 }
        val cal = Calendar.getInstance()
        for (item in lectures) {
            cal.timeInMillis = item.createdAtMillis
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            val idx = when (dow) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                Calendar.SATURDAY -> 5
                else -> 6
            }
            weekCounts[idx] = weekCounts[idx] + 1
        }

        // Compute topic distribution
        val topicGroups = lectures
            .groupingBy { it.topic.ifBlank { "ئومۇمىي دەرىس" } }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(5)
            .map { it.key to it.value }

        return DashboardMetrics(
            totalLectures = totalLectures,
            totalMinutes = totalMinutes,
            totalKeyPoints = totalKeyPoints,
            streakDays = streak,
            weeklyDayCounts = weekCounts,
            topicDistribution = topicGroups
        )
    }

    private fun startOfDayMillis(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
