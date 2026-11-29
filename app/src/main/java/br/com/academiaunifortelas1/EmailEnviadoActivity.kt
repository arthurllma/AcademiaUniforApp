package br.com.academiaunifortelas1

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class EmailEnviadoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_email_enviado)

        val emailRecuperacao = intent.getStringExtra("EMAIL_RECUPERACAO") ?: "usuario@email.com"

        val tvSubtitulo = findViewById<TextView>(R.id.tvSubtituloEmailEnviado)
        val textoCompleto = "Enviamos um link de recuperação para $emailRecuperacao. Verifique sua caixa de entrada e spam."
        val spannable = SpannableString(textoCompleto)

        val inicioEmail = textoCompleto.indexOf(emailRecuperacao)
        if (inicioEmail != -1) {
            val fimEmail = inicioEmail + emailRecuperacao.length
            val corAzul = ContextCompat.getColor(this, R.color.dark_navy)
            spannable.setSpan(StyleSpan(Typeface.BOLD), inicioEmail, fimEmail, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            spannable.setSpan(ForegroundColorSpan(corAzul), inicioEmail, fimEmail, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        tvSubtitulo?.text = spannable

        findViewById<ImageView>(R.id.btnVoltarTopBar)?.setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnVoltarParaLogin)?.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }

        findViewById<TextView>(R.id.btnContinuarAlterarSenha)?.setOnClickListener {
            val intent = Intent(this, AlterarSenhaActivity::class.java)
            startActivity(intent)
        }
    }
}
