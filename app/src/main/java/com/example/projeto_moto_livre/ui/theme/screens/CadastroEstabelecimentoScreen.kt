package com.example.projeto_moto_livre.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.projeto_moto_livre.data.viewmodel.AuthState
import com.example.projeto_moto_livre.data.viewmodel.AuthViewModel

@Composable
fun CadastroEstabelecimentoScreen(vm: AuthViewModel, onOk: () -> Unit) {
    val state by vm.state.collectAsState()

    var cnpj by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }

    var tentouCadastrar by remember { mutableStateOf(false) }

    LaunchedEffect(state) {
        if (tentouCadastrar && state is AuthState.Idle) {
            onOk()
            tentouCadastrar = false
        }
    }

    Column(Modifier.padding(16.dp)) {
        Text("Cadastro de Estabelecimento", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(cnpj, { cnpj = it }, label = { Text("CNPJ") })
        OutlinedTextField(senha, { senha = it }, label = { Text("Senha") })

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                tentouCadastrar = true
                vm.cadastrarEstab(cnpj, senha)
            },
            modifier = Modifier
                .fillMaxWidth()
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
