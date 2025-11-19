package com.example.projeto_moto_livre.dao

import androidx.room.*
import com.example.projeto_moto_livre.data.Emprestimo

@Dao
interface EmprestimoDao {
    @Insert
    suspend fun inserir(emprestimo: Emprestimo)

    @Update
    suspend fun atualizar(emprestimo: Emprestimo)

    @Query("SELECT * FROM emprestimo WHERE usuarioId = :usuarioId AND status = 'ATIVO'")
    suspend fun buscarEmprestimoAtivoPorUsuario(usuarioId: Int): Emprestimo?

    @Query("SELECT * FROM emprestimo WHERE motoId = :motoId AND status = 'ATIVO'")
    suspend fun buscarEmprestimoAtivoPorMoto(motoId: Int): Emprestimo?

    @Query("UPDATE emprestimo SET status = 'FINALIZADO', dataDevolucao = :dataDevolucao WHERE id = :id")
    suspend fun finalizarEmprestimo(id: Int, dataDevolucao: Long = System.currentTimeMillis())
}