package com.equipoocho.dogapp.utils

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.equipoocho.dogapp.R

/**
 * Indicador de carga reutilizable: capa semitransparente con un CircularProgressIndicator centrado.
 *
 * Se muestra desde cualquier pantalla con el BindingAdapter [bindIsLoading] y un
 * LiveData<Boolean> isLoading expuesto por el ViewModel:
 *
 *   <com.equipoocho.dogapp.utils.LoadingView
 *       android:layout_width="0dp"
 *       android:layout_height="0dp"
 *       app:isLoading="@{viewModel.isLoading}" ... />
 *
 * Nace oculto (GONE) y, mientras está visible, es clickable para que el usuario no toque la
 * pantalla que está esperando a Firebase o a dog.ceo.
 */
class LoadingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    init {
        LayoutInflater.from(context).inflate(R.layout.view_loading, this, true)
        isClickable = true
        isFocusable = true
        visibility = GONE
    }

    /** Muestra u oculta la capa de carga. */
    fun setLoading(loading: Boolean) {
        visibility = if (loading) VISIBLE else GONE
    }
}
