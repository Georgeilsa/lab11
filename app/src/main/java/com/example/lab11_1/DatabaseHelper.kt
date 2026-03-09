package com.example.lab11_1

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "russian_football.db", null, 1) {

    private val dbPath: String = context.applicationInfo.dataDir + "/databases/"
    private val dbName = "russian_football.db"
    private val context: Context

    init {
        this.context = context
    }

    fun copyDatabaseFromAssets(): Boolean {
        return try {
            // Создаем папку databases если её нет
            val dir = File(dbPath)
            if (!dir.exists()) {
                dir.mkdirs()
            }

            // Копируем файл из assets
            val inputStream = context.assets.open(dbName)
            val outputStream = FileOutputStream(dbPath + dbName)

            val buffer = ByteArray(1024)
            var length: Int
            while (inputStream.read(buffer).also { length = it } > 0) {
                outputStream.write(buffer, 0, length)
            }

            outputStream.flush()
            outputStream.close()
            inputStream.close()

            true // Копирование успешно
        } catch (e: IOException) {
            e.printStackTrace()
            false // Ошибка копирования
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Не нужно, так как копируем готовую БД
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // При обновлении просто копируем новую базу
        copyDatabaseFromAssets()
    }

    fun getAllTeams(): ArrayList<Team> {
        val teams = ArrayList<Team>()
        var db: SQLiteDatabase? = null
        var cursor: android.database.Cursor? = null

        try {
            db = this.readableDatabase
            cursor = db.rawQuery("SELECT * FROM sport_team ORDER BY budget DESC", null)

            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                    val name = cursor.getString(cursor.getColumnIndexOrThrow("team_name"))
                    val budget = cursor.getLong(cursor.getColumnIndexOrThrow("budget"))

                    teams.add(Team(id, name, budget))
                } while (cursor.moveToNext())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            cursor?.close()
            db?.close()
        }

        return teams
    }

    data class Team(
        val id: Int,
        val name: String,
        val budget: Long
    ) {
        fun getFormattedBudget(): String {
            return when {
                budget > 1_000_000_000 -> String.format("%.2f млрд ₽", budget / 1_000_000_000.0)
                budget > 1_000_000 -> String.format("%.2f млн ₽", budget / 1_000_000.0)
                budget > 0 -> "%,d ₽".format(budget).replace(",", " ")
                else -> "Бюджет не указан"
            }
        }
    }
}