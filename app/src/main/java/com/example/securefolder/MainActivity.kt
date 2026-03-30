package com.example.securefolder

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.securefolder.ui.main.AppAdapter
import com.example.securefolder.utils.AppUtils
import com.example.securefolder.utils.PrefsHelper
import androidx.biometric.BiometricPrompt
import androidx.biometric.BiometricManager
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import pl.droidsonroids.gif.GifImageView
import pl.droidsonroids.gif.GifDrawable

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnSave: Button
    private lateinit var btnEdit: Button
    private lateinit var gifTutorial: GifImageView
    private lateinit var gifDrawable: GifDrawable

    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo

    private var apps = listOf<com.example.securefolder.data.model.AppInfo>()
    private var isEditMode = false

    // 🔥 NUEVO: control de sesión
    private var isAuthenticated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerApps)
        btnSave = findViewById(R.id.btnSave)
        btnEdit = findViewById(R.id.btnEdit)
        gifTutorial = findViewById(R.id.gifTutorial)

        // 🔥 Ajustar notch / barras
        val root = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, systemBars.top, 0, systemBars.bottom)
            insets
        }

        recyclerView.layoutManager = GridLayoutManager(this, 3)

        // 🎬 GIF
        gifDrawable = GifDrawable(resources, R.drawable.tutorial)
        gifTutorial.setImageDrawable(gifDrawable)
        gifTutorial.visibility = View.GONE

        // 🔒 UI bloqueada al inicio
        recyclerView.visibility = View.GONE
        btnEdit.visibility = View.GONE
        btnSave.visibility = View.GONE

        // 🔐 CONFIGURAR BIOMETRÍA
        setupBiometric()

        // 🚀 iniciar biometría SOLO primera vez
        biometricPrompt.authenticate(promptInfo)

        // 👆 Tap en GIF → reintentar biometría
        gifTutorial.setOnClickListener {
            gifDrawable.stop()
            gifTutorial.visibility = View.GONE
            biometricPrompt.authenticate(promptInfo)
        }

        // ✏️ EDITAR
        btnEdit.setOnClickListener {
            isEditMode = !isEditMode

            Toast.makeText(
                this,
                if (isEditMode) "Modo edición ✏️" else "Modo normal 🔐",
                Toast.LENGTH_SHORT
            ).show()

            loadApps()
        }

        // 💾 GUARDAR
        btnSave.setOnClickListener {
            val selectedApps = apps
                .filter { it.isSelected }
                .map { it.packageName }
                .toSet()

            PrefsHelper.saveSelectedApps(this, selectedApps)

            Toast.makeText(this, "Apps guardadas 🔐", Toast.LENGTH_SHORT).show()

            isEditMode = false
            loadApps()
        }
    }

    // 🔥 NUEVO: cuando vuelves a la app
    override fun onResume() {
        super.onResume()

        if (!isAuthenticated) {
            biometricPrompt.authenticate(promptInfo)
        }
    }

    // 🔥 NUEVO: cuando sales/minimizas
    override fun onPause() {
        super.onPause()
        isAuthenticated = false
    }

    private fun setupBiometric() {

        val biometricManager = BiometricManager.from(this)

        val canAuth = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_WEAK
                    or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )

        if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
            Toast.makeText(this, "Biometría no disponible", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val executor = ContextCompat.getMainExecutor(this)

        biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {

                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult
                ) {
                    super.onAuthenticationSucceeded(result)

                    // 🔓 marcar autenticado
                    isAuthenticated = true

                    gifDrawable.stop()
                    gifTutorial.visibility = View.GONE

                    recyclerView.visibility = View.VISIBLE
                    btnEdit.visibility = View.VISIBLE

                    loadApps()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    showBlockedState()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    showBlockedState()
                }
            })

        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Acceso seguro 🔐")
            .setSubtitle("Confirma tu identidad")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_WEAK
                        or BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()
    }

    private fun showBlockedState() {

        biometricPrompt.cancelAuthentication()

        recyclerView.visibility = View.GONE
        btnEdit.visibility = View.GONE
        btnSave.visibility = View.GONE

        gifTutorial.visibility = View.VISIBLE
        gifTutorial.bringToFront()
        gifDrawable.start()
    }

    private fun loadApps() {
        Thread {
            val loadedApps = AppUtils.getInstalledApps(this)
            val savedApps = PrefsHelper.getSelectedApps(this)

            for (app in loadedApps) {
                if (savedApps.contains(app.packageName)) {
                    app.isSelected = true
                }
            }

            val finalApps = if (isEditMode) {
                loadedApps
            } else {
                loadedApps.filter { savedApps.contains(it.packageName) }
            }

            runOnUiThread {
                apps = finalApps

                val adapter = AppAdapter(apps) { app ->
                    if (!isEditMode) {
                        val intent = packageManager.getLaunchIntentForPackage(app.packageName)
                        intent?.let { startActivity(it) }
                    }
                }

                recyclerView.adapter = adapter

                btnSave.visibility = if (isEditMode) View.VISIBLE else View.GONE
                btnEdit.text = if (isEditMode) "Cancelar" else "Editar"
            }

        }.start()
    }
}