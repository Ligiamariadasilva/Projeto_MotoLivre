package com.example.projeto_moto_livre.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "estabelecimento")
data class Estabelecimento(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cnpj: String,
    val razaoSocial: String,
    val endereco: String,
    val senha: String
)
