package com.example.projeto_moto_livre.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projeto_moto_livre.MotoLivreApplication
import com.example.projeto_moto_livre.data.Emprestimo
import com.example.projeto_moto_livre.data.Moto
import com.example.projeto_moto_livre.util.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MotoViewModel(application: MotoLivreApplication) : ViewModel() {

    private val motoDao = application.database.motoDao()
    private val emprestimoDao = application.database.emprestimoDao()

    // Fluxo de dados observável
    private val _motoList = MutableStateFlow<List<Moto>>(emptyList())
    val motoList: StateFlow<List<Moto>> = _motoList

    init {
        listarMotos()
    }

    // Construtor alternativo (permite instanciar sem passar a aplicação diretamente)
    @Suppress("unused")
    constructor() : this(MotoLivreApplication.instance)

    // === Ações CRUD ===

    fun listarMotos() {
        viewModelScope.launch {
            _motoList.value = motoDao.listarTodos()
        }
    }

    fun inserirMoto(moto: Moto) {
        viewModelScope.launch {
            // ✅ USA O ID DO ESTABELECIMENTO LOGADO
            val motoComIdCorreto = moto.copy(
                estabelecimentoId = SessionManager.estabelecimentoLogadoId
            )
            motoDao.inserir(motoComIdCorreto)
            listarMotos()
        }
    }

    fun atualizarMoto(moto: Moto) {
        viewModelScope.launch {
            motoDao.atualizar(moto)
            listarMotos()
        }
    }

    fun deletarMoto(id: Int) {
        viewModelScope.launch {
            motoDao.deletar(id)
            listarMotos()
        }
    }

    fun emprestarMoto(motoId: Int, usuarioId: Int, estabelecimentoId: Int) {
        viewModelScope.launch {
            try {
                // Criar registro de empréstimo
                val emprestimo = Emprestimo(
                    motoId = motoId,
                    usuarioId = usuarioId,
                    estabelecimentoId = estabelecimentoId
                )
                emprestimoDao.inserir(emprestimo)

                // Atualizar status da moto
                motoDao.atualizarDisponibilidade(motoId, false, usuarioId)

                listarMotos()
                println("DEBUG: Moto $motoId emprestada para usuário $usuarioId")
            } catch (e: Exception) {
                println("DEBUG: Erro ao emprestar moto: ${e.message}")
            }
        }
    }

    fun devolverMoto(motoId: Int, emprestimoId: Int) {
        viewModelScope.launch {
            try {
                // Finalizar empréstimo
                emprestimoDao.finalizarEmprestimo(emprestimoId)

                // Atualizar status da moto
                motoDao.atualizarDisponibilidade(motoId, true, null)

                listarMotos()
                println("DEBUG: Moto $motoId devolvida")
            } catch (e: Exception) {
                println("DEBUG: Erro ao devolver moto: ${e.message}")
            }
        }
    }

    // NO MotoViewModel.kt - ADICIONA ESTA FUNÇÃO:
    fun getEmprestimoAtivo(): Emprestimo? {
        return if (SessionManager.isUsuarioLogado) {
            runBlocking {
                verificarEmprestimoAtivo(SessionManager.usuarioLogadoId)
            }
        } else {
            null
        }
    }

    suspend fun verificarEmprestimoAtivo(usuarioId: Int): Emprestimo? {
        return emprestimoDao.buscarEmprestimoAtivoPorUsuario(usuarioId)
    }
}
