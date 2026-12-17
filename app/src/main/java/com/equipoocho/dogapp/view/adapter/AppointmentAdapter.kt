package com.equipoocho.dogapp.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.equipoocho.dogapp.databinding.ItemAppointmentBinding
import com.equipoocho.dogapp.model.Appointment
import com.equipoocho.dogapp.view.viewholder.AppointmentViewHolder

/**
 * Adapter de la lista de citas: cada ítem se dibuja con item_appointment.xml (DataBinding).
 *
 * Es un ListAdapter: basta con llamar submitList(nuevaLista) y DiffUtil calcula en segundo plano qué
 * ítems se agregaron, cambiaron o eliminaron, animando solo esos en vez de redibujar toda la lista.
 *
 * @param onItemClick se llama con la cita del ítem tocado; quien crea el adapter decide qué hacer
 *  (el adapter no navega ni conoce otras pantallas).
 */
class AppointmentAdapter(
    private val onItemClick: (Appointment) -> Unit
) : ListAdapter<Appointment, AppointmentViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppointmentViewHolder {
        val holder = AppointmentViewHolder(
            ItemAppointmentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
        // El listener se asigna una sola vez por ViewHolder (no en cada bind) y busca la cita por la
        // posición actual, así sigue siendo correcto aunque la lista cambie o el ítem se recicle.
        holder.itemView.setOnClickListener {
            val position = holder.bindingAdapterPosition
            if (position != RecyclerView.NO_POSITION) onItemClick(getItem(position))
        }
        return holder
    }

    override fun onBindViewHolder(holder: AppointmentViewHolder, position: Int) =
        holder.setItemAppointment(getItem(position))

    private object DiffCallback : DiffUtil.ItemCallback<Appointment>() {
        // Mismo ítem: misma cita (el id es el ID del documento en Firestore, único por cita).
        override fun areItemsTheSame(oldItem: Appointment, newItem: Appointment) =
            oldItem.id == newItem.id

        // Mismo contenido: Appointment es data class, así que == compara todos los campos.
        override fun areContentsTheSame(oldItem: Appointment, newItem: Appointment) =
            oldItem == newItem
    }
}
