package br.com.academiaunifortelas1

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser

class AlterarSenhaActivity : AppCompatActivity() {

    private var isNovaSenhaVisible = false
    private var isConfirmarSenhaVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_alterar_senha)

        findViewById<ImageView>(R.id.btnVoltarTopBar)?.setOnClickListener {
            finish()
        }

        val etNovaSenha = findViewById<EditText>(R.id.etNovaSenha)
        val etConfirmarNovaSenha = findViewById<EditText>(R.id.etConfirmarNovaSenha)
        val btnToggleNovaSenha = findViewById<ImageView>(R.id.btnToggleNovaSenha)
        val btnToggleConfirmarSenha = findViewById<ImageView>(R.id.btnToggleConfirmarSenha)

        val bar1 = findViewById<View>(R.id.barStrength1)
        val bar2 = findViewById<View>(R.id.barStrength2)
        val bar3 = findViewById<View>(R.id.barStrength3)
        val bar4 = findViewById<View>(R.id.barStrength4)
        val tvForcaSenha = findViewById<TextView>(R.id.tvForcaSenha)

        val ivReqLength = findViewById<ImageView>(R.id.ivReqLength)
        val tvReqLength = findViewById<TextView>(R.id.tvReqLength)
        val ivReqUpper = findViewById<ImageView>(R.id.ivReqUpper)
        val tvReqUpper = findViewById<TextView>(R.id.tvReqUpper)
        val ivReqNumber = findViewById<ImageView>(R.id.ivReqNumber)
        val tvReqNumber = findViewById<TextView>(R.id.tvReqNumber)
        val ivReqSpecial = findViewById<ImageView>(R.id.ivReqSpecial)
        val tvReqSpecial = findViewById<TextView>(R.id.tvReqSpecial)

        val btnSalvarNovaSenha = findViewById<Button>(R.id.btnSalvarNovaSenha)

        // Visibility Toggle - Nova Senha
        btnToggleNovaSenha?.setOnClickListener {
            isNovaSenhaVisible = !isNovaSenhaVisible
            if (isNovaSenhaVisible) {
                etNovaSenha?.transformationMethod = HideReturnsTransformationMethod.getInstance()
                btnToggleNovaSenha.setImageResource(R.drawable.ic_eye_visible)
            } else {
                etNovaSenha?.transformationMethod = PasswordTransformationMethod.getInstance()
                btnToggleNovaSenha.setImageResource(R.drawable.ic_eye_hidden)
            }
            etNovaSenha?.text?.let { etNovaSenha.setSelection(it.length) }
        }

        // Visibility Toggle - Confirmar Nova Senha
        btnToggleConfirmarSenha?.setOnClickListener {
            isConfirmarSenhaVisible = !isConfirmarSenhaVisible
            if (isConfirmarSenhaVisible) {
                etConfirmarNovaSenha?.transformationMethod = HideReturnsTransformationMethod.getInstance()
                btnToggleConfirmarSenha.setImageResource(R.drawable.ic_eye_visible)
            } else {
                etConfirmarNovaSenha?.transformationMethod = PasswordTransformationMethod.getInstance()
                btnToggleConfirmarSenha.setImageResource(R.drawable.ic_eye_hidden)
            }
            etConfirmarNovaSenha?.text?.let { etConfirmarNovaSenha.setSelection(it.length) }
        }

        // Real-time Password Strength and Checklist Validation
        etNovaSenha?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val senha = s?.toString() ?: ""

                val hasLength = senha.length >= 8
                val hasUpper = senha.any { it.isUpperCase() }
                val hasNumber = senha.any { it.isDigit() }
                val hasSpecial = senha.any { !it.isLetterOrDigit() }

                // Checklist - Length
                if (hasLength) {
                    ivReqLength?.setImageResource(R.drawable.ic_check_small_green)
                    tvReqLength?.setTextColor(Color.parseColor("#27AE60"))
                } else {
                    ivReqLength?.setImageResource(R.drawable.ic_check_small_gray)
                    tvReqLength?.setTextColor(Color.parseColor("#94A3B8"))
                }

                // Checklist - Uppercase
                if (hasUpper) {
                    ivReqUpper?.setImageResource(R.drawable.ic_check_small_green)
                    tvReqUpper?.setTextColor(Color.parseColor("#27AE60"))
                } else {
                    ivReqUpper?.setImageResource(R.drawable.ic_check_small_gray)
                    tvReqUpper?.setTextColor(Color.parseColor("#94A3B8"))
                }

                // Checklist - Number
                if (hasNumber) {
                    ivReqNumber?.setImageResource(R.drawable.ic_check_small_green)
                    tvReqNumber?.setTextColor(Color.parseColor("#27AE60"))
                } else {
                    ivReqNumber?.setImageResource(R.drawable.ic_check_small_gray)
                    tvReqNumber?.setTextColor(Color.parseColor("#94A3B8"))
                }

                // Checklist - Special Character
                if (hasSpecial) {
                    ivReqSpecial?.setImageResource(R.drawable.ic_check_small_green)
                    tvReqSpecial?.setTextColor(Color.parseColor("#27AE60"))
                } else {
                    ivReqSpecial?.setImageResource(R.drawable.ic_check_small_gray)
                    tvReqSpecial?.setTextColor(Color.parseColor("#94A3B8"))
                }

                // Calculate Strength Score (0 to 4)
                val score = (if (hasLength) 1 else 0) +
                        (if (hasUpper) 1 else 0) +
                        (if (hasNumber) 1 else 0) +
                        (if (hasSpecial) 1 else 0)

                if (senha.isEmpty()) {
                    bar1?.setBackgroundResource(R.drawable.bg_strength_bar_gray)
                    bar2?.setBackgroundResource(R.drawable.bg_strength_bar_gray)
                    bar3?.setBackgroundResource(R.drawable.bg_strength_bar_gray)
                    bar4?.setBackgroundResource(R.drawable.bg_strength_bar_gray)
                    tvForcaSenha?.text = "Aguardando senha"
                    tvForcaSenha?.setTextColor(Color.parseColor("#64748B"))
                } else {
                    when (score) {
                        1 -> {
                            bar1?.setBackgroundResource(R.drawable.bg_strength_bar_red)
                            bar2?.setBackgroundResource(R.drawable.bg_strength_bar_gray)
                            bar3?.setBackgroundResource(R.drawable.bg_strength_bar_gray)
                            bar4?.setBackgroundResource(R.drawable.bg_strength_bar_gray)
                            tvForcaSenha?.text = "Senha Fraca"
                            tvForcaSenha?.setTextColor(Color.parseColor("#EF4444"))
                        }
                        2 -> {
                            bar1?.setBackgroundResource(R.drawable.bg_strength_bar_yellow)
                            bar2?.setBackgroundResource(R.drawable.bg_strength_bar_yellow)
                            bar3?.setBackgroundResource(R.drawable.bg_strength_bar_gray)
                            bar4?.setBackgroundResource(R.drawable.bg_strength_bar_gray)
                            tvForcaSenha?.text = "Senha Média"
                            tvForcaSenha?.setTextColor(Color.parseColor("#F59E0B"))
                        }
                        3 -> {
                            bar1?.setBackgroundResource(R.drawable.bg_strength_bar_green)
                            bar2?.setBackgroundResource(R.drawable.bg_strength_bar_green)
                            bar3?.setBackgroundResource(R.drawable.bg_strength_bar_green)
                            bar4?.setBackgroundResource(R.drawable.bg_strength_bar_gray)
                            tvForcaSenha?.text = "Senha Forte"
                            tvForcaSenha?.setTextColor(Color.parseColor("#27AE60"))
                        }
                        4 -> {
                            bar1?.setBackgroundResource(R.drawable.bg_strength_bar_green)
                            bar2?.setBackgroundResource(R.drawable.bg_strength_bar_green)
                            bar3?.setBackgroundResource(R.drawable.bg_strength_bar_green)
                            bar4?.setBackgroundResource(R.drawable.bg_strength_bar_green)
                            tvForcaSenha?.text = "Senha Forte"
                            tvForcaSenha?.setTextColor(Color.parseColor("#27AE60"))
                        }
                    }
                }
            }
        })

        // Save New Password Action
        btnSalvarNovaSenha?.setOnClickListener {
            val novaSenha = etNovaSenha?.text?.toString() ?: ""
            val confirmarSenha = etConfirmarNovaSenha?.text?.toString() ?: ""

            val hasLength = novaSenha.length >= 8
            val hasUpper = novaSenha.any { it.isUpperCase() }
            val hasNumber = novaSenha.any { it.isDigit() }
            val hasSpecial = novaSenha.any { !it.isLetterOrDigit() }

            if (!hasLength || !hasUpper || !hasNumber || !hasSpecial) {
                Toast.makeText(this, "A senha deve atender a todos os requisitos de segurança.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (novaSenha != confirmarSenha) {
                Toast.makeText(this, "As senhas digitadas não coincidem.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val user = FirebaseAuth.getInstance().currentUser
            if (user == null) {
                Toast.makeText(this, "Usuário não autenticado. Faça login novamente.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSalvarNovaSenha.isEnabled = false

            user.updatePassword(novaSenha)
                .addOnSuccessListener {
                    Toast.makeText(this, "Senha alterada com sucesso!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    if (e is FirebaseAuthRecentLoginRequiredException ||
                        e.message?.contains("requires recent authentication", ignoreCase = true) == true
                    ) {
                        solicitarReautenticacaoESalvar(user, novaSenha, btnSalvarNovaSenha)
                    } else {
                        btnSalvarNovaSenha.isEnabled = true
                        val msg = e.localizedMessage ?: "Erro ao redefinir senha. Tente novamente."
                        Toast.makeText(this, "Erro: $msg", Toast.LENGTH_LONG).show()
                    }
                }
        }
    }

    private fun solicitarReautenticacaoESalvar(
        user: FirebaseUser,
        novaSenha: String,
        btnSalvar: Button
    ) {
        val email = user.email
        if (email.isNullOrEmpty()) {
            btnSalvar.isEnabled = true
            Toast.makeText(this, "Erro ao identificar e-mail do usuário.", Toast.LENGTH_SHORT).show()
            return
        }

        val inputSenhaAtual = EditText(this).apply {
            hint = "Digite sua senha atual"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setPadding(48, 32, 48, 32)
        }

        AlertDialog.Builder(this)
            .setTitle("Reautenticação necessária")
            .setMessage("Por segurança, informe sua senha atual para confirmar a alteração de senha.")
            .setView(inputSenhaAtual)
            .setPositiveButton("Confirmar") { _, _ ->
                val senhaAtual = inputSenhaAtual.text.toString().trim()
                if (senhaAtual.isEmpty()) {
                    btnSalvar.isEnabled = true
                    Toast.makeText(this, "Senha atual é obrigatória.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val credential = EmailAuthProvider.getCredential(email, senhaAtual)
                user.reauthenticate(credential)
                    .addOnSuccessListener {
                        user.updatePassword(novaSenha)
                            .addOnSuccessListener {
                                Toast.makeText(this, "Senha alterada com sucesso!", Toast.LENGTH_SHORT).show()
                                finish()
                            }
                            .addOnFailureListener { e ->
                                btnSalvar.isEnabled = true
                                Toast.makeText(this, "Erro ao redefinir senha: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                    }
                    .addOnFailureListener {
                        btnSalvar.isEnabled = true
                        Toast.makeText(this, "Senha atual incorreta. Tente novamente.", Toast.LENGTH_LONG).show()
                    }
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                btnSalvar.isEnabled = true
                dialog.dismiss()
            }
            .setOnCancelListener {
                btnSalvar.isEnabled = true
            }
            .show()
    }
}
