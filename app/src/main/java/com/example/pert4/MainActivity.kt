package com.example.pert4

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var etNama: EditText
    private lateinit var etNIK: EditText
    private lateinit var etKabupaten: EditText
    private lateinit var etKecamatan: EditText
    private lateinit var etDesa: EditText
    private lateinit var etRT: EditText
    private lateinit var etRW: EditText
    private lateinit var rgGender: RadioGroup
    private lateinit var spStatus: Spinner
    private lateinit var btnSimpan: Button
    private lateinit var btnReset: Button
    private lateinit var tvDaftar: TextView

    private lateinit var db: WargaDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = WargaDatabase.getDatabase(this)

        etNama = findViewById(R.id.etNama)
        etNIK = findViewById(R.id.etNIK)
        etKabupaten = findViewById(R.id.etKabupaten)
        etKecamatan = findViewById(R.id.etKecamatan)
        etDesa = findViewById(R.id.etDesa)
        etRT = findViewById(R.id.etRT)
        etRW = findViewById(R.id.etRW)
        rgGender = findViewById(R.id.rgGender)
        spStatus = findViewById(R.id.spStatus)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnReset = findViewById(R.id.btnReset)
        tvDaftar = findViewById(R.id.tvDaftar)

        btnSimpan.setOnClickListener { simpanData() }
        btnReset.setOnClickListener { resetData() }

        val dbPath = getDatabasePath("warga_database").absolutePath
        android.util.Log.d("DB_PATH", "Lokasi database Room: $dbPath")

        tampilkanDaftar()
    }

    private fun simpanData() {
        val nama = etNama.text.toString().trim()
        val nik = etNIK.text.toString().trim()
        val kabupaten = etKabupaten.text.toString().trim()
        val kecamatan = etKecamatan.text.toString().trim()
        val desa = etDesa.text.toString().trim()
        val rt = etRT.text.toString().trim()
        val rw = etRW.text.toString().trim()
        val status = spStatus.selectedItem.toString()
        val genderId = rgGender.checkedRadioButtonId

        if (nama.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() ||
            kecamatan.isEmpty() || desa.isEmpty() || rt.isEmpty() || rw.isEmpty() || genderId == -1
        ) {
            Toast.makeText(this, "Semua data harus diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        val gender = findViewById<RadioButton>(genderId).text.toString()

        // ✅ Gunakan named parameters agar tidak salah tipe data
        val warga = Warga(
            id = 0,
            nama = nama,
            nik = nik,
            kabupaten = kabupaten,
            kecamatan = kecamatan,
            desa = desa,
            rt = rt,
            rw = rw,
            gender = gender,
            status = status
        )

        lifecycleScope.launch {
            db.wargaDao().insert(warga)
            tampilkanDaftar()
            runOnUiThread {
                Toast.makeText(this@MainActivity, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                resetInput()
            }
        }
    }

    private fun tampilkanDaftar() {
        lifecycleScope.launch {
            val data = db.wargaDao().getAll()
            runOnUiThread {
                if (data.isEmpty()) {
                    tvDaftar.text = "Daftar Warga Negara:\nBelum ada data."
                } else {
                    val text = buildString {
                        append("Daftar Warga Negara:\n")
                        data.forEach {
                            append("${it.id}. ${it.nama} (${it.gender}) - ${it.status}\n")
                            append("NIK: ${it.nik}\n")
                            append("Alamat: RT ${it.rt}/RW ${it.rw}, ${it.desa}, ${it.kecamatan}, ${it.kabupaten}\n\n")
                        }
                    }
                    tvDaftar.text = text
                }
            }
        }
    }

    private fun resetInput() {
        etNama.text.clear()
        etNIK.text.clear()
        etKabupaten.text.clear()
        etKecamatan.text.clear()
        etDesa.text.clear()
        etRT.text.clear()
        etRW.text.clear()
        rgGender.clearCheck()
        spStatus.setSelection(0)
    }

    private fun resetData() {
        lifecycleScope.launch {
            db.wargaDao().deleteAll()
            tampilkanDaftar()
            runOnUiThread {
                Toast.makeText(this@MainActivity, "Semua data dihapus!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
