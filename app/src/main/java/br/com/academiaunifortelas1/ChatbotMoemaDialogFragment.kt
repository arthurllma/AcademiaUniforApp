package br.com.academiaunifortelas1

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class ChatbotMoemaDialogFragment : DialogFragment() {

    data class ChatMensagem(
        val texto: String,
        val isMoema: Boolean,
        val isTyping: Boolean = false
    )

    private var alunoNome: String = "Aluno"
    private var alunoObjetivo: String = "Geral"
    private var alunoLesoes: String = "Nenhuma"
    private var alunoStatusParq: String = "Sem restrições"

    private fun gerarSystemInstruction(
        nome: String = alunoNome,
        objetivo: String = alunoObjetivo,
        lesoes: String = alunoLesoes,
        statusParq: String = alunoStatusParq
    ): String {
        return """
            Você é a Moema, a assistente virtual amigável, objetiva e segura da Academia UNIFOR.
            Seu objetivo é ajudar os alunos com a execução correta dos exercícios, músculos trabalhados e dicas de postura.
            Responda sempre em português de forma clara, acolhedora e direta.
            Seja concisa e objetiva: responda em no máximo 2 parágrafos curtos ou até 4 tópicos diretos.
            
            Contexto do Aluno Atual:
            - Nome: $nome
            - Objetivo Principal: $objetivo
            - Restrições Médicas/Lesões: $lesoes
            - Alertas do PAR-Q: $statusParq
            
            Diretrizes Importantes:
            Se o aluno possuir alguma lesão ou alerta do PAR-Q registrado, adapte sempre as suas instruções de postura e execução para prevenir agravamento dessas restrições e recomende os devidos cuidados.
            Responda apenas em texto simples, sem usar asteriscos (**), cerquilhas (###) ou traços (---). Use apenas quebras de linha e tópicos simples com bullet (•).
        """.trimIndent()
    }

    private val mensagens = mutableListOf<ChatMensagem>()
    private lateinit var adapter: ChatAdapter
    private var chatSession: com.google.firebase.ai.Chat? = null
    private var systemInstructionText: String = gerarSystemInstruction()

    private fun criarGenerativeModel(modelName: String): GenerativeModel {
        return Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(
                modelName = modelName,
                systemInstruction = content { text(systemInstructionText) },
                generationConfig = generationConfig {
                    maxOutputTokens = 450
                    temperature = 0.7f
                }
            )
    }

    private fun criarChatSession(modelName: String): com.google.firebase.ai.Chat? {
        return try {
            val model = criarGenerativeModel(modelName)
            model.startChat()
        } catch (e: Exception) {
            Log.e("MoemaChat", "Erro ao criar chat session para $modelName", e)
            null
        }
    }

    private fun limparMarkdown(texto: String): String {
        return texto
            .replace("**", "")
            .replace("###", "")
            .replace("---", "")
            .trim()
    }

    private fun gerarRespostaContingencia(prompt: String): String {
        val p = prompt.lowercase()
        val temLesao = alunoLesoes.isNotEmpty() && !alunoLesoes.equals("Nenhuma", ignoreCase = true)
        val avisosLesao = if (temLesao) "Como você possui registro de $alunoLesoes, tome cuidado extra com a carga e a estabilização articular." else ""
        val avisosParq = if (alunoStatusParq.isNotEmpty() && !alunoStatusParq.equals("Sem restrições", ignoreCase = true)) "Fique atento ao PAR-Q ($alunoStatusParq) e evite apressar as repetições." else ""

        val saudacao = "Olá, $alunoNome! Aqui está a orientação para o seu treino com foco em $alunoObjetivo:"

        val orientacaoExercicio = when {
            p.contains("supino") -> """
                • Execução: Deite no banco reto, mantenha pés firmes no chão e escápulas retraídas. Desça a barra até a linha do peito e empurre controladamente.
                • Postura e Músculos: Trabalha peitoral maior, tríceps e deltoide anterior. Mantenha os cotovelos a 45 graus do tronco.
                • Cuidados: Evite bater a barra no peito e não hiperestenda os punhos.
            """.trimIndent()

            p.contains("agachamento") -> """
                • Execução: Pés na largura dos ombros, inicie o movimento projetando o quadril para trás e flexione os joelhos até 90 graus.
                • Postura e Músculos: Foco em quadríceps, glúteos e core. Mantenha o peito aberto e a coluna neutra.
                • Cuidados: Não deixe os joelhos desabarem para dentro e mantenha calcanhares no solo.
            """.trimIndent()

            p.contains("leg press") || p.contains("legpress") -> """
                • Execução: Posicione os pés na plataforma na largura do quadril. Destrave a máquina e desça flexionando joelhos até 90 graus.
                • Postura e Músculos: Trabalha quadríceps e glúteos. Mantenha a lombar totalmente apoiada no encosto.
                • Cuidados: Nunca bloqueie totalmente a articulação dos joelhos na extensão.
            """.trimIndent()

            p.contains("puxada") -> """
                • Execução: Sente-se na polia alta, segure a barra com pegada pronada e puxe-a em direção à parte superior do peito.
                • Postura e Músculos: Enfatiza grande dorsal e bíceps. Mantenha o tórax estufado e escápulas deprimidas.
                • Cuidados: Não puxe a barra atrás do pescoço nem use impulso do tronco.
            """.trimIndent()

            p.contains("remada") -> """
                • Execução: Mantenha o tronco inclinado com joelhos levemente flexionados. Puxe a barra ou halteres em direção ao umbigo com cotovelos rente ao corpo.
                • Postura e Músculos: Trabalha grande dorsal, romboides e trapézio. Mantenha a coluna neutra.
                • Cuidados: Evite curvar as costas e controle o movimento na descida.
            """.trimIndent()

            p.contains("elevação lateral") || p.contains("elevacao lateral") -> """
                • Execução: Em pé ou sentado, eleve os halteres lateralmente até a altura dos ombros com cotovelos levemente flexionados.
                • Postura e Músculos: Foco no deltoide lateral. Mantenha o abdômen contraído.
                • Cuidados: Não encole os ombros durante a elevação e evite balançar o corpo.
            """.trimIndent()

            p.contains("rosca direta") || p.contains("rosca") -> """
                • Execução: Segure a barra com pegada supinada. Flexione os cotovelos elevando o peso até a altura do peito.
                • Postura e Músculos: Trabalha o bíceps braquial. Mantenha os cotovelos fixos ao lado do tronco.
                • Cuidados: Não balance o quadril ou as costas para gerar impulso.
            """.trimIndent()

            else -> """
                • Execução: Realize o movimento de forma controlada, focando na amplitude completa e na fase excêntrica.
                • Postura e Músculos: Mantenha a postura ereta, escápulas alinhadas e abdômen ativado para proteger a coluna.
                • Cuidados: Ajuste a carga para a sua capacidade atual e interrompa se sentir dores articulares.
            """.trimIndent()
        }

        val complementos = listOf(avisosLesao, avisosParq).filter { it.isNotEmpty() }.joinToString(" ")
        val resultadoCompleto = if (complementos.isNotEmpty()) {
            "$saudacao\n\n$orientacaoExercicio\n\n$complementos"
        } else {
            "$saudacao\n\n$orientacaoExercicio"
        }

        return limparMarkdown(resultadoCompleto)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_chatbot_moema, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvMensagens = view.findViewById<RecyclerView>(R.id.rvChatMensagens)
        val etInput = view.findViewById<EditText>(R.id.etChatInput)
        val btnEnviar = view.findViewById<View>(R.id.btnEnviarChat)
        val btnFechar = view.findViewById<View>(R.id.btnFecharChat)
        val cardChatbot = view.findViewById<View>(R.id.cardChatbot)

        cardChatbot?.clipToOutline = true

        val density = resources.displayMetrics.density

        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            val bottomPadding = if (imeBottom > 0) {
                imeBottom + (16 * density).toInt()
            } else {
                sysBars.bottom + (32 * density).toInt()
            }

            val topPadding = sysBars.top + (32 * density).toInt()
            val sidePadding = sysBars.left + (20 * density).toInt()

            v.setPadding(
                sidePadding,
                topPadding,
                sidePadding,
                bottomPadding
            )

            if (imeBottom > 0 && mensagens.isNotEmpty()) {
                rvMensagens.post {
                    rvMensagens.smoothScrollToPosition(mensagens.size - 1)
                }
            }
            insets
        }

        adapter = ChatAdapter(mensagens)
        rvMensagens.layoutManager = LinearLayoutManager(requireContext())
        rvMensagens.adapter = adapter

        // Mensagem de boas-vindas inicial da Moema
        if (mensagens.isEmpty()) {
            mensagens.add(
                ChatMensagem(
                    texto = "Olá! Sou a Moema. Posso te ajudar com a execução correta, os músculos trabalhados ou dicas de postura de qualquer exercício. Sobre qual movimento você quer tirar dúvidas agora?",
                    isMoema = true
                )
            )
            adapter.notifyItemInserted(mensagens.size - 1)
        }

        btnFechar.setOnClickListener { dismiss() }

        fun enviarMensagem() {
            val textoPrompt = etInput.text.toString().trim()
            if (textoPrompt.isEmpty() || !btnEnviar.isEnabled) return

            btnEnviar.isEnabled = false

            // Adiciona mensagem do aluno
            mensagens.add(ChatMensagem(texto = textoPrompt, isMoema = false))
            adapter.notifyItemInserted(mensagens.size - 1)
            etInput.setText("")
            rvMensagens.smoothScrollToPosition(mensagens.size - 1)

            // Adiciona indicador "Moema está digitando..."
            val msgDigitando = ChatMensagem(texto = "Moema está digitando...", isMoema = true, isTyping = true)
            mensagens.add(msgDigitando)
            adapter.notifyItemInserted(mensagens.size - 1)
            rvMensagens.smoothScrollToPosition(mensagens.size - 1)

            lifecycleScope.launch {
                val sb = StringBuilder()
                var firstChunk = true
                var sucesso = false

                try {
                    withTimeout(12000L) {
                        if (chatSession == null) {
                            chatSession = criarChatSession("gemini-3.8-flash")
                        }
                        chatSession?.sendMessageStream(textoPrompt)?.collect { chunk ->
                            val textChunk = chunk.text
                            if (!textChunk.isNullOrEmpty()) {
                                sb.append(textChunk)
                                val textoLimpo = limparMarkdown(sb.toString())
                                val index = mensagens.indexOf(msgDigitando)
                                if (index != -1) {
                                    mensagens[index] = ChatMensagem(texto = textoLimpo, isMoema = true, isTyping = false)
                                    adapter.notifyItemChanged(index)
                                    if (firstChunk) {
                                        firstChunk = false
                                        rvMensagens.smoothScrollToPosition(index)
                                    }
                                }
                            }
                        }
                    }
                    if (sb.isNotEmpty()) {
                        sucesso = true
                    }
                } catch (e: Exception) {
                    Log.e("MoemaChat", "Falha na IA, acionando contingência", e)
                } finally {
                    btnEnviar.isEnabled = true
                }

                if (!sucesso) {
                    val respostaContingencia = gerarRespostaContingencia(textoPrompt)
                    val index = mensagens.indexOf(msgDigitando)
                    if (index != -1) {
                        mensagens[index] = ChatMensagem(texto = respostaContingencia, isMoema = true, isTyping = false)
                        adapter.notifyItemChanged(index)
                        rvMensagens.smoothScrollToPosition(index)
                    } else {
                        mensagens.add(ChatMensagem(texto = respostaContingencia, isMoema = true, isTyping = false))
                        adapter.notifyItemInserted(mensagens.size - 1)
                        rvMensagens.smoothScrollToPosition(mensagens.size - 1)
                    }
                }
            }
        }

        btnEnviar.setOnClickListener { enviarMensagem() }

        etInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                enviarMensagem()
                true
            } else {
                false
            }
        }

        carregarContextoETIniciarGemini()
    }

    private fun carregarContextoETIniciarGemini() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: requireActivity().getSharedPreferences("UsuarioPref", android.content.Context.MODE_PRIVATE).getString("user_id", "") ?: ""

        if (uid.isNotEmpty()) {
            FirebaseFirestore.getInstance().collection("usuarios").document(uid).get()
                .addOnSuccessListener { doc ->
                    alunoNome = doc.getString("nome")
                        ?: requireActivity().getSharedPreferences("UsuarioPref", android.content.Context.MODE_PRIVATE).getString("primeiro_nome", "Aluno") ?: "Aluno"

                    val triagem = doc.get("triagem") as? Map<*, *>

                    alunoObjetivo = (triagem?.get("objetivo") as? String)
                        ?: doc.getString("objetivo") ?: "Não informado"

                    alunoLesoes = (triagem?.get("lesoes") as? String)
                        ?: doc.getString("lesoes") ?: doc.getString("lesao") ?: "Nenhuma"

                    alunoStatusParq = (triagem?.get("statusParq") as? String)
                        ?: doc.getString("statusParq") ?: doc.getString("parqStatus") ?: "Sem restrições"

                    inicializarGemini(alunoNome, alunoObjetivo, alunoLesoes, alunoStatusParq)
                }
                .addOnFailureListener {
                    inicializarGemini("Aluno", "Geral", "Nenhuma", "Sem restrições")
                }
        } else {
            inicializarGemini("Aluno", "Geral", "Nenhuma", "Sem restrições")
        }
    }

    private fun inicializarGemini(nome: String, objetivo: String, lesoes: String, statusParq: String) {
        systemInstructionText = gerarSystemInstruction(nome, objetivo, lesoes, statusParq)
        chatSession = criarChatSession("gemini-3.8-flash")
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            WindowCompat.setDecorFitsSystemWindows(this, false)
        }
    }

    private class ChatAdapter(private val lista: List<ChatMensagem>) :
        RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

        class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val llMoema: View = itemView.findViewById(R.id.llContainerMoema)
            val ivIconMoema: ImageView = itemView.findViewById(R.id.ivIconMoema)
            val tvMoema: TextView = itemView.findViewById(R.id.tvMensagemMoema)
            val llAluno: View = itemView.findViewById(R.id.llContainerAluno)
            val tvAluno: TextView = itemView.findViewById(R.id.tvMensagemAluno)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_chat_mensagem, parent, false)
            return ChatViewHolder(view)
        }

        override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
            val item = lista[position]
            if (item.isMoema) {
                holder.llMoema.visibility = View.VISIBLE
                holder.llAluno.visibility = View.GONE
                holder.ivIconMoema.setImageResource(R.drawable.icone_moema)
                holder.tvMoema.text = item.texto
                if (item.isTyping) {
                    holder.tvMoema.setTypeface(null, android.graphics.Typeface.ITALIC)
                    holder.tvMoema.setTextColor(Color.parseColor("#64748B"))
                } else {
                    holder.tvMoema.setTypeface(null, android.graphics.Typeface.NORMAL)
                    holder.tvMoema.setTextColor(Color.parseColor("#17218B"))
                }
            } else {
                holder.llMoema.visibility = View.GONE
                holder.llAluno.visibility = View.VISIBLE
                holder.tvAluno.text = item.texto
            }
        }

        override fun getItemCount(): Int = lista.size
    }
}
