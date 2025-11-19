package com.example.projeto_moto_livre

import android.app.Application
import androidx.room.Room
import com.example.projeto_moto_livre.data.database.AppDatabase

class MotoLivreApplication : Application() {

    // Instância do banco
    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Criação do banco local usando Room
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "moto_livre_db"
        )
            .allowMainThreadQueries() // ✅ PERMITE QUERIES NA MAIN THREAD
            .fallbackToDestructiveMigration() // ✅ ✅ ✅ **SOLUÇÃO DO PROBLEMA!**
            .build()
    }

    companion object {
        lateinit var instance: MotoLivreApplication
            private set
    }
}
