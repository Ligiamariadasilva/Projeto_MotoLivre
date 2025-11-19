package com.example.projeto_moto_livre.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.projeto_moto_livre.data.Estabelecimento

@Dao
interface EstabelecimentoDao {
    @Insert suspend fun inserir(estabelecimento: Estabelecimento)
    @Update suspend fun atualizar(estabelecimento: Estabelecimento)

    @Query("SELECT * FROM estabelecimento WHERE id = :id LIMIT 1")
    suspend fun porId(id: Int): Estabelecimento?

    @Query("SELECT * FROM estabelecimento WHERE cnpj = :cnpj LIMIT 1")
    suspend fun porCnpj(cnpj: String): Estabelecimento?

    @Query("SELECT * FROM estabelecimento WHERE cnpj = :cnpj AND senha = :senha LIMIT 1")
    suspend fun login(cnpj: String, senha: String): Estabelecimento?
}
