package com.example.smartagriculture

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SmartAgricultureViewModel(application: Application) : AndroidViewModel(application) {

    private val databaseUrl = "https://smartgarden-e5ce8-default-rtdb.asia-southeast1.firebasedatabase.app/"
    private val apiKey = "AIzaSyBnFxRyHiQERuzZZHjwcSikfiZRwcW7nqI"

    private val dbRef: DatabaseReference

    private val _kelembapan = MutableStateFlow(0)
    val kelembapan: StateFlow<Int> = _kelembapan.asStateFlow()

    private val _asap = MutableStateFlow(0)
    val asap: StateFlow<Int> = _asap.asStateFlow()

    private val _daruratKebakaran = MutableStateFlow(0)
    val daruratKebakaran: StateFlow<Int> = _daruratKebakaran.asStateFlow()

    private val _pompaAktif = MutableStateFlow(0)
    val pompaAktif: StateFlow<Int> = _pompaAktif.asStateFlow()

    private val _manualPompa = MutableStateFlow(0)
    val manualPompa: StateFlow<Int> = _manualPompa.asStateFlow()

    private val _otomatisAktif = MutableStateFlow(1)
    val otomatisAktif: StateFlow<Int> = _otomatisAktif.asStateFlow()

    private val _batasSiram = MutableStateFlow(30)
    val batasSiram: StateFlow<Int> = _batasSiram.asStateFlow()

    private val _batasStop = MutableStateFlow(60)
    val batasStop: StateFlow<Int> = _batasStop.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    init {
        if (FirebaseApp.getApps(application).isEmpty()) {
            val options = FirebaseOptions.Builder()
                .setApiKey(apiKey)
                .setDatabaseUrl(databaseUrl)
                .setApplicationId("1:smartgarden:android:app")
                .build()
            FirebaseApp.initializeApp(application, options)
        }

        val database = FirebaseDatabase.getInstance(databaseUrl)
        dbRef = database.reference.child("SmartGarden")

        setupListeners()
    }

    private fun setupListeners() {
        try {
            database.reference.child(".info/connected").addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val connected = snapshot.getValue(Boolean::class.java) ?: false
                    _isConnected.value = connected
                }
                override fun onCancelled(error: DatabaseError) {
                    _isConnected.value = false
                }
            })

            dbRef.child("Sensor/Kelembapan").addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    _kelembapan.value = snapshot.getValue(Int::class.java) ?: 0
                }
                override fun onCancelled(error: DatabaseError) {}
            })

            dbRef.child("Sensor/Asap").addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    _asap.value = snapshot.getValue(Int::class.java) ?: 0
                }
                override fun onCancelled(error: DatabaseError) {}
            })

            dbRef.child("Status/Darurat_Kebakaran").addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    _daruratKebakaran.value = snapshot.getValue(Int::class.java) ?: 0
                }
                override fun onCancelled(error: DatabaseError) {}
            })

            dbRef.child("Status/Pompa_Aktif").addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    _pompaAktif.value = snapshot.getValue(Int::class.java) ?: 0
                }
                override fun onCancelled(error: DatabaseError) {}
            })

            dbRef.child("Kontrol/Manual_Pompa").addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val valInt = snapshot.getValue(Int::class.java)
                    if (valInt != null) {
                        _manualPompa.value = valInt
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })

            dbRef.child("Kontrol/Otomatis_Aktif").addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val valInt = snapshot.getValue(Int::class.java)
                    if (valInt != null) {
                        _otomatisAktif.value = valInt
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })

            dbRef.child("Kontrol/Batas_Siram").addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val valInt = snapshot.getValue(Int::class.java)
                    if (valInt != null) {
                        _batasSiram.value = valInt
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })

            dbRef.child("Kontrol/Batas_Stop").addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val valInt = snapshot.getValue(Int::class.java)
                    if (valInt != null) {
                        _batasStop.value = valInt
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setManualPompa(value: Int) {
        _manualPompa.value = value // Optimistic update
        dbRef.child("Kontrol/Manual_Pompa").setValue(value)
            .addOnFailureListener { e ->
                e.printStackTrace()
            }
    }

    fun setOtomatisAktif(value: Int) {
        _otomatisAktif.value = value // Optimistic update
        dbRef.child("Kontrol/Otomatis_Aktif").setValue(value)
            .addOnFailureListener { e ->
                e.printStackTrace()
            }
    }

    fun setBatasSiram(value: Int) {
        _batasSiram.value = value // Optimistic update
        dbRef.child("Kontrol/Batas_Siram").setValue(value)
            .addOnFailureListener { e ->
                e.printStackTrace()
            }
    }

    fun setBatasStop(value: Int) {
        _batasStop.value = value // Optimistic update
        dbRef.child("Kontrol/Batas_Stop").setValue(value)
            .addOnFailureListener { e ->
                e.printStackTrace()
            }
    }

    private val database: FirebaseDatabase
        get() = FirebaseDatabase.getInstance(databaseUrl)
}
