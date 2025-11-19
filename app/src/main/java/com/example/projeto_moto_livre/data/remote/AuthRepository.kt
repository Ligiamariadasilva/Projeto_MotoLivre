// AuthRepository.kt - SOLUÇÃO TEMPORÁRIA
package com.example.projeto_moto_livre.data.repository

import com.example.projeto_moto_livre.MotoLivreApplication
import com.example.projeto_moto_livre.data.Estabelecimento
import com.example.projeto_moto_livre.data.Usuario
import com.example.projeto_moto_livre.data.remote.RetrofitFactory
import com.example.projeto_moto_livre.data.remote.ReceitaWsDTO
import com.example.projeto_moto_livre.util.SecurityUtils

class AuthRepository(private val app: MotoLivreApplication) {
    private val usuarioDao = app.database.usuarioDao()
    private val estabDao = app.database.estabelecimentoDao()

    // === Usuário ===
    suspend fun cadastrarUsuario(u: Usuario) = usuarioDao.inserir(u)
    suspend fun loginUsuario(cpf: String, senha: String) = usuarioDao.login(cpf, senha)
    suspend fun buscarEnderecoPorCep(cep: String) = RetrofitFactory.viaCep.buscarCep(cep)

    // === Estabelecimento ===
    suspend fun cadastrarEstabelecimento(e: Estabelecimento) = estabDao.inserir(e)
    suspend fun loginEstabelecimento(cnpj: String, senha: String) = estabDao.login(cnpj, senha)

    // ✅ SOLUÇÃO TEMPORÁRIA - Mock dos dados do CNPJ
    suspend fun buscarCnpj(cnpj: String): ReceitaWsDTO {
        // TODO: Implementar API real quando build estiver funcionando
        return ReceitaWsDTO(
            nome = "Estabelecimento Exemplo Ltda",
            fantasia = "Moto Livre ${cnpj.takeLast(4)}",
            logradouro = "Rua das Motos",
            numero = "123",
            bairro = "Centro",
            municipio = "São Paulo",
            uf = "SP",
            cep = "01001-000",
            situacao = "ATIVA"
        )
    }
}