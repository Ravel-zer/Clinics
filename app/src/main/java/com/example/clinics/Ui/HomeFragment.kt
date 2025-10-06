// app/src/main/java/com/example/clinics/ui/HomeFragment.kt
package com.example.clinics.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.clinics.R
import com.example.clinics.data.Repository
import com.example.clinics.databinding.FragmentHomeBinding
import com.example.clinics.models.QueueItem
import com.example.clinics.models.Status
import com.example.clinics.models.Urgency
import com.example.clinics.models.User
import java.util.Calendar
import java.util.UUID

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // Dummy user untuk simulasi (ganti dengan user dari login session nanti)
    private val currentUser: User? by lazy {
        Repository.findUserById("patient1") ?: run {
            val dummyUser = User(
                id = "patient1",
                name = "John Doe",
                role = "Patient",
                phone = "08123456789",
                email = "john@example.com",
                isAdmin = false
            )
            Repository.registerUser(dummyUser)
            dummyUser
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set greeting (bisa dinamis berdasarkan user login)
        currentUser ?.let { user ->
            binding.tvGreeting.text = "Hello, ${user.name}!"
        } ?: run {
            binding.tvGreeting.text = getString(R.string.greeting_user)
        }

        // Check current time dan kuota untuk enable/disable queue button
        checkQueueAvailability()

        // Listener untuk tombol Take Queue
        binding.btnTakeQueue.setOnClickListener {
            takeQueueNumber()
        }

        // Listener untuk Help button
        binding.btnHelp.setOnClickListener {
            Toast.makeText(requireContext(), "Help button clicked!", Toast.LENGTH_SHORT).show()
            // Implement help functionality (misalnya, buka dialog atau activity help)
        }

        // Update estimasi wait time (simulasi berdasarkan posisi antrian)
        updateEstimation()
    }

    private fun takeQueueNumber() {
        val currentDay = Repository.getCurrentDay()

        // Cek kuota harian
        if (!Repository.canTakeQueue(currentDay)) {
            Toast.makeText(requireContext(), "Kuota antrian hari ini penuh! Coba besok.", Toast.LENGTH_SHORT).show()
            return
        }

        // Cek apakah user sudah punya antrian aktif
        currentUser ?.let { user ->
            val existingQueue = Repository.queue.find {
                it.user?.id == user.id && (it.status == Status.WAITING || it.status == Status.CALLED)
            }
            if (existingQueue != null) {
                Toast.makeText(requireContext(), "Anda sudah punya antrian: ${existingQueue.queueNumber}. Hanya boleh satu antrian.", Toast.LENGTH_SHORT).show()
                binding.tvQueueNow.text = existingQueue.queueNumber
                return
            }
        }

        // Buat QueueItem baru
        val newQueueItem = QueueItem(
            id = UUID.randomUUID().toString(),
            queueNumber = Repository.generateQueueNumber(),
            patientName = currentUser ?.name ?: "Unknown Patient",
            time = getEstimatedTime(),  // Estimasi waktu berdasarkan posisi
            urgency = Urgency.NORMAL,  // Bisa diubah berdasarkan symptoms input
            user = currentUser
        )

        // Tambahkan ke antrian via Repository
        if (Repository.addToQueue(newQueueItem)) {
            Toast.makeText(requireContext(), "Antrian berhasil diambil: ${newQueueItem.queueNumber}", Toast.LENGTH_SHORT).show()
            // Update UI: Tampilkan nomor antrian user
            binding.tvQueueNow.text = newQueueItem.queueNumber
            // Update estimasi
            updateEstimation()
            // Disable tombol setelah ambil (sesuai aturan satu antrian)
            binding.btnTakeQueue.isEnabled = false
            binding.btnTakeQueue.text = "Antrian Sudah Diambil"
        } else {
            Toast.makeText(requireContext(), "Gagal mengambil antrian. Coba lagi.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkQueueAvailability() {
        val calendar = Calendar.getInstance()
        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
        val currentDay = Repository.getCurrentDay()

        // Tutup setelah 20:00 ATAU hari libur (quota 0)
        val isClosedByTime = currentHour >= 20
        val quotaPair = Repository.currentQuotaForDay(currentDay)
        val isClosedByQuota = quotaPair.second == 0  // Hari libur
        val isQuotaFull = quotaPair.first >= quotaPair.second  // Kuota penuh

        if (isClosedByTime || isClosedByQuota || isQuotaFull) {
            binding.btnTakeQueue.isEnabled = false
            if (isClosedByTime) {
                binding.btnTakeQueue.text = getString(R.string.queue_closed_message)
            } else if (isClosedByQuota) {
                binding.btnTakeQueue.text = "Hari ini libur"
            } else {
                binding.btnTakeQueue.text = "Kuota penuh hari ini"
            }
            binding.btnTakeQueue.setBackgroundColor(resources.getColor(android.R.color.darker_gray, null))
            val message = when {
                isClosedByTime -> getString(R.string.queue_closed_message)
                isClosedByQuota -> "Hari ini libur. Antrian dibuka besok."
                else -> "Kuota antrian hari ini penuh!"
            }
            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
        } else {
            binding.btnTakeQueue.isEnabled = true
            binding.btnTakeQueue.text = getString(R.string.button_take_queue)
            binding.btnTakeQueue.setBackgroundResource(R.drawable.rounded_button)
        }
    }

    private fun updateEstimation() {
        // Simulasi estimasi berdasarkan jumlah antrian menunggu
        val waitingCount = Repository.queue.count { it.status == Status.WAITING }
        val estimatedMinutes = waitingCount * 15  // Asumsi 15 menit per pasien
        binding.tvEstimation.text = "Estimated wait time: ${estimatedMinutes} min"
    }

    private fun getEstimatedTime(): String {
        val calendar = Calendar.getInstance()
        val waitingCount = Repository.queue.count { it.status == Status.WAITING }
        val estimatedHour = calendar.get(Calendar.HOUR_OF_DAY) + (waitingCount * 15 / 60)
        val estimatedMinute = (calendar.get(Calendar.MINUTE) + (waitingCount * 15 % 60))
        // Gunakan template string Kotlin untuk format waktu
        return String.format("%02d:%02d", estimatedHour % 24, estimatedMinute)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
