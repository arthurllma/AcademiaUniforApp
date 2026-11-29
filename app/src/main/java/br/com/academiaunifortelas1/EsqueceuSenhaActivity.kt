package br.com.academiaunifortelas1

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class EsqueceuSenhaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_esqueceu_senha)

        findViewById<View>(R.id.btnVoltarMenu)?.setOnClickListener {
            finish()
        }

        val etEmail = findViewById<EditText>(R.id.etEmailRecuperacao)
        val btnEnviarLink = findViewById<Button>(R.id.btnEnviarLink)

        btnEnviarLink?.setOnClickListener {
            val emailText = etEmail?.text?.toString()?.trim() ?: ""

            if (emailText.isEmpty()) {
                Toast.makeText(this, "Por favor, digite seu e-mail.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(emailText).matches()) {
                Toast.makeText(this, "Por favor, digite um e-mail válido.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnEnviarLink.isEnabled = false

            FirebaseAuth.getInstance().sendPasswordResetEmail(emailText)
                .addOnSuccessListener {
                    val intent = Intent(this, EmailEnviadoActivity::class.java).apply {
                        putExtra("EMAIL_RECUPERACAO", emailText)
                    }
                    startActivity(intent)
                    finish()
                }
                .addOnFailureListener { e ->
                    btnEnviarLink.isEnabled = true
                    val mensagemErro = when {
                        e.message?.contains("no user record", ignoreCase = true) == true ||
                        e.message?.contains("user not found", ignoreCase = true) == true ->
                            "E-mail não encontrado no sistema."
                        e.message?.contains("network", ignoreCase = true) == true ->
                            "Falha de rede. Verifique sua conexão e tente novamente."
                        else ->
                            "Erro ao enviar e-mail de recuperação: ${e.localizedMessage ?: "Tente novamente mais tarde."}"
                    }
                    Toast.makeText(this, mensagemErro, Toast.LENGTH_LONG).show()
                }
        }

        findViewById<View>(R.id.btnVoltarLogin)?.setOnClickListener {
            finish()
        }
    }
}
