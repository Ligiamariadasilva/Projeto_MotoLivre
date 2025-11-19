package com.example.projeto_moto_livre.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.projeto_moto_livre.data.Moto
import com.example.projeto_moto_livre.data.viewmodel.MotoViewModel
import com.example.projeto_moto_livre.util.SessionManager
import com.example.projeto_moto_livre.data.Emprestimo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisualizarMotosScreen(
    viewModel: MotoViewModel,
    onLogout: () -> Unit
) {
    val motos by viewModel.motoList.collectAsState()
    var emprestimoAtivo by remember { mutableStateOf<Emprestimo?>(null) }

    // ✅ BUSCA O EMPRÉSTIMO ATIVO DIRETO DO VIEWMODEL
    LaunchedEffect(Unit) {
        emprestimoAtivo = viewModel.getEmprestimoAtivo()
    }

    // ✅ ATUALIZA QUANDO A LISTA DE MOTOS MUDAR (após devolução)
    LaunchedEffect(motos) {
        emprestimoAtivo = viewModel.getEmprestimoAtivo()
    }

    Scaffold(
        // ✅ ADICIONA O TOPAPPBAR COM BOTÃO SAIR
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        // ✅ TÍTULO DINÂMICO BASEADO NO TIPO DE USUÁRIO
                        if (SessionManager.podeGerenciarMotos()) "Minhas Motos"
                        else "Motos Disponíveis"
                    )
                },
                actions = {
                    // ✅ MOSTRAR STATUS DO EMPRÉSTIMO ATUAL (opcional)
                    if (emprestimoAtivo != null && SessionManager.podeApenasVisualizar()) {
                        Text(
                            "Empréstimo Ativo",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                    }
                    // ✅ BOTÃO SAIR - AGORA APARECE!
                    Button(
                        onClick = onLogout,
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
    ) { padding ->
        if (motos.isEmpty()) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Nenhuma moto disponível", style = MaterialTheme.typography.titleMedium)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
            ) {
                items(motos) { moto ->
                    MotoCardVisualizacao(
                        moto = moto,
                        emprestimoAtivo = emprestimoAtivo,
                        onEmprestar = {
                            if (SessionManager.isUsuarioLogado) {
                                viewModel.emprestarMoto(
                                    motoId = moto.id,
                                    usuarioId = SessionManager.usuarioLogadoId,
                                    estabelecimentoId = moto.estabelecimentoId
                                )
                                // ✅ ATUALIZA O EMPRÉSTIMO ATIVO APÓS EMPRESTAR
                                emprestimoAtivo = viewModel.getEmprestimoAtivo()
                            }
                        },
                        onDevolver = { emprestimoId ->
                            // ✅ CHAMA A DEVOLUÇÃO E ATUALIZA O ESTADO
                            viewModel.devolverMoto(moto.id, emprestimoId)
                            emprestimoAtivo = null // Já remove visualmente
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MotoCardVisualizacao(
    moto: Moto,
    emprestimoAtivo: Emprestimo?,
    onEmprestar: () -> Unit,
    onDevolver: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Modelo: ${moto.modelo}", style = MaterialTheme.typography.titleMedium)
            Text("Marca: ${moto.marca}")
            Text("Estilo: ${moto.estilo}")
            Text("Ano: ${moto.ano}")
            Text("Valor diária: R$ ${moto.valorDiaria}")

            // ✅ STATUS DA MOTO
            Text(
                text = if (moto.disponivel) "✅ Disponível" else "❌ Indisponível",
                color = if (moto.disponivel) Color.Green else Color.Red
            )

            // ✅ BOTÕES DE AÇÃO
            if (SessionManager.podeApenasVisualizar()) {
                Spacer(Modifier.height(10.dp))

                when {
                    // ✅ USUÁRIO TEM ESTA MOTO EMPRESTADA - BOTÃO DEVOLVER
                    emprestimoAtivo?.motoId == moto.id -> {
                        Button(
                            onClick = {
                                onDevolver(emprestimoAtivo.id) // ✅ PASSA O ID CORRETO
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("🚀 Devolver Moto")
                        }
                    }
                    // ✅ MOTO DISPONÍVEL E USUÁRIO SEM EMPRÉSTIMO
                    moto.disponivel && emprestimoAtivo == null -> {
                        Button(
                            onClick = onEmprestar,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("🏍️ Fazer Empréstimo")
                        }
                    }
                    // ✅ USUÁRIO JÁ TEM OUTRA MOTO EMPRESTADA
                    emprestimoAtivo != null && emprestimoAtivo.motoId != moto.id -> {
                        Text(
                            "⚠️ Você já tem uma moto emprestada",
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}