package com.example.projeto_moto_livre

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.projeto_moto_livre.data.viewmodel.AuthViewModel
import com.example.projeto_moto_livre.data.viewmodel.MotoViewModel
import com.example.projeto_moto_livre.ui.screens.*
import com.example.projeto_moto_livre.ui.theme.ProjetoMotoLivreTheme
import com.example.projeto_moto_livre.util.SessionManager

class MainActivity : ComponentActivity() {
    private val authVM: AuthViewModel by viewModels { AuthViewModelFactory(application as MotoLivreApplication) }
    private val motoVM: MotoViewModel by viewModels { MotoViewModelFactory(application as MotoLivreApplication) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ProjetoMotoLivreTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val nav = rememberNavController()

                    NavHost(navController = nav, startDestination = "login") {
                        composable("login") {
                            LoginScreen(
                                vm = authVM,
                                onUsuarioOk = {
                                    nav.navigate("motos") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onEstabOk = {
                                    nav.navigate("motos") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onIrCadastroUsuario = { nav.navigate("cad_usuario") },
                                onIrCadastroEstab = { nav.navigate("cad_estab") }
                            )
                        }
                        composable("cad_usuario") {
                            CadastroUsuarioScreen(vm = authVM) { nav.popBackStack() }
                        }
                        composable("cad_estab") {
                            CadastroEstabelecimentoScreen(vm = authVM) { nav.popBackStack() }
                        }
                        // No NavHost, ATUALIZE a tela "motos":
                        composable("motos") {
                            // ✅ VERIFICA O TIPO DE USUÁRIO E MOSTRA TELA CORRETA
                            if (SessionManager.podeGerenciarMotos()) {
                                // Estabelecimento - Tela completa com CRUD
                                MotoScreen(
                                    viewModel = motoVM,
                                    onLogout = {
                                        SessionManager.logout()
                                        val intent = Intent(this@MainActivity, MainActivity::class.java)
                                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        startActivity(intent)
                                        finish()
                                    }
                                )
                            } else {
                                // Usuário - Apenas visualização
                                VisualizarMotosScreen(
                                    viewModel = motoVM,
                                    onLogout = {
                                        SessionManager.logout()
                                        val intent = Intent(this@MainActivity, MainActivity::class.java)
                                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        startActivity(intent)
                                        finish()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}