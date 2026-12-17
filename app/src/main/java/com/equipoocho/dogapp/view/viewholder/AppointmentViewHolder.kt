package com.equipoocho.dogapp.view.viewholder

import androidx.recyclerview.widget.RecyclerView
import com.equipoocho.dogapp.databinding.ItemAppointmentBinding
import com.equipoocho.dogapp.model.Appointment

/** Un ítem de la lista de citas (item_appointment.xml con DataBinding). */
class AppointmentViewHolder(
    private val binding: ItemAppointmentBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun setItemAppointment(appointment: Appointment) {
        binding.appointment = appointment
        // Aplica el binding de inmediato: sin esto, al hacer scroll rápido un ítem reciclado podría
        // mostrar por un instante los datos del anterior.
        binding.executePendingBindings()
    }
}
