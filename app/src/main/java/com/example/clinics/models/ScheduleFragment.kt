// app/src/main/java/com/example/clinics/ui/ScheduleFragment.kt
package com.example.clinics.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.NonNull
import androidx.annotation.Nullable
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.clinics.R
import com.example.clinics.data.Repository
import com.example.clinics.databinding.FragmentScheduleBinding
import com.example.clinics.databinding.ItemScheduleBinding
import com.example.clinics.models.QueueItem
import com.example.clinics.models.Status
import com.example.clinics.models.Urgency

class ScheduleFragment : Fragment() {

    private var _binding: FragmentScheduleBinding? = null
    private val binding get() = _binding!!

    private var adapter: ScheduleAdapter? = null
    private val queueList = mutableListOf<QueueItem>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        loadDataFromRepository()  // Ambil data dari Repository
        updateCalledQueue()

        binding.btnCallNext.setOnClickListener {
            callNextPatient()
        }
    }

    private fun setupRecyclerView() {
        adapter = ScheduleAdapter(queueList)
        binding.rvSchedules.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSchedules.adapter = adapter
    }

    private fun loadDataFromRepository() {
        queueList.clear()
        queueList.addAll(Repository.queue.filter { it.status != Status.SKIPPED && it.status != Status.SERVED })  // Hanya tampilkan yang relevan
        adapter?.notifyDataSetChanged()

        if (queueList.isEmpty()) {
            binding.tvCalled.text = getString(R.string.schedules_list_placeholder)
        }
    }

    private fun updateCalledQueue() {
        val current = Repository.getNextWaiting()
        if (current != null) {
            binding.tvCalled.text = getString(R.string.called_queue_placeholder).replace("A-001", current.queueNumber)
        } else {
            binding.tvCalled.text = "No patients in queue."
            binding.btnCallNext.isEnabled = false
        }
    }

    private fun callNextPatient() {
        val next = Repository.callNext()
        if (next != null) {
            // Update UI
            loadDataFromRepository()  // Reload data untuk update RecyclerView
            updateCalledQueue()
            Toast.makeText(requireContext(), "Memanggil ${next.queueNumber} - ${next.patientName}", Toast.LENGTH_SHORT).show()

            // Enable/disable tombol berdasarkan apakah ada antrian lagi
            binding.btnCallNext.isEnabled = Repository.getNextWaiting() != null
        } else {
            binding.tvCalled.text = "All patients have been called."
            binding.btnCallNext.isEnabled = false
            Toast.makeText(requireContext(), "Tidak ada antrian lagi.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        adapter = null
    }

    // RecyclerView Adapter (inner class)
    private inner class ScheduleAdapter(private val queueItems: List<QueueItem>) :
        RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScheduleViewHolder {
            val itemBinding = ItemScheduleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ScheduleViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: ScheduleViewHolder, position: Int) {
            val item = queueItems[position]
            holder.bind(item)
        }

        override fun getItemCount(): Int = queueItems.size

        inner class ScheduleViewHolder(private val binding: ItemScheduleBinding) :
            RecyclerView.ViewHolder(binding.root) {

            private val tvQueueNumber: TextView = binding.tvQueueNumber
            private val tvPatientName: TextView = binding.tvPatientName
            private val tvTime: TextView = binding.tvTime
            private val ivStatus: ImageView = binding.ivStatus

            fun bind(item: QueueItem) {
                tvQueueNumber.text = item.queueNumber
                tvPatientName.text = item.patientName
                tvTime.text = item.time

                // Update berdasarkan status
                when (item.status) {
                    Status.CALLED -> {
                        ivStatus.setImageResource(android.R.drawable.presence_online)  // Hijau untuk dipanggil
                        tvQueueNumber.setTextColor(resources.getColor(R.color.blue_primary, null))
                        tvPatientName.setTextColor(resources.getColor(R.color.text_primary, null))
                    }
                    Status.WAITING -> {
                        ivStatus.setImageResource(android.R.drawable.presence_invisible)  // Abu-abu untuk menunggu
                        tvQueueNumber.setTextColor(resources.getColor(R.color.text_secondary, null))
                        tvPatientName.setTextColor(resources.getColor(R.color.text_secondary, null))
                    }
                    Status.SKIPPED -> {
                        ivStatus.setImageResource(android.R.drawable.presence_away)  // Kuning untuk dilewati
                        tvQueueNumber.setTextColor(resources.getColor(R.color.text_secondary, null))
                    }
                    Status.SERVED -> {
                        ivStatus.setImageResource(android.R.drawable.presence_offline)  // Merah untuk selesai
                        tvQueueNumber.setTextColor(resources.getColor(R.color.error_red, null))
                    }
                }

                // Tambahkan indikator urgency (opsional: ubah warna jika urgent)
                if (item.urgency == Urgency.URGENT) {
                    tvQueueNumber.setTextColor(resources.getColor(R.color.error_red, null))  // Merah untuk urgent
                    tvQueueNumber.append(" (Urgent)")  // Tambah label
                }

                // Listener untuk item (misalnya, skip atau mark served)
                itemView.setOnClickListener {
                    // Contoh: Skip item
                    Repository.skipItem(item.id)
                    loadDataFromRepository()  // Reload untuk update
                    Toast.makeText(requireContext(), "Antrian ${item.queueNumber} dilewati.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
