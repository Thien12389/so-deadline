package com.example

import com.example.data.AssignmentStorage
import com.example.model.Assignment
import com.example.model.DeadlineFormatter
import com.example.model.DeadlineStatus
import com.example.model.FilterType
import com.example.model.Priority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DeadlineLogicTest {

    @Test
    fun jsonRoundTrip_preservesVietnameseAndAllFields() {
        val original = listOf(
            Assignment(
                id = "a1",
                title = "Báo cáo lập trình Android",
                subject = "Kỹ thuật phần mềm",
                dueAtMillis = 1_800_000_000_000L,
                priority = Priority.CAO,
                isCompleted = false,
                createdAtMillis = 1_799_000_000_000L
            ),
            Assignment(
                id = "a2",
                title = "Ôn tập trắc nghiệm CSDL",
                subject = "",
                dueAtMillis = 1_800_086_400_000L,
                priority = Priority.THAP,
                isCompleted = true,
                createdAtMillis = 1_799_100_000_000L
            )
        )

        val json = AssignmentStorage.encodeAssignmentsJson(original)
        val decoded = AssignmentStorage.decodeAssignmentsJson(json)
        assertEquals(original, decoded)
    }

    @Test
    fun jsonDecode_handlesCorruptOrEmptyGracefully() {
        assertTrue(AssignmentStorage.decodeAssignmentsJson(null).isEmpty())
        assertTrue(AssignmentStorage.decodeAssignmentsJson("").isEmpty())
        assertTrue(AssignmentStorage.decodeAssignmentsJson("{invalid json").isEmpty())
        assertTrue(
            AssignmentStorage.decodeAssignmentsJson("""[{"id":"1","title":"   "}]""").isEmpty()
        )
    }

    @Test
    fun computeStatus_overdueDueSoonUpcomingAndCompleted() {
        val now = 10_000_000_000L
        val overdue = Assignment("1", "Quá hạn", "", now - 60_000L, Priority.CAO, false)
        val dueSoon = Assignment("2", "Sắp đến hạn", "", now + 3_600_000L, Priority.VUA, false)
        val upcoming = Assignment("3", "Còn xa", "", now + 48 * 3_600_000L, Priority.THAP, false)
        val completed = Assignment("4", "Đã xong", "", now - 60_000L, Priority.CAO, true)

        assertEquals(DeadlineStatus.OVERDUE, DeadlineFormatter.computeStatus(overdue, now))
        assertEquals(DeadlineStatus.DUE_SOON, DeadlineFormatter.computeStatus(dueSoon, now))
        assertEquals(DeadlineStatus.UPCOMING, DeadlineFormatter.computeStatus(upcoming, now))
        assertEquals(DeadlineStatus.COMPLETED, DeadlineFormatter.computeStatus(completed, now))
    }

    @Test
    fun filterAndSort_ordersActiveByNearestDeadlineAndCompletedLast() {
        val now = 10_000_000_000L
        val aLate = Assignment("late", "Xa", "", now + 100_000_000L, Priority.THAP, false)
        val aOverdue = Assignment("overdue", "Trễ", "", now - 10_000_000L, Priority.VUA, false)
        val aSoon = Assignment("soon", "Gần", "", now + 5_000_000L, Priority.CAO, false)
        val aDone = Assignment("done", "Xong", "", now - 20_000_000L, Priority.CAO, true)
        val all = listOf(aLate, aDone, aSoon, aOverdue)

        assertEquals(
            listOf("overdue", "soon", "late", "done"),
            DeadlineFormatter.filterAndSort(all, FilterType.TAT_CA, now).map { it.id }
        )
        assertEquals(
            listOf("overdue", "soon", "late"),
            DeadlineFormatter.filterAndSort(all, FilterType.CHUA_XONG, now).map { it.id }
        )
        assertEquals(
            listOf("done"),
            DeadlineFormatter.filterAndSort(all, FilterType.DA_XONG, now).map { it.id }
        )
        assertEquals(
            listOf("overdue"),
            DeadlineFormatter.filterAndSort(all, FilterType.QUA_HAN, now).map { it.id }
        )
    }

    @Test
    fun formatRemainingLabel_formatsVietnameseAccurately() {
        val now = 10_000_000_000L
        val inTwoDaysThreeHours = Assignment(
            "1", "Bài 1", "", now + (2 * 24 + 3) * 3_600_000L, Priority.VUA, false
        )
        val overdueNinetyMins = Assignment(
            "2", "Bài 2", "", now - 90 * 60_000L, Priority.CAO, false
        )
        val done = Assignment("3", "Bài 3", "", now, Priority.THAP, true)

        assertEquals(
            "Còn 2 ngày 3 giờ",
            DeadlineFormatter.formatRemainingLabel(inTwoDaysThreeHours, now)
        )
        assertEquals(
            "Quá hạn 1 giờ 30 phút",
            DeadlineFormatter.formatRemainingLabel(overdueNinetyMins, now)
        )
        assertEquals(
            "Đã hoàn thành",
            DeadlineFormatter.formatRemainingLabel(done, now)
        )
    }
}
