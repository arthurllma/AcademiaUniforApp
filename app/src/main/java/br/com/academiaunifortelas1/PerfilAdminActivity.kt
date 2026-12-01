package br.com.academiaunifortelas1

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PerfilAdminActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil_admin)

        carregarDadosPerfil()

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavInstrutor)
        bottomNav.selectedItemId = R.id.navPerfilInstrutor

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navPainel -> {
                    val intent = Intent(this, HomeInstrutorActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    intent.putExtra("selected_tab", item.itemId)
                    startActivity(intent)
                    @Suppress("DEPRECATION")
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.navMontarFicha -> {
                    startActivity(Intent(this, BibliotecaTreinosInstrutorActivity::class.java))
                    @Suppress("DEPRECATION")
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.navAlunos -> {
                    startActivity(Intent(this, AlunosInstrutorActivity::class.java))
                    @Suppress("DEPRECATION")
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.navPerfilInstrutor -> true
                else -> false
            }
        }

        findViewById<View>(R.id.rlAulasColetivas)?.setOnClickListener {
            startActivity(Intent(this, AulasColetivasInstrutorActivity::class.java))
        }

        findViewById<View>(R.id.rlGerenciarFuncionarios)?.setOnClickListener {
            startActivity(Intent(this, GerenciarFuncionariosActivity::class.java))
        }

        findViewById<View>(R.id.rlGerenciarAlunos)?.setOnClickListener {
            startActivity(Intent(this, GerenciarAlunosAdminActivity::class.java))
        }

        findViewById<View>(R.id.rlCatalogoExercicios)?.setOnClickListener {
            startActivity(Intent(this, CatalogoExerciciosActivity::class.java))
        }

        findViewById<View>(R.id.rlDadosPessoais)?.setOnClickListener {
            val intent = Intent(this, DadosPessoaisCrefActivity::class.java)
            intent.putExtra("ORIGEM_PERFIL", "ADMIN")
            startActivity(intent)
        }

        findViewById<View>(R.id.rlAlterarSenha)?.setOnClickListener {
            startActivity(Intent(this, AlterarSenhaActivity::class.java))
        }

        findViewById<Button>(R.id.btnSair)?.setOnClickListener {
            getSharedPreferences("UsuarioPref", MODE_PRIVATE).edit().clear().apply()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        carregarDadosPerfil()
    }

    private fun carregarDadosPerfil() {
        val tvNome = findViewById<TextView>(R.id.tvNome)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)
        val tvCref = findViewById<TextView>(R.id.tvCref)
        val tvMatricula = findViewById<TextView>(R.id.tvMatricula)

        val userPrefs = getSharedPreferences("UsuarioPref", MODE_PRIVATE)
        val nomeLocal = userPrefs.getString("nome_completo", "") ?: ""
        val emailLocal = userPrefs.getString("email", "") ?: ""

        if (nomeLocal.isNotEmpty() && tvNome != null) tvNome.text = nomeLocal
        if (emailLocal.isNotEmpty() && tvEmail != null) tvEmail.text = emailLocal

        val currentUser = FirebaseAuth.getInstance().currentUser
        val userId = currentUser?.uid ?: userPrefs.getString("user_id", "") ?: ""

        if (userId.isNotEmpty()) {
            FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(userId)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc != null && doc.exists()) {
                        val nome = doc.getString("nome") ?: nomeLocal
                        val email = doc.getString("email") ?: currentUser?.email ?: emailLocal
                        val cref = doc.getString("cref") ?: "012345-G/CE"
                        val matricula = doc.getString("matricula") ?: doc.getString("cpf")?.takeLast(5) ?: "98765"

                        if (tvNome != null && nome.isNotEmpty()) tvNome.text = nome
                        if (tvEmail != null && email.isNotEmpty()) tvEmail.text = email
                        if (tvCref != null) tvCref.text = "CREF: $cref"
                        if (tvMatricula != null) tvMatricula.text = "Matrícula: $matricula"
                    }
                }
        }
    }
}
