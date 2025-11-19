package com.example.projeto_moto_livre.util

object SessionManager {
    var estabelecimentoLogadoId: Int = 0
    var usuarioLogadoId: Int = 0
    var isEstabelecimentoLogado: Boolean = false
    var isUsuarioLogado: Boolean = false

    fun logout() {
        estabelecimentoLogadoId = 0
        usuarioLogadoId = 0
        isEstabelecimentoLogado = false
        isUsuarioLogado = false
    }

    fun loginEstabelecimento(id: Int) {
        estabelecimentoLogadoId = id
        isEstabelecimentoLogado = true
        isUsuarioLogado = false
        println("DEBUG: Estabelecimento logado - ID: $id")
    }

    fun loginUsuario(id: Int) {
        usuarioLogadoId = id
        isUsuarioLogado = true
        isEstabelecimentoLogado = false
        println("DEBUG: Usuário logado - ID: $id")
    }

    // ✅ NOVAS FUNÇÕES PARA VERIFICAR PERMISSÕES
    fun podeGerenciarMotos(): Boolean {
        return isEstabelecimentoLogado
    }

    fun podeApenasVisualizar(): Boolean {
        return isUsuarioLogado
    }
}