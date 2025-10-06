// app/src/main/java/com/example/clinics/data/Repository.kt
package com.example.clinics.data

import com.example.clinics.models.QueueItem
import com.example.clinics.models.Status
import com.example.clinics.models.Schedule
import com.example.clinics.models.Urgency
import com.example.clinics.models.User
import java.util.Calendar
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

object Repository {
    val users = mutableListOf<User>()
    val queue = mutableListOf<QueueItem>()
    val schedules = mutableListOf<Schedule>()
    private val nextPosition = AtomicInteger(1)

    init {
        // Inisialisasi user admin
        users.add(User("admin", "Doctor", "Admin", "0810000000", "admin@clinic", true))

        // Inisialisasi jadwal
        schedules.add(Schedule("Monday", 15))
        schedules.add(Schedule("Tuesday", 15))
        schedules.add(Schedule("Wednesday", 15))
        schedules.add(Schedule("Thursday", 15))
        schedules.add(Schedule("Friday", 15))
        schedules.add(Schedule("Saturday", 10))  // Weekend kuota lebih sedikit
        schedules.add(Schedule("Sunday", 0))     // Tutup hari Minggu

        // Dummy queue items untuk testing (opsional)
        val dummyUser  = User("patient1", "John Doe", "Patient", "08123456789", "john@example.com", false)
        queue.add(QueueItem(
            id = UUID.randomUUID().toString(),
            queueNumber = "A-001",
            patientName = "Alice Smith",
            time = "09:00 AM",
            position = 1,
            status = Status.WAITING,
            urgency = Urgency.NORMAL,
            user = dummyUser
        ))
        queue.add(QueueItem(
            id = UUID.randomUUID().toString(),
            queueNumber = "A-002",
            patientName = "Bob Johnson",
            time = "09:15 AM",
            position = 2,
            status = Status.CALLED,
            urgency = Urgency.URGENT,
            user = dummyUser
        ))
    }

    // Fungsi register user
    fun registerUser (u: User) = users.add(u)

    // Fungsi find user by ID (diperbaiki: tanpa spasi di nama fungsi)
    fun findUserById(id: String) = users.find { it.id == id }


    // Fungsi cek kuota harian (used vs total)
    fun currentQuotaForDay(day: String): Pair<Int, Int> {
        val sched = schedules.find { it.day == day } ?: return 0 to 0
        val used = queue.count { it.status == Status.WAITING || it.status == Status.CALLED }
        return used to sched.quota
    }

    // Fungsi cek apakah bisa ambil antrian (kuota belum penuh)
    fun canTakeQueue(day: String) = currentQuotaForDay(day).let { it.first < it.second }

    // Fungsi tambah ke antrian (dengan sorting berdasarkan urgency)
    fun addToQueue(item: QueueItem): Boolean {
        // Assign temporary position number then insert according to urgency
        item.position = nextPosition.getAndIncrement()
        if (item.urgency == Urgency.URGENT) {
            queue.add(0, item)  // Insert di awal untuk urgent
        } else {
            queue.add(item)
        }

        // Renumber based on list order (untuk memastikan position akurat)
        queue.forEachIndexed { idx, q ->
            q.position = idx + 1
        }
        return true
    }

    // Fungsi ambil antrian berikutnya yang menunggu
    fun getNextWaiting() = queue.firstOrNull { it.status == Status.WAITING }

    // Fungsi panggil antrian berikutnya (ubah status ke CALLED)
    fun callNext(): QueueItem? {
        val next = getNextWaiting()
        next?.status = Status.CALLED
        return next
    }

    // Fungsi skip antrian (ubah status ke SKIPPED)
    fun skipItem(id: String) {
        queue.find { it.id == id }?.status = Status.SKIPPED
    }

    // Fungsi tandai antrian selesai (ubah status ke SERVED)
    fun markServed(id: String) {
        queue.find { it.id == id }?.status = Status.SERVED
    }

    // Fungsi tambahan untuk generate queue number otomatis (misalnya untuk HomeFragment) - diperbaiki per hari
    fun generateQueueNumber(): String {
        val currentDay = getCurrentDay()
        val dayQueueCount = queue.count {
            (it.status == Status.WAITING || it.status == Status.CALLED) &&
                    it.time.startsWith(getCurrentDatePrefix())  // Asumsi time punya prefix tanggal, sesuaikan jika perlu
        } + 1
        return "A-${String.format("%03d", dayQueueCount)}"  // Format: A-001, A-002, dll. per hari
    }

    // Helper untuk hari ini (untuk integrasi dengan waktu)
     fun getCurrentDay(): String {
        val days = arrayOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
        val calendar = Calendar.getInstance()
        return days[calendar.get(Calendar.DAY_OF_WEEK) - 1]
    }

    // Helper tambahan untuk prefix tanggal (jika diperlukan untuk filter queue per hari)
    private fun getCurrentDatePrefix(): String {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return "${String.format("%02d", month)}/${String.format("%02d", day)}/$year - "  // Contoh: "10/15/2023 - "
    }
}
