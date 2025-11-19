package com.example.projeto_moto_livre.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.projeto_moto_livre.data.viewmodel.AuthState
import com.example.projeto_moto_livre.data.viewmodel.AuthViewModel
import com.example.projeto_moto_livre.util.SessionManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    vm: AuthViewModel,
    onUsuarioOk: () -> Unit,
    onEstabOk: () -> Unit,
    onIrCadastroUsuario: () -> Unit,
    onIrCadastroEstab: () -> Unit
) {
    val state by vm.state.collectAsState()

    // ✅ MOVER AS VARIÁVEIS PRA FORA DO COLUMN
    var cpf by remember { mutableStateOf("") }
    var senhaU by remember { mutableStateOf("") }
    var cnpj by remember { mutableStateOf("") }
    var senhaE by remember { mutableStateOf("") }

    // ✅ VERIFICA SE TEM ALGUÉM LOGADO
    val temAlguemLogado = SessionManager.isUsuarioLogado || SessionManager.isEstabelecimentoLogado

    Scaffold(
        topBar = {
            if (temAlguemLogado) {
                TopAppBar(
                    title = { Text("Login") },
                    actions = {
                        Button(
                            onClick = {
                                SessionManager.logout()
                                // ✅ AGORA CONSEGUE ACESSAR AS VARIÁVEIS
                                cpf = ""
                                senhaU = ""
                                cnpj = ""
                                senhaE = ""
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            )
                        ) {
                            Text("SAIR")
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // ✅ AGORA O CONTEÚDO FICA AQUI DENTRO
            Text("Login Usuário", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = cpf,
                onValueChange = { cpf = it },
                label = { Text("CPF") }
            )
            OutlinedTextField(
                value = senhaU,
                onValueChange = { senhaU = it },
                label = { Text("Senha") }
            )
            Button(
                onClick = { vm.loginUsuario(cpf, senhaU) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text("Entrar (Usuário)")
            }
            TextButton(onClick = onIrCadastroUsuario) {
                Text("Criar conta de Usuário")
            }

            Spacer(Modifier.height(24.dp))

            Text("Login Estabelecimento", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = cnpj,
                onValueChange = { cnpj = it },
                label = { Text("CNPJ") }
            )
            OutlinedTextField(
                value = senhaE,
                onValueChange = { senhaE = it },
                label = { Text("Senha") }
            )
            Button(
                onClick = { vm.loginEstab(cnpj, senhaE) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text("Entrar (Estabelecimento)")
            }
            TextButton(onClick = onIrCadastroEstab) {
                Text("Criar conta de Estabelecimento")
            }

            when (val s = state) {
                is AuthState.SucessoUsuario -> LaunchedEffect(s) { onUsuarioOk() }
                is AuthState.SucessoEstab -> LaunchedEffect(s) { onEstabOk() }
                is AuthState.Erro -> Text(s.msg, color = MaterialTheme.colorScheme.error)
                else -> {}
            }
        }
    }
}