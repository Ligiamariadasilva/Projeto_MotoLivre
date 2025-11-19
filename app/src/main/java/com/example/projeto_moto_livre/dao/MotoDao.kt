package com.example.projeto_moto_livre.dao

import androidx.room.*
import com.example.projeto_moto_livre.data.Moto

@Dao
interface MotoDao {
    @Insert
    suspend fun inserir(moto: Moto)

    @Update
    suspend fun atualizar(moto: Moto)

    @Query("DELETE FROM moto WHERE id = :id")
    suspend fun deletar(id: Int)

    @Query("SELECT * FROM moto")
    suspend fun listarTodos(): List<Moto>

    @Query("SELECT * FROM moto WHERE estilo = :estilo")
    suspend fun listarPorEstilo(estilo: String): List<Moto>

    // ✅ NOVAS QUERIES PARA EMPRÉSTIMO
    @Query("SELECT * FROM moto WHERE disponivel = 1")
    suspend fun listarDisponiveis(): List<Moto>

    @Query("UPDATE moto SET disponivel = :disponivel, usuarioLocatarioId = :usuarioId WHERE id = :motoId")
    suspend fun atualizarDisponibilidade(motoId: Int, disponivel: Boolean, usuarioId: Int? = null)

    @Query("SELECT * FROM moto WHERE usuarioLocatarioId = :usuarioId")
    suspend fun listarEmprestadasPorUsuario(usuarioId: Int): List<Moto>
}
