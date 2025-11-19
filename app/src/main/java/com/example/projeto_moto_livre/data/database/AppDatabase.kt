package com.example.projeto_moto_livre.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.projeto_moto_livre.data.Moto
import com.example.projeto_moto_livre.data.Usuario
import com.example.projeto_moto_livre.data.Estabelecimento
import com.example.projeto_moto_livre.dao.MotoDao
import com.example.projeto_moto_livre.dao.UsuarioDao
import com.example.projeto_moto_livre.dao.EstabelecimentoDao
import com.example.projeto_moto_livre.data.Emprestimo
import com.example.projeto_moto_livre.dao.EmprestimoDao

@Database(
    entities = [Moto::class, Usuario::class, Estabelecimento::class, Emprestimo::class], // ✅ ADD EMPRESTIMO
    version = 2, // ✅ AUMENTAR VERSÃO
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun motoDao(): MotoDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun estabelecimentoDao(): EstabelecimentoDao
    abstract fun emprestimoDao(): EmprestimoDao // ✅ NOVO DAO
}
