package com.example.lab11_1

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var loadButton: Button
    private lateinit var emptyTextView: TextView
    private lateinit var dbHelper: DatabaseHelper
    private var isDataLoaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Инициализируем view
        listView = findViewById(R.id.listView)
        loadButton = findViewById(R.id.loadButton)
        emptyTextView = findViewById(R.id.emptyTextView)

        // Создаем помощник базы данных
        dbHelper = DatabaseHelper(this)

        // Устанавливаем обработчик нажатия на кнопку
        loadButton.setOnClickListener {
            loadData()
        }

        // Проверяем, были ли данные загружены ранее
        if (savedInstanceState != null) {
            isDataLoaded = savedInstanceState.getBoolean("isDataLoaded", false)
            if (isDataLoaded) {
                loadData()
            }
        }
    }

    private fun loadData() {
        loadButton.isEnabled = false
        loadButton.text = "Загрузка..."

        try {
            val copySuccess = dbHelper.copyDatabaseFromAssets()

            if (copySuccess) {
                val teams = dbHelper.getAllTeams()

                if (teams.isNotEmpty()) {
                    val displayList = teams.mapIndexed { index, team ->
                        "${index + 1}. ${team.name} — ${team.getFormattedBudget()}"
                    }

                    // СОЗДАЕМ АДАПТЕР С КАСТОМНЫМ ФОРМАТИРОВАНИЕМ
                    val adapter = object : ArrayAdapter<String>(
                        this,
                        android.R.layout.simple_list_item_1,
                        displayList
                    ) {
                        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                            // Получаем стандартное view
                            val view = super.getView(position, convertView, parent)

                            // Находим TextView внутри view и делаем текст черным
                            if (view is TextView) {
                                view.setTextColor(Color.BLACK)
                                view.textSize = 16f
                            }

                            return view
                        }
                    }

                    listView.adapter = adapter
                    listView.visibility = View.VISIBLE
                    emptyTextView.visibility = View.GONE

                    Toast.makeText(
                        this,
                        "Загружено ${teams.size} команд",
                        Toast.LENGTH_SHORT
                    ).show()

                    isDataLoaded = true
                } else {
                    showEmptyState("В базе данных нет команд")
                }
            } else {
                showEmptyState("Ошибка копирования базы данных")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            showEmptyState("Ошибка: ${e.message}")
        } finally {
            loadButton.isEnabled = true
            loadButton.text = "Загрузить команды"
        }
    }

    private fun showEmptyState(message: String) {
        listView.visibility = View.GONE
        emptyTextView.visibility = View.VISIBLE
        emptyTextView.text = message
        isDataLoaded = false
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("isDataLoaded", isDataLoaded)
    }

    override fun onDestroy() {
        try {
            dbHelper.close()
        } catch (e: Exception) {
            // Игнорируем
        }
        super.onDestroy()
    }
}