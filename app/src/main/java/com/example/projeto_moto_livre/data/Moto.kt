package com.example.projeto_moto_livre.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "moto")
data class Moto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val modelo: String,
    val marca: String,
    val estilo: String,
    val ano: Int,
    val valorDiaria: Double,
    val disponivel: Boolean = true, // ✅ STATUS DE DISPONIBILIDADE
    val imagemUrl: String? = null,
    val estabelecimentoId: Int,
    val usuarioLocatarioId: Int? = null // ✅ ID DO USUÁRIO QUE ESTÁ COM A MOTO
)