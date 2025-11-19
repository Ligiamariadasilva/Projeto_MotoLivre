package com.example.projeto_moto_livre.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.projeto_moto_livre.data.viewmodel.AuthState
import com.example.projeto_moto_livre.data.viewmodel.AuthViewModel

@Composable
fun CadastroUsuarioScreen(vm: AuthViewModel, onOk: () -> Unit) {
    val state by vm.state.collectAsState()

    var cpf by remember { mutableStateOf("") }
    var nome by remember { mutableStateOf("") }
    var cep by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }

    // Flag pra saber se essa tela acionou um cadastro
    var tentouCadastrar by remember { mutableStateOf(false) }

    // Quando o state voltar pra Idle depois de um cadastro, considera sucesso
    LaunchedEffect(state) {
        if (tentouCadastrar && state is AuthState.Idle) {
            onOk()
            tentouCadastrar = false
        }
    }

    Column(Modifier.padding(16.dp)) {
        Text("Cadastro de Usuário", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(cpf, { cpf = it }, label = { Text("CPF") })
        OutlinedTextField(nome, { nome = it }, label = { Text("Nome") })
        OutlinedTextField(cep, { cep = it }, label = { Text("CEP") })
        OutlinedTextField(senha, { senha = it }, label = { Text("Senha") })

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                tentouCadastrar = true
                vm.cadastrarUsuario(cpf, nome, cep, senha)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cadastrar")
        }

        Spacer(Modifier.height(8.dp))

        when (val s = state) {
            is AuthState.Loading -> {
                CircularProgressIndicator()
            }
            is AuthState.Erro -> {
                Text(
                    s.msg,
                    color = MaterialTheme.colorScheme.error
                )
            }
            else -> {}
        }
    }
}
