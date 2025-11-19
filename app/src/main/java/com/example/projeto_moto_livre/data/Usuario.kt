package com.example.projeto_moto_livre.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuario")
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cpf: String,
    val nome: String,
    val endereco: String,
    val senha: String
)
