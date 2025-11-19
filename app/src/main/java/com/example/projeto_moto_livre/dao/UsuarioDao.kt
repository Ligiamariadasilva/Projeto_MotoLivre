package com.example.projeto_moto_livre.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.projeto_moto_livre.data.Usuario

@Dao
interface UsuarioDao {
    @Insert suspend fun inserir(usuario: Usuario)
    @Update suspend fun atualizar(usuario: Usuario)

    @Query("SELECT * FROM usuario WHERE id = :id LIMIT 1")
    suspend fun porId(id: Int): Usuario?

    @Query("SELECT * FROM usuario WHERE cpf = :cpf LIMIT 1")
    suspend fun porCpf(cpf: String): Usuario?

    @Query("SELECT * FROM usuario WHERE cpf = :cpf AND senha = :senha LIMIT 1")
    suspend fun login(cpf: String, senha: String): Usuario?
}
