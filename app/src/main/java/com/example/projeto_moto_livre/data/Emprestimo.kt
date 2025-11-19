package com.example.projeto_moto_livre.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "emprestimo")
data class Emprestimo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val motoId: Int,
    val usuarioId: Int,
    val estabelecimentoId: Int,
    val dataEmprestimo: Long = System.currentTimeMillis(),
    val dataDevolucao: Long? = null,
    val valorTotal: Double = 0.0,
    val status: String = "ATIVO" // ATIVO, FINALIZADO
)