package com.stackmates.teamseat

import com.stackmates.teamseat.core.model.NotificationType
import com.stackmates.teamseat.core.model.SeatStatus
import com.stackmates.teamseat.data.repository.FakeTeamSeatRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeTeamSeatRepositoryTest {

    @Test
    fun requestSeatBooking_enforcesMaxThreeConcurrentPendingRequests() = runTest {
        val repo = FakeTeamSeatRepository()
        val teams = (1..4).map { idx ->
            repo.createTeam(
                projectName = "AI Grader $idx",
                category = "ذكاء اصطناعي",
                description = "Test team $idx",
                leaderId = "leader_$idx",
                leaderName = "Ahmed $idx",
                seatRoles = listOf("Leader", "Backend", "Frontend")
            ).getOrThrow()
        }
        val allSeats = repo.observeAllSeats().first()
        val seatsPerTeam = teams.map { t ->
            allSeats.first { it.teamId == t.teamId && it.status == SeatStatus.AVAILABLE }
        }

        val studentId = "student_test_limit"
        assertTrue(repo.requestSeatBooking(seatsPerTeam[0].id, studentId, "Omar", "req 1").isSuccess)
        assertTrue(repo.requestSeatBooking(seatsPerTeam[1].id, studentId, "Omar", "req 2").isSuccess)
        assertTrue(repo.requestSeatBooking(seatsPerTeam[2].id, studentId, "Omar", "req 3").isSuccess)

        val sameTeamSecond = allSeats.first {
            it.teamId == teams[0].teamId && it.status == SeatStatus.AVAILABLE && it.id != seatsPerTeam[0].id
        }
        assertTrue(repo.requestSeatBooking(sameTeamSecond.id, studentId, "Omar", "dup").isFailure)

        val fourthResult = repo.requestSeatBooking(seatsPerTeam[3].id, studentId, "Omar", "req 4")
        assertTrue(fourthResult.isFailure)
        assertEquals(3, repo.observeApplicantSeats(studentId).first().size)
    }

    @Test
    fun acceptApplicantBatch_confirmsSelectedSeatAndFreesOtherPendingSeats() = runTest {
        val repo = FakeTeamSeatRepository()
        val team1 = repo.createTeam(
            projectName = "Smart Campus 1",
            category = "تطبيقات موبايل",
            description = "Test team 1",
            leaderId = "leader_2",
            leaderName = "Youssef",
            seatRoles = listOf("Leader", "Android", "Backend")
        ).getOrThrow()
        val team2 = repo.createTeam(
            projectName = "Smart Campus 2",
            category = "تطبيقات موبايل",
            description = "Test team 2",
            leaderId = "leader_3",
            leaderName = "Khaled",
            seatRoles = listOf("Leader", "Backend", "Designer")
        ).getOrThrow()

        val allSeats = repo.observeAllSeats().first()
        val targetSeat = allSeats.first { it.teamId == team1.teamId && it.status == SeatStatus.AVAILABLE }
        val secondSeat = allSeats.first { it.teamId == team2.teamId && it.status == SeatStatus.AVAILABLE }
        val applicantId = "applicant_test_42"

        assertTrue(repo.requestSeatBooking(targetSeat.id, applicantId, "Sara", "Android dev").isSuccess)
        assertTrue(repo.requestSeatBooking(secondSeat.id, applicantId, "Sara", "Backend dev").isSuccess)

        val acceptResult = repo.acceptApplicantBatch(targetSeat.id, applicantId)
        assertTrue(acceptResult.isSuccess)

        val updatedSeats = repo.observeAllSeats().first()
        val accepted = updatedSeats.first { it.id == targetSeat.id }
        val cleared = updatedSeats.first { it.id == secondSeat.id }

        assertEquals(SeatStatus.BOOKED, accepted.status)
        assertEquals(applicantId, accepted.applicantId)
        assertEquals(SeatStatus.AVAILABLE, cleared.status)
        assertNull(cleared.applicantId)
    }

    @Test
    fun sendTeamMessage_preservesReadByAndVoiceNoteFields() = runTest {
        val repo = FakeTeamSeatRepository()
        val result = repo.sendTeamMessage(
            teamId = "team_chat_test",
            senderId = "sender_1",
            senderName = "Youssef",
            text = "رسالة صوتية",
            senderAvatarEmoji = "🚀",
            senderPhotoBase64 = "samplePhotoB64",
            audioBase64 = "sampleAudioB64",
            audioDurationSec = 14
        )
        assertTrue(result.isSuccess)

        val messages = repo.observeTeamMessages("team_chat_test").first()
        assertEquals(1, messages.size)
        val saved = messages.first()
        assertEquals(listOf("sender_1"), saved.readBy)
        assertEquals("samplePhotoB64", saved.senderPhotoBase64)
        assertEquals("sampleAudioB64", saved.audioBase64)
        assertEquals(14, saved.audioDurationSec)
    }

    @Test
    fun leaveTeam_deleteTeam_and_markNotificationRead_succeed() = runTest {
        val repo = FakeTeamSeatRepository()
        val team = repo.createTeam(
            projectName = "Robotics Lab",
            category = "أنظمة مدمجة",
            description = "Test team",
            leaderId = "leader_3",
            leaderName = "Karim",
            seatRoles = listOf("Leader", "Embedded")
        ).getOrThrow()

        assertTrue(repo.leaveTeam(team.teamId, "member_x").isSuccess)

        val deleteResult = repo.deleteTeam(team.teamId)
        assertTrue(deleteResult.isSuccess)
        assertTrue(repo.observeTeams().first().none { it.teamId == team.teamId })
        assertTrue(repo.observeAllSeats().first().none { it.teamId == team.teamId })

        val notifications = repo.observeUserNotifications("user_1").first()
        val sampleId = notifications.firstOrNull()?.id ?: "notif_placeholder"
        assertTrue(repo.markNotificationRead("user_1", sampleId).isSuccess)
        if (notifications.isNotEmpty()) {
            val updated = repo.observeUserNotifications("user_1").first().first { it.id == sampleId }
            assertTrue(updated.isRead)
        }
    }

    @Test
    fun sendAdminBroadcast_validatesInputAndDeliversToBroadcastsAndNotifications() = runTest {
        val repo = FakeTeamSeatRepository()

        val emptyRes = repo.sendAdminBroadcast("   ", "رسالة", "admin@teamseat.app")
        assertTrue(emptyRes.isFailure)

        val okRes = repo.sendAdminBroadcast(
            title = "تنبيه هام",
            message = "تم فتح التسجيل للفرق الجديدة",
            senderEmail = "admin@teamseat.app"
        )
        assertTrue(okRes.isSuccess)

        val broadcasts = repo.observeAdminBroadcasts().first()
        assertEquals(1, broadcasts.size)
        assertEquals("تنبيه هام", broadcasts.first().title)

        val notifications = repo.observeUserNotifications("user_1").first()
        assertTrue(
            notifications.any {
                it.type == NotificationType.ADMIN_BROADCAST && it.title == "تنبيه هام"
            }
        )

        val broadcastId = broadcasts.first().id
        assertTrue(repo.deleteAdminBroadcast(broadcastId).isSuccess)
        assertTrue(repo.observeAdminBroadcasts().first().isEmpty())

        assertTrue(repo.sendAdminBroadcast("تحديث 2", "تفاصيل", "admin@teamseat.app").isSuccess)
        assertTrue(repo.clearAllAdminBroadcasts().isSuccess)
        assertTrue(repo.observeAdminBroadcasts().first().isEmpty())
        assertTrue(repo.observeUserNotifications("user_1").first().none { it.type == NotificationType.ADMIN_BROADCAST })
    }
}
