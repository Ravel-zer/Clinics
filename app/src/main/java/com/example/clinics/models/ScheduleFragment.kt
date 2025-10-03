package com.example.clinics.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.clinics.data.Repository
import com.example.clinics.databinding.FragmentScheduleBinding

class ScheduleFragment : Fragment() {
    private var _b: FragmentScheduleBinding? = null
    private val b get() = _b!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentScheduleBinding.inflate(inflater, container, false).also { _b = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val sb = StringBuilder()
        Repository.schedules.forEach { sb.append("${it.day}: ${it.quota}\n") }
        b.tvSchedules.text = sb.toString()

        b.btnCallNext.setOnClickListener {
            val next = Repository.callNext()
            if (next != null) {
                b.tvCalled.text = "Memanggil: ${next.name} (No ${next.position})"
            } else {
                b.tvCalled.text = "Tidak ada antrian"
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
