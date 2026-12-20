package br.agente.voz

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.graphics.Rect
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Etapa 1: só LÊ a tela. A cada troca de janela, monta um texto com a árvore
 * de elementos e manda pro Logcat e pra tela do app. Não toca em nada.
 */
class AgentAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        instancia = this
        _ligado.value = true
        Log.i(TAG, "Serviço de acessibilidade ligado")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            lerTela("troca de janela")
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        instancia = null
        _ligado.value = false
        super.onDestroy()
    }

    /** Lê a janela ativa e publica o resultado em [ultimaLeitura]. */
    fun lerTela(motivo: String): String {
        val texto = montarTexto(motivo)
        _ultimaLeitura.value = texto
        texto.lines().forEach { Log.d(TAG, it) } // Logcat corta linhas muito longas
        return texto
    }

    private fun montarTexto(motivo: String): String {
        val teclado = getSystemService(KeyguardManager::class.java)
        if (teclado.isKeyguardLocked) return "[$motivo] Tela bloqueada: não leio nada."

        val raiz = rootInActiveWindow ?: return "[$motivo] Sem janela ativa (rootInActiveWindow = null)."
        val pacote = raiz.packageName?.toString() ?: "?"
        if (pacote in Settings.get(this).appsBloqueados) {
            return "[$motivo] App bloqueado ($pacote): não leio nada."
        }

        val sb = StringBuilder("[$motivo] app=$pacote\n")
        descer(raiz, 0, sb)
        return sb.toString()
    }

    private fun descer(no: AccessibilityNodeInfo, nivel: Int, sb: StringBuilder) {
        val caixa = Rect().also { no.getBoundsInScreen(it) }
        val classe = no.className?.toString()?.substringAfterLast('.') ?: "?"
        val texto = if (no.isPassword) "(senha oculta)" else no.text?.toString()
        val desc = no.contentDescription?.toString()

        sb.append("  ".repeat(nivel)).append(classe)
        if (!texto.isNullOrBlank()) sb.append(" texto=\"").append(texto.take(60)).append('"')
        if (!desc.isNullOrBlank()) sb.append(" desc=\"").append(desc.take(60)).append('"')
        no.viewIdResourceName?.let { sb.append(" id=").append(it.substringAfter(":id/")) }
        if (no.isClickable) sb.append(" [clica]")
        if (no.isEditable) sb.append(" [edita]")
        if (no.isScrollable) sb.append(" [rola]")
        if (!no.isVisibleToUser) sb.append(" [invisível]")
        sb.append(" ").append(caixa.toShortString()).append('\n')

        for (i in 0 until no.childCount) {
            no.getChild(i)?.let { descer(it, nivel + 1, sb) }
        }
    }

    companion object {
        const val TAG = "AgenteVoz"

        @Volatile var instancia: AgentAccessibilityService? = null
            private set

        private val _ligado = MutableStateFlow(false)
        val ligado: StateFlow<Boolean> = _ligado

        private val _ultimaLeitura = MutableStateFlow("")
        val ultimaLeitura: StateFlow<String> = _ultimaLeitura
    }
}
