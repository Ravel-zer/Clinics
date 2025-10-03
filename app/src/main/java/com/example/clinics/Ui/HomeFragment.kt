package com.example.clinics.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.clinics.data.Repository
import com.example.clinics.databinding.FragmentHomeBinding
import com.example.clinics.models.QueueItem
import com.example.clinics.utils.UrgencyClassifier

class HomeFragment : Fragment() {
    private var _b: FragmentHomeBinding? = null
    private val b get() = _b!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentHomeBinding.inflate(inflater, container, false).also { _b = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        refreshStatus()

        b.btnTakeQueue.setOnClickListener {
            val symptoms = b.etSymptoms.text.toString().ifEmpty { "Keluhan umum" }

            // classify urgency using the classifier
            val urgency = UrgencyClassifier.classify(symptoms)

            val item = QueueItem(
                userId = "local_user",
                name = "Patient",
                symptoms = symptoms,
                urgency = urgency
            )
            Repository.addToQueue(item)
            Toast.makeText(requireContext(), "Ambil nomor: ${item.position}", Toast.LENGTH_LONG).show()
            refreshStatus()
        }
    }

    private fun refreshStatus() {
        val next = Repository.getNextWaiting()
        b.tvQueueNow.text = "Antrian No.\n${next?.position ?: 0}"
        val (used, quota) = Repository.currentQuotaForDay("Monday")
        b.tvLimit.text = "Limit Pasien\n$used/$quota"
        b.tvEstimation.text = "Estimasi Antrian ${Repository.queue.size} menit (sederhana)"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
