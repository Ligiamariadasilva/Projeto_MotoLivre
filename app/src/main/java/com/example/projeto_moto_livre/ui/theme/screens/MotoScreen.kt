package com.example.projeto_moto_livre.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp // ✅ ÍCONE CORRETO
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.projeto_moto_livre.data.Moto
import com.example.projeto_moto_livre.data.viewmodel.MotoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotoScreen(
    viewModel: MotoViewModel,
    onLogout: () -> Unit
) {
    val motos by viewModel.motoList.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var motoEditavel by remember { mutableStateOf<Moto?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Motos Cadastradas") },
                actions = {
                    // ✅ BOTÃO DE SAIR FUNCIONANDO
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
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Adicionar Moto")
            }
        }
    ) { innerPadding ->
        // ✅ CORRIGIDO: Usar innerPadding corretamente
        if (motos.isEmpty()) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Nenhuma moto cadastrada", style = MaterialTheme.typography.titleMedium)
                Text("Clique no botão + para adicionar uma moto", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding) // ✅ CORRETO
                    .padding(16.dp)
            ) {
                items(motos) { moto ->
                    MotoItem(
                        moto = moto,
                        onDelete = { viewModel.deletarMoto(moto.id) },
                        onEdit = { motoEditavel = it }
                    )
                }
            }
        }

        // Dialog para adicionar nova moto
        if (showDialog) {
            MotoFormDialog(
                onDismissRequest = { showDialog = false },
                onAddClick = { modelo, marca, estilo, ano, valor ->
                    if (modelo.isNotEmpty() && marca.isNotEmpty()) {
                        viewModel.inserirMoto(
                            Moto(
                                modelo = modelo,
                                marca = marca,
                                estilo = estilo,
                                ano = ano.toIntOrNull() ?: 0,
                                valorDiaria = valor.toDoubleOrNull() ?: 0.0,
                                estabelecimentoId = 1 // ⚠️ PRECISAMOS CORRIGIR ISSO DEPOIS
                            )
                        )
                    }
                    showDialog = false
                }
            )
        }

        // Dialog para editar moto existente
        motoEditavel?.let { moto ->
            MotoFormDialog(
                nomeInicial = moto.modelo,
                marcaInicial = moto.marca,
                estiloInicial = moto.estilo,
                anoInicial = moto.ano.toString(),
                valorInicial = moto.valorDiaria.toString(),
                onDismissRequest = { motoEditavel = null },
                onAddClick = { modelo, marca, estilo, ano, valor ->
                    viewModel.atualizarMoto(
                        moto.copy(
                            modelo = modelo,
                            marca = marca,
                            estilo = estilo,
                            ano = ano.toIntOrNull() ?: 0,
                            valorDiaria = valor.toDoubleOrNull() ?: 0.0
                        )
                    )
                    motoEditavel = null
                }
            )
        }
    }
}

@Composable
fun MotoItem(moto: Moto, onDelete: () -> Unit, onEdit: (Moto) -> Unit) {
    Card(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(10.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Modelo: ${moto.modelo}", style = MaterialTheme.typography.titleMedium)
            Text("Marca: ${moto.marca}")
            Text("Estilo: ${moto.estilo}")
            Text("Ano: ${moto.ano}")
            Text("Valor diária: R$ ${moto.valorDiaria}")
            Spacer(Modifier.height(10.dp))
            Row {
                Button(
                    onClick = { onEdit(moto) },
                    modifier = Modifier.weight(1f)
                ) { Text("Editar") }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f)
                ) { Text("Excluir") }
            }
        }
    }
}

@Composable
fun MotoFormDialog(
    onDismissRequest: () -> Unit,
    onAddClick: (String, String, String, String, String) -> Unit,
    nomeInicial: String = "",
    marcaInicial: String = "",
    estiloInicial: String = "",
    anoInicial: String = "",
    valorInicial: String = ""
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                var modelo by remember { mutableStateOf(nomeInicial) }
                var marca by remember { mutableStateOf(marcaInicial) }
                var estilo by remember { mutableStateOf(estiloInicial) }
                var ano by remember { mutableStateOf(anoInicial) }
                var valor by remember { mutableStateOf(valorInicial) }

                OutlinedTextField(value = modelo, onValueChange = { modelo = it }, label = { Text("Modelo") })
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = marca, onValueChange = { marca = it }, label = { Text("Marca") })
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = estilo, onValueChange = { estilo = it }, label = { Text("Estilo (Cruiser, Esportiva, etc.)") })
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = ano, onValueChange = { ano = it }, label = { Text("Ano") })
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = valor, onValueChange = { valor = it }, label = { Text("Valor da diária") })
                Spacer(Modifier.height(16.dp))

                Button(onClick = { onAddClick(modelo, marca, estilo, ano, valor) }) {
                    Text("Salvar")
                }
            }
        }
    }
}