package com.example.miprimerapp

import android.os.Bundle
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {
    
    private lateinit var database: DatabaseReference
    private lateinit var switchLed1: Switch
    private lateinit var switchLed2: Switch
    private lateinit var tvTemp: TextView
    private lateinit var tvHumidity: TextView
    private lateinit var tvStatusLed1: TextView
    private lateinit var tvStatusLed2: TextView
    private lateinit var cardLed1: CardView
    private lateinit var cardLed2: CardView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Inicializar Firebase
        database = FirebaseDatabase.getInstance().reference
        
        // Inicializar vistas
        initViews()
        
        // Configurar listeners
        setupListeners()
        
        // Leer datos de Firebase
        readFromFirebase()
    }
    
    private fun initViews() {
        switchLed1 = findViewById(R.id.switchLed1)
        switchLed2 = findViewById(R.id.switchLed2)
        tvTemp = findViewById(R.id.tvTemperature)
        tvHumidity = findViewById(R.id.tvHumidity)
        tvStatusLed1 = findViewById(R.id.tvStatusLed1)
        tvStatusLed2 = findViewById(R.id.tvStatusLed2)
        cardLed1 = findViewById(R.id.cardLed1)
        cardLed2 = findViewById(R.id.cardLed2)
    }
    
    private fun setupListeners() {
        // LED 1
        switchLed1.setOnCheckedChangeListener { _, isChecked ->
            database.child("actuadores").child("led1").setValue(isChecked)
            updateLed1UI(isChecked)
        }
        
        // LED 2
        switchLed2.setOnCheckedChangeListener { _, isChecked ->
            database.child("actuadores").child("led2").setValue(isChecked)
            updateLed2UI(isChecked)
        }
    }
    
    private fun readFromFirebase() {
        // Leer estado de LEDs
        database.child("actuadores").child("led1")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val state = snapshot.getValue(Boolean::class.java) ?: false
                    switchLed1.isChecked = state
                    updateLed1UI(state)
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        
        database.child("actuadores").child("led2")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val state = snapshot.getValue(Boolean::class.java) ?: false
                    switchLed2.isChecked = state
                    updateLed2UI(state)
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        
        // Leer sensor DHT22 (para futura implementación)
        database.child("sensores").child("dht22")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val temp = snapshot.child("temperatura").getValue(Float::class.java)
                    val hum = snapshot.child("humedad").getValue(Float::class.java)
                    
                    tvTemp.text = if (temp != null) "$temp°C" else "--"
                    tvHumidity.text = if (hum != null) "$hum%" else "--"
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }
    
    private fun updateLed1UI(isOn: Boolean) {
        tvStatusLed1.text = if (isOn) "Encendido" else "Apagado"
        val color = if (isOn) 
            getColor(R.color.led1_on) 
        else 
            getColor(R.color.led_off)
        cardLed1.setCardBackgroundColor(color)
    }
    
    private fun updateLed2UI(isOn: Boolean) {
        tvStatusLed2.text = if (isOn) "Encendido" else "Apagado"
        val color = if (isOn) 
            getColor(R.color.led2_on) 
        else 
            getColor(R.color.led_off)
        cardLed2.setCardBackgroundColor(color)
    }
}