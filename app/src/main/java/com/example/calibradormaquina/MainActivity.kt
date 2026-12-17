package com.example.calibradormaquina

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper
    private lateinit var containerHistorial: LinearLayout
    private lateinit var etBuscar: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_main)

        dbHelper = DBHelper(this)

        val etIdentificador = findViewById<TextInputEditText>(R.id.etIdentificador)
        val etLargoActual = findViewById<TextInputEditText>(R.id.etLargoActual)
        val etTiempoActual = findViewById<TextInputEditText>(R.id.etTiempoActual)
        val etLargoDeseado = findViewById<TextInputEditText>(R.id.etLargoDeseado)
        val btnCalcular = findViewById<MaterialButton>(R.id.btnCalcular)
        val tvResultado = findViewById<TextView>(R.id.tvResultado)
        etBuscar = findViewById(R.id.etBuscar)
        containerHistorial = findViewById(R.id.containerHistorial)

        cargarHistorial()

        btnCalcular.setOnClickListener {
            val identificador = etIdentificador.text?.toString()?.trim().orEmpty().ifEmpty { "Sin nombre" }
            val largoActual = etLargoActual.text?.toString()?.toDoubleOrNull()
            val tiempoActual = etTiempoActual.text?.toString()?.toDoubleOrNull()
            val largoDeseado = etLargoDeseado.text?.toString()?.toDoubleOrNull()

            if (largoActual == null || tiempoActual == null || largoDeseado == null) {
                Toast.makeText(this, "Por favor, llena los campos numéricos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (largoActual == 0.0) {
                Toast.makeText(this, "El largo actual no puede ser 0", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val tiempoCalculado = (largoDeseado * tiempoActual) / largoActual

            tvResultado.text = String.format(
                Locale.US,
                "Configurar tiempo en: %.3f segundos.",
                tiempoCalculado
            )
            tvResultado.visibility = View.VISIBLE

            dbHelper.insertarCalculo(
                identificador = identificador,
                largoAct = largoActual,
                tiempoAct = tiempoActual,
                largoDes = largoDeseado,
                tiempoCalc = tiempoCalculado
            )

            cargarHistorial(etBuscar.text?.toString().orEmpty())
        }

        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                cargarHistorial(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun cargarHistorial(filtro: String = "") {
        containerHistorial.removeAllViews()
        val lista = dbHelper.obtenerHistorial(filtro)
        val inflater = LayoutInflater.from(this)

        for (item in lista) {
            val view = inflater.inflate(R.layout.item_historial, containerHistorial, false)

            view.findViewById<TextView>(R.id.tvItemIdentificador).text = item.identificador
            view.findViewById<TextView>(R.id.tvItemFecha).text = "Fecha: ${item.fecha}"
            view.findViewById<TextView>(R.id.tvItemMedidas).text = String.format(
                Locale.US,
                "De: %.1fmm a %.1fmm",
                item.largoActual,
                item.largoDeseado
            )
            view.findViewById<TextView>(R.id.tvItemTimers).text = String.format(
                Locale.US,
                "Timer anterior: %.1fs -> NUEVO TIMER: %.2fs",
                item.tiempoActual,
                item.tiempoCalculado
            )

            view.findViewById<ImageButton>(R.id.btnEliminarItem).setOnClickListener {
                item.id?.let { id ->
                    dbHelper.eliminarRegistro(id)
                    cargarHistorial(etBuscar.text?.toString().orEmpty())
                }
            }

            containerHistorial.addView(view)
        }
    }
}
