package com.example.projeto_moto_livre.data.remote

data class ViaCepDTO(
    val cep: String?,
    val logradouro: String?,
    val bairro: String?,
    val localidade: String?,
    val uf: String?,
    val erro: Boolean? = false
)