package com.example.projeto_moto_livre.util

object CpfCnpjUtils {

    fun isCpfValido(cpf: String): Boolean {
        val numeros = cpf.filter { it.isDigit() }
        if (numeros.length != 11) return false
        if (numeros.all { it == numeros[0] }) return false

        val digitos = numeros.map { it.toString().toInt() }

        val soma1 = (0..8).sumOf { (10 - it) * digitos[it] }
        val resto1 = soma1 % 11
        val dv1 = if (resto1 < 2) 0 else 11 - resto1
        if (digitos[9] != dv1) return false

        val soma2 = (0..9).sumOf { (11 - it) * digitos[it] }
        val resto2 = soma2 % 11
        val dv2 = if (resto2 < 2) 0 else 11 - resto2

        return digitos[10] == dv2
    }

    fun isCnpjValido(cnpj: String): Boolean {
        val numeros = cnpj.filter { it.isDigit() }
        if (numeros.length != 14) return false
        if (numeros.all { it == numeros[0] }) return false

        val digitos = numeros.map { it.toString().toInt() }

        val pesos1 = intArrayOf(5,4,3,2,9,8,7,6,5,4,3,2)
        val soma1 = (0..11).sumOf { digitos[it] * pesos1[it] }
        val resto1 = soma1 % 11
        val dv1 = if (resto1 < 2) 0 else 11 - resto1
        if (digitos[12] != dv1) return false

        val pesos2 = intArrayOf(6,5,4,3,2,9,8,7,6,5,4,3,2)
        val soma2 = (0..12).sumOf { digitos[it] * pesos2[it] }
        val resto2 = soma2 % 11
        val dv2 = if (resto2 < 2) 0 else 11 - resto2

        return digitos[13] == dv2
    }
}
