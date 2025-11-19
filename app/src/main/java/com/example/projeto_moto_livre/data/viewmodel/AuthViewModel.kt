// data/viewmodel/AuthViewModel.kt - CORRIGIDO
package com.example.projeto_moto_livre.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projeto_moto_livre.MotoLivreApplication
import com.example.projeto_moto_livre.data.Estabelecimento
import com.example.projeto_moto_livre.data.Usuario
import com.example.projeto_moto_livre.data.repository.AuthRepository
import com.example.projeto_moto_livre.util.SecurityUtils // ✅ ADD ESTA LINHA
import com.example.projeto_moto_livre.util.SessionManager // ✅ ADD ESTA LINHA
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    data object Idle : AuthState()
    data object Loading : AuthState()
    data class SucessoUsuario(val usuario: Usuario) : AuthState()
    data class SucessoEstab(val estab: Estabelecimento) : AuthState()
    data class Erro(val msg: String) : AuthState()
}

class AuthViewModel(app: MotoLivreApplication) : ViewModel() {
    private val repo = AuthRepository(app)

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state

    // === Login ===
    fun loginUsuario(cpf: String, senha: String) = viewModelScope.launch {
        _state.value = AuthState.Loading
        val senhaHash = SecurityUtils.hashPassword(senha)
        val u = repo.loginUsuario(cpf.trim(), senhaHash)
        _state.value = if (u != null) {
            SessionManager.loginUsuario(u.id) // ✅ CHAMA FUNÇÃO CORRETA
            AuthState.SucessoUsuario(u)
        } else AuthState.Erro("CPF ou senha inválidos")
    }

    fun loginEstab(cnpj: String, senha: String) = viewModelScope.launch {
        _state.value = AuthState.Loading
        val senhaHash = SecurityUtils.hashPassword(senha)
        val e = repo.loginEstabelecimento(cnpj.trim(), senhaHash)
        _state.value = if (e != null) {
            SessionManager.loginEstabelecimento(e.id) // ✅ CHAMA FUNÇÃO CORRETA
            AuthState.SucessoEstab(e)
        } else AuthState.Erro("CNPJ ou senha inválidos")
    }

    // === Cadastros com ajuda de CEP/CNPJ ===
    fun cadastrarUsuario(cpf: String, nome: String, cep: String, senha: String) = viewModelScope.launch {
        _state.value = AuthState.Loading
        try {
            println("DEBUG: Buscando CEP: $cep")
            val end = repo.buscarEnderecoPorCep(cep.trim())
            println("DEBUG: CEP retornado: ${end.cep}")
            println("DEBUG: Logradouro: ${end.logradouro}")
            println("DEBUG: Bairro: ${end.bairro}")
            println("DEBUG: Cidade: ${end.localidade}")
            println("DEBUG: UF: ${end.uf}")

            // ✅ VERIFICAR SE O CEP É VÁLIDO
            if (end.erro == true || end.cep == null) {
                _state.value = AuthState.Erro("CEP não encontrado")
                return@launch
            }

            val endereco = listOfNotNull(
                end.logradouro,
                end.bairro,
                end.localidade,
                end.uf
            ).joinToString(", ")

            println("DEBUG: Endereço montado: $endereco")

            repo.cadastrarUsuario(Usuario(
                cpf = cpf.trim(),
                nome = nome,
                endereco = endereco,
                senha = SecurityUtils.hashPassword(senha)
            ))
            _state.value = AuthState.Idle
        } catch (e: Exception) {
            println("DEBUG: ERRO no cadastro: ${e.message}")
            e.printStackTrace()
            _state.value = AuthState.Erro("Erro ao processar CEP: ${e.message}")
        }
    }

    fun cadastrarEstab(cnpj: String, senha: String) = viewModelScope.launch {
        _state.value = AuthState.Loading
        try {
            val dados = repo.buscarCnpj(cnpj.trim())

            // Verificar se o CNPJ está ativo
            if (dados.situacao != "ATIVA") {
                _state.value = AuthState.Erro("CNPJ não está ativo na Receita Federal")
                return@launch
            }

            val endereco = listOfNotNull(
                dados.logradouro,
                dados.numero,
                dados.bairro,
                dados.municipio,
                dados.uf
            ).joinToString(", ")

            val razaoSocial = dados.nome ?: dados.fantasia ?: "Razão Social não informada"

            repo.cadastrarEstabelecimento(Estabelecimento(
                cnpj = cnpj.trim(),
                razaoSocial = razaoSocial,
                endereco = endereco.ifEmpty { "Endereço não encontrado" },
                senha = SecurityUtils.hashPassword(senha) // ✅ AGORA FUNCIONA
            ))
            _state.value = AuthState.Idle
        } catch (e: Exception) {
            _state.value = AuthState.Erro("CNPJ inválido ou serviço indisponível: ${e.message}")
        }
    }
}