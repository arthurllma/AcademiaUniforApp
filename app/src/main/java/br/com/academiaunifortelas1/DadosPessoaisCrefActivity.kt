package br.com.academiaunifortelas1

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class DadosPessoaisCrefActivity : AppCompatActivity() {

    private lateinit var tvCargoPerfil: TextView
    private lateinit var tvMatriculaEAcesso: TextView
    private lateinit var etNomeCompleto: EditText
    private lateinit var etEmail: EditText
    private lateinit var etTelefone: EditText
    private lateinit var etNumeroCref: EditText
    private lateinit var spUfRegistro: Spinner
    private lateinit var tvCrefAtual: TextView
    private lateinit var btnSalvarAlteracoes: Button
    private lateinit var btnCancelar: Button
    private lateinit var btnVoltar: ImageView

    private val ufsArray = arrayOf(
        "CE — Ceará",
        "AC — Acre",
        "AL — Alagoas",
        "AP — Amapá",
        "AM — Amazonas",
        "BA — Bahia",
        "DF — Distrito Federal",
        "ES — Espírito Santo",
        "GO — Goiás",
        "MA — Maranhão",
        "MT — Mato Grosso",
        "MS — Mato Grosso do Sul",
        "MG — Minas Gerais",
        "PA — Pará",
        "PB — Paraíba",
        "PR — Paraná",
        "PE — Pernambuco",
        "PI — Piauí",
        "RJ — Rio de Janeiro",
        "RN — Rio Grande do Norte",
        "RS — Rio Grande do Sul",
        "RO — Rondônia",
        "RR — Roraima",
        "SC — Santa Catarina",
        "SP — São Paulo",
        "SE — Sergipe",
        "TO — Tocantins"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dados_pessoais_cref)

        inicializarComponentes()
        configurarSpinnerUf()
        configurarListeners()
        carregarDadosUsuario()
    }

    private fun inicializarComponentes() {
        btnVoltar = findViewById(R.id.btnVoltar)
        tvCargoPerfil = findViewById(R.id.tvCargoPerfil)
        tvMatriculaEAcesso = findViewById(R.id.tvMatriculaEAcesso)
        etNomeCompleto = findViewById(R.id.etNomeCompleto)
        etEmail = findViewById(R.id.etEmail)
        etTelefone = findViewById(R.id.etTelefone)
        etNumeroCref = findViewById(R.id.etNumeroCref)
        spUfRegistro = findViewById(R.id.spUfRegistro)
        tvCrefAtual = findViewById(R.id.tvCrefAtual)
        btnSalvarAlteracoes = findViewById(R.id.btnSalvarAlteracoes)
        btnCancelar = findViewById(R.id.btnCancelar)
    }

    private fun configurarSpinnerUf() {
        val adapter = ArrayAdapter(this, R.layout.item_spinner_uf, ufsArray)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spUfRegistro.adapter = adapter
    }

    private fun configurarListeners() {
        btnVoltar.setOnClickListener { finish() }
        btnCancelar.setOnClickListener { finish() }

        etNumeroCref.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                atualizarCrefAtual()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        spUfRegistro.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                atualizarCrefAtual()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnSalvarAlteracoes.setOnClickListener {
            salvarAlteracoes()
        }
    }

    private fun atualizarCrefAtual() {
        val num = etNumeroCref.text.toString().trim()
        val ufStr = spUfRegistro.selectedItem?.toString() ?: "CE — Ceará"
        val ufSigla = ufStr.split(" —").firstOrNull()?.trim() ?: "CE"

        val numFormatado = if (num.isEmpty()) "012345-G" else num
        tvCrefAtual.text = "CREF atual: $numFormatado/$ufSigla"
    }

    private fun carregarDadosUsuario() {
        val authUser = FirebaseAuth.getInstance().currentUser
        val userId = authUser?.uid ?: getSharedPreferences("UsuarioPref", MODE_PRIVATE).getString("user_id", "") ?: ""
        val origemPerfil = intent.getStringExtra("ORIGEM_PERFIL") ?: ""

        if (userId.isNotEmpty()) {
            FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(userId)
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val tipo = document.getString("tipo")?.lowercase() ?: ""
                        val isAdm = origemPerfil.equals("ADMIN", ignoreCase = true) || tipo == "adm" || tipo == "admin"

                        val cargoText = if (isAdm) "Administrador" else "Instrutor"
                        val acessoText = if (isAdm) "Acesso administrativo" else "Acesso de instrutor"
                        val matricula = document.getString("matricula")
                            ?: document.getString("cpf")?.takeLast(5)
                            ?: "98765"

                        tvCargoPerfil.text = cargoText
                        tvMatriculaEAcesso.text = "Matrícula: $matricula • $acessoText"

                        val nome = document.getString("nome")
                            ?: getSharedPreferences("UsuarioPref", MODE_PRIVATE).getString("nome_completo", "")
                            ?: ""
                        val email = document.getString("email")
                            ?: authUser?.email
                            ?: getSharedPreferences("UsuarioPref", MODE_PRIVATE).getString("email", "")
                            ?: ""
                        val telefone = document.getString("celular")
                            ?: document.getString("telefone")
                            ?: ""

                        val crefBruto = document.getString("cref") ?: ""
                        var numCref = document.getString("crefNumero") ?: ""
                        var ufCref = document.getString("crefUf") ?: ""

                        if (crefBruto.contains("/")) {
                            val partes = crefBruto.split("/")
                            if (numCref.isEmpty()) numCref = partes[0].trim()
                            if (ufCref.isEmpty()) ufCref = partes.getOrNull(1)?.trim() ?: "CE"
                        } else if (numCref.isEmpty() && crefBruto.isNotEmpty()) {
                            numCref = crefBruto
                        }

                        if (numCref.isEmpty()) numCref = "012345-G"
                        if (ufCref.isEmpty()) ufCref = "CE"

                        etNomeCompleto.setText(nome)
                        etEmail.setText(email)
                        etTelefone.setText(telefone)
                        etNumeroCref.setText(numCref)

                        val indexUf = ufsArray.indexOfFirst { it.startsWith(ufCref, ignoreCase = true) }
                        if (indexUf >= 0) {
                            spUfRegistro.setSelection(indexUf)
                        }

                        atualizarCrefAtual()
                    } else {
                        configurarValoresPadraoFallback(origemPerfil)
                    }
                }
                .addOnFailureListener {
                    configurarValoresPadraoFallback(origemPerfil)
                }
        } else {
            configurarValoresPadraoFallback(origemPerfil)
        }
    }

    private fun configurarValoresPadraoFallback(origemPerfil: String) {
        val userPrefs = getSharedPreferences("UsuarioPref", MODE_PRIVATE)
        val role = userPrefs.getString("user_role", "") ?: ""
        val isAdm = origemPerfil.equals("ADMIN", ignoreCase = true) || role == "admin" || role == "adm"

        val cargoText = if (isAdm) "Administrador" else "Instrutor"
        val acessoText = if (isAdm) "Acesso administrativo" else "Acesso de instrutor"

        tvCargoPerfil.text = cargoText
        tvMatriculaEAcesso.text = "Matrícula: 98765 • $acessoText"

        val nomeLocal = userPrefs.getString("nome_completo", "") ?: ""
        val emailLocal = userPrefs.getString("email", "") ?: ""

        if (nomeLocal.isNotEmpty()) etNomeCompleto.setText(nomeLocal)
        if (emailLocal.isNotEmpty()) etEmail.setText(emailLocal)
        if (etNumeroCref.text.isEmpty()) etNumeroCref.setText("012345-G")

        atualizarCrefAtual()
    }

    private fun salvarAlteracoes() {
        val nome = etNomeCompleto.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val telefone = etTelefone.text.toString().trim()
        val numeroCref = etNumeroCref.text.toString().trim()
        val ufSelectedStr = spUfRegistro.selectedItem?.toString() ?: "CE — Ceará"
        val ufSigla = ufSelectedStr.split(" —").firstOrNull()?.trim() ?: "CE"

        if (nome.isEmpty() || email.isEmpty() || numeroCref.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos obrigatórios (*)", Toast.LENGTH_SHORT).show()
            return
        }

        val crefFormatado = "$numeroCref/$ufSigla"
        val authUser = FirebaseAuth.getInstance().currentUser
        val userId = authUser?.uid ?: getSharedPreferences("UsuarioPref", MODE_PRIVATE).getString("user_id", "") ?: ""

        val updates = hashMapOf<String, Any>(
            "nome" to nome,
            "email" to email,
            "celular" to telefone,
            "telefone" to telefone,
            "cref" to crefFormatado,
            "crefNumero" to numeroCref,
            "crefUf" to ufSigla
        )

        if (userId.isNotEmpty()) {
            btnSalvarAlteracoes.isEnabled = false
            FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(userId)
                .set(updates, SetOptions.merge())
                .addOnSuccessListener {
                    btnSalvarAlteracoes.isEnabled = true
                    val primeiroNome = nome.split(" ").firstOrNull() ?: ""
                    getSharedPreferences("UsuarioPref", MODE_PRIVATE).edit()
                        .putString("nome_completo", nome)
                        .putString("primeiro_nome", primeiroNome)
                        .putString("email", email)
                        .apply()

                    Toast.makeText(this, "Dados atualizados com sucesso!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    btnSalvarAlteracoes.isEnabled = true
                    Toast.makeText(this, "Erro ao salvar dados: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, "Usuário não identificado", Toast.LENGTH_SHORT).show()
        }
    }
}
