// data/remote/ReceitaWsDTO.kt
package com.example.projeto_moto_livre.data.remote

data class ReceitaWsDTO(
    val nome: String?,
    val fantasia: String?,
    val logradouro: String?,
    val numero: String?,
    val bairro: String?,
    val municipio: String?,
    val uf: String?,
    val cep: String?,
    val situacao: String?
)