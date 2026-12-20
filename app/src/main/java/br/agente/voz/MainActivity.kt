package br.agente.voz

import android.content.Intent
import android.os.Bundle
import android.provider.Settings as AndroidSettings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme { Surface(Modifier.fillMaxSize()) { TelaAjustes() } }
        }
    }
}

@Composable
private fun TelaAjustes() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val ajustes = remember { Settings.get(context) }

    var chaveAnthropic by remember { mutableStateOf(ajustes.chaveAnthropic) }
    var chavePicovoice by remember { mutableStateOf(ajustes.chavePicovoice) }
    var modelo by remember { mutableStateOf(ajustes.modelo) }
    var palavra by remember { mutableStateOf(ajustes.palavraAtivacao) }
    var bloqueados by remember { mutableStateOf(ajustes.appsBloqueados.joinToString("\n")) }
    var aviso by remember { mutableStateOf("") }

    val ligado by AgentAccessibilityService.ligado.collectAsStateWithLifecycle()
    val leitura by AgentAccessibilityService.ultimaLeitura.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Agente de Voz — ajustes", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = chaveAnthropic, onValueChange = { chaveAnthropic = it },
            label = { Text("Chave da Anthropic") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = chavePicovoice, onValueChange = { chavePicovoice = it },
            label = { Text("AccessKey da Picovoice") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = modelo, onValueChange = { modelo = it },
            label = { Text("Modelo") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = palavra, onValueChange = { palavra = it },
            label = { Text("Palavra de ativação") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = bloqueados, onValueChange = { bloqueados = it },
            label = { Text("Apps bloqueados (um package por linha)") },
            minLines = 4, modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = {
            ajustes.chaveAnthropic = chaveAnthropic
            ajustes.chavePicovoice = chavePicovoice
            ajustes.modelo = modelo
            ajustes.palavraAtivacao = palavra
            ajustes.appsBloqueados = bloqueados.lines()
            aviso = "Salvo."
        }) { Text("Salvar") }
        if (aviso.isNotEmpty()) Text(aviso)

        HorizontalDivider()
        Text("Testar módulos", style = MaterialTheme.typography.titleMedium)

        Text(if (ligado) "Acessibilidade: LIGADA" else "Acessibilidade: desligada")
        Button(onClick = {
            context.startActivity(Intent(AndroidSettings.ACTION_ACCESSIBILITY_SETTINGS))
        }) { Text("Abrir ajustes de acessibilidade") }

        var lerDaqui3s by remember { mutableStateOf(false) }
        Button(enabled = ligado && !lerDaqui3s, onClick = { lerDaqui3s = true }) {
            Text(if (lerDaqui3s) "Lendo em 3 s… troque de app" else "Ler a tela daqui a 3 s")
        }
        LaunchedEffect(lerDaqui3s) {
            if (lerDaqui3s) {
                delay(3000)
                AgentAccessibilityService.instancia?.lerTela("teste manual")
                lerDaqui3s = false
            }
        }

        Text("Última leitura da tela:", style = MaterialTheme.typography.titleSmall)
        SelectionContainer {
            Text(
                leitura.ifEmpty { "(nada ainda — abra outro app com o serviço ligado)" },
                fontFamily = FontFamily.Monospace, fontSize = 11.sp,
            )
        }
    }
}
