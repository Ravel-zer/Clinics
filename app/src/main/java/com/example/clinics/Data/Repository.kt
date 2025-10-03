package com.example.clinics.data

import com.example.clinics.models.QueueItem
import com.example.clinics.models.QueueItem.Status
import com.example.clinics.models.Schedule
import com.example.clinics.models.Urgency
import com.example.clinics.models.User
import java.util.concurrent.atomic.AtomicInteger

object Repository {
    val users = mutableListOf<User>()
    val queue = mutableListOf<QueueItem>()
    val schedules = mutableListOf<Schedule>()
    private val nextPosition = AtomicInteger(1)

    init {
        users.add(User("admin","Doctor","000","admin@clinic", true))
        schedules.add(Schedule("Monday", 15))
        schedules.add(Schedule("Tuesday", 15))
        schedules.add(Schedule("Wednesday", 15))
    }

    fun registerUser(u: User) = users.add(u)
    fun findUserById(id: String) = users.find { it.id == id }

    fun currentQuotaForDay(day: String): Pair<Int, Int> {
        val sched = schedules.find { it.day == day } ?: return 0 to 0
        val used = queue.count { it.status == Status.WAITING || it.status == Status.CALLED }
        return used to sched.quota
    }

    fun canTakeQueue(day: String) = currentQuotaForDay(day).let { it.first < it.second }

    fun addToQueue(item: QueueItem) : Boolean {
        // assign temporary position number then insert according to urgency
        item.position = nextPosition.getAndIncrement()
        if (item.urgency == Urgency.URGENT) queue.add(0, item)
        else queue.add(item)

        // renumber based on list order
        queue.forEachIndexed { idx, q -> q.position = idx + 1 }
        return true
    }

    fun getNextWaiting() = queue.firstOrNull { it.status == Status.WAITING }
    fun callNext() : QueueItem? {
        val next = getNextWaiting()
        next?.status = Status.CALLED
        return next
    }
    fun skipItem(id: String) { queue.find { it.id == id }?.status = Status.SKIPPED }
    fun markServed(id: String) { queue.find { it.id == id }?.status = Status.SERVED }
}
