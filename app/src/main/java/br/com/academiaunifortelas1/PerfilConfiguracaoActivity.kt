package br.com.academiaunifortelas1

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PerfilConfiguracaoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil_configuracao)

        findViewById<View>(R.id.llHeader)?.setOnClickListener { finish() }
        findViewById<ImageView>(R.id.ivBack)?.setOnClickListener { finish() }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.navPerfil

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navHome, R.id.navTreinos, R.id.navMapa -> {
                    val intent = Intent(this, HomeAlunoActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    intent.putExtra("selected_tab", item.itemId)
                    startActivity(intent)
                    @Suppress("DEPRECATION")
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.navPerfil -> {
                    finish()
                    true
                }
                else -> false
            }
        }

        findViewById<Button>(R.id.btnAlterarFoto).setOnClickListener {
            Toast.makeText(this, "Funcionalidade de alterar foto em breve", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnBaixarPdfContrato).setOnClickListener {
            Toast.makeText(this, "Baixando contrato...", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.rlAlterarSenha).setOnClickListener {
            startActivity(Intent(this, AlterarSenhaActivity::class.java))
        }

        findViewById<Button>(R.id.btnSalvar).setOnClickListener {
            Toast.makeText(this, "Alterações salvas!", Toast.LENGTH_SHORT).show()
            finish()
        }

        findViewById<TextView>(R.id.tvCancelar).setOnClickListener {
            finish()
        }

        carregarDadosUsuario()
    }

    override fun onResume() {
        super.onResume()
        carregarDadosUsuario()
    }

    private fun carregarDadosUsuario() {
        val tvNome = findViewById<TextView>(R.id.tvNome)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)

        // 1. Carregar primeiro das preferências locais
        val userPrefs = getSharedPreferences("UsuarioPref", MODE_PRIVATE)
        val nomeLocal = userPrefs.getString("nome_completo", "") ?: ""
        val emailLocal = userPrefs.getString("email", "") ?: ""

        if (nomeLocal.isNotEmpty() && tvNome != null) tvNome.text = nomeLocal
        if (emailLocal.isNotEmpty() && tvEmail != null) tvEmail.text = emailLocal

        // 2. Buscar no Firebase Auth e Firestore para o usuário logado
        val currentUser = FirebaseAuth.getInstance().currentUser
        val userId = currentUser?.uid ?: ""

        if (currentUser?.email != null && currentUser.email!!.isNotEmpty() && tvEmail != null) {
            tvEmail.text = currentUser.email
        }

        if (userId.isNotEmpty()) {
            FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(userId)
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val nomeCompleto = document.getString("nome") ?: ""
                        val emailUser = document.getString("email") ?: (currentUser?.email ?: "")

                        if (nomeCompleto.isNotEmpty() && tvNome != null) {
                            tvNome.text = nomeCompleto
                        }
                        if (emailUser.isNotEmpty() && tvEmail != null) {
                            tvEmail.text = emailUser
                        }

                        userPrefs.edit()
                            .putString("nome_completo", nomeCompleto)
                            .putString("email", emailUser)
                            .apply()
                    }
                }
        }
    }
}
