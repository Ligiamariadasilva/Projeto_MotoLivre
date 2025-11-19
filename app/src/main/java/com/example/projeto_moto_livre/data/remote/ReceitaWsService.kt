// data/remote/ReceitaWsService.kt
package com.example.projeto_moto_livre.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

interface ReceitaWsService {
    @GET("{cnpj}")
    suspend fun buscarCnpj(@Path("cnpj") cnpj: String): ReceitaWsDTO
}