package com.example.lab10

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit

class QuizActivity : AppCompatActivity() {

    private lateinit var cityTitle: TextView
    private lateinit var questionText: TextView
    private lateinit var imagePlaceholder: TextView
    private lateinit var webView: WebView
    private lateinit var btnA: Button
    private lateinit var btnB: Button
    private lateinit var btnC: Button
    private lateinit var btnD: Button

    private var cityName: String? = null
    private var cityCountry: String? = null
    private var correctAnswer: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        cityName = intent.getStringExtra("CITY_NAME")
        cityCountry = intent.getStringExtra("CITY_COUNTRY")

        initViews()
        setupQuiz()
    }

    private fun initViews() {
        cityTitle = findViewById(R.id.cityTitle)
        questionText = findViewById(R.id.questionText)
        imagePlaceholder = findViewById(R.id.imagePlaceholder)
        webView = findViewById(R.id.webView)
        btnA = findViewById(R.id.btnA)
        btnB = findViewById(R.id.btnB)
        btnC = findViewById(R.id.btnC)
        btnD = findViewById(R.id.btnD)
    }

    private fun setupQuiz() {
        cityTitle.text = cityName ?: "Город"

        // Настройка вопросов для каждого города
        when (cityName) {
            "Москва" -> {
                questionText.text = "Какая река протекает через Москву?"
                imagePlaceholder.text = "🏛️ МОСКВА"
                btnA.text = "Нева"
                btnB.text = "Москва-река"
                btnC.text = "Волга"
                btnD.text = "Днепр"
                correctAnswer = "Москва-река"
            }
            "Париж" -> {
                questionText.text = "Какая известная башня находится в Париже?"
                imagePlaceholder.text = "🗼 ПАРИЖ"
                btnA.text = "Пизанская башня"
                btnB.text = "Эйфелева башня"
                btnC.text = "Останкинская башня"
                btnD.text = "Си-Эн Тауэр"
                correctAnswer = "Эйфелева башня"
            }
            "Рио-де-Жанейро" -> {
                questionText.text = "Какая знаменитая статуя находится в Рио?"
                imagePlaceholder.text = "🏖️ РИО"
                btnA.text = "Статуя Свободы"
                btnB.text = "Христос-Искупитель"
                btnC.text = "Родина-мать"
                btnD.text = "Давид"
                correctAnswer = "Христос-Искупитель"
            }
            "Лондон" -> {
                questionText.text = "Какая река протекает через Лондон?"
                imagePlaceholder.text = "🇬🇧 ЛОНДОН"
                btnA.text = "Сена"
                btnB.text = "Темза"
                btnC.text = "Дунай"
                btnD.text = "Рейн"
                correctAnswer = "Темза"
            }
            "Токио" -> {
                questionText.text = "Какая гора является символом Японии?"
                imagePlaceholder.text = "🗻 ТОКИО"
                btnA.text = "Фудзияма"
                btnB.text = "Эверест"
                btnC.text = "Килиманджаро"
                btnD.text = "Монблан"
                correctAnswer = "Фудзияма"
            }
        }
    }

    fun onAnswerClick(view: View) {
        val button = view as Button
        val answer = button.text.toString()

        // Блокируем кнопки после ответа
        disableButtons()

        if (answer == correctAnswer) {
            // Правильный ответ
            button.setBackgroundColor(Color.GREEN)
            showCorrectDialog()
            saveAnsweredCity()
        } else {
            // Неправильный ответ
            button.setBackgroundColor(Color.RED)

            // Находим правильную кнопку и подсвечиваем её зеленым
            when (correctAnswer) {
                btnA.text.toString() -> btnA.setBackgroundColor(Color.GREEN)
                btnB.text.toString() -> btnB.setBackgroundColor(Color.GREEN)
                btnC.text.toString() -> btnC.setBackgroundColor(Color.GREEN)
                btnD.text.toString() -> btnD.setBackgroundColor(Color.GREEN)
            }

            showWrongDialog()
        }
    }

    private fun disableButtons() {
        btnA.isEnabled = false
        btnB.isEnabled = false
        btnC.isEnabled = false
        btnD.isEnabled = false
    }

    private fun showCorrectDialog() {
        AlertDialog.Builder(this)
            .setTitle("Правильно!")
            .setMessage("Отличный ответ! Хотите узнать больше об этом городе?")
            .setPositiveButton("Узнать больше") { _, _ ->
                showWebView()
            }
            .setNegativeButton("На карту") { _, _ ->
                finish()
            }
            .show()
    }

    private fun showWrongDialog() {
        AlertDialog.Builder(this)
            .setTitle("Неправильно")
            .setMessage("Правильный ответ: $correctAnswer. Попробуйте другой город!")
            .setPositiveButton("Понятно") { _, _ ->
                finish()
            }
            .show()
    }

    private fun showWebView() {
        // Скрываем основное содержимое и показываем WebView
        cityTitle.visibility = View.GONE
        questionText.visibility = View.GONE
        imagePlaceholder.visibility = View.GONE
        btnA.visibility = View.GONE
        btnB.visibility = View.GONE
        btnC.visibility = View.GONE
        btnD.visibility = View.GONE
        webView.visibility = View.VISIBLE

        // Загружаем страницу с информацией о городе
        webView.webViewClient = WebViewClient()
        webView.settings.javaScriptEnabled = true

        val url = when (cityName) {
            "Москва" -> "https://ru.wikipedia.org/wiki/Москва"
            "Париж" -> "https://ru.wikipedia.org/wiki/Париж"
            "Рио-де-Жанейро" -> "https://ru.wikipedia.org/wiki/Рио-де-Жанейро"
            "Лондон" -> "https://ru.wikipedia.org/wiki/Лондон"
            "Токио" -> "https://ru.wikipedia.org/wiki/Токио"
            else -> "https://www.google.com"
        }
        webView.loadUrl(url)
    }

    private fun saveAnsweredCity() {
        val sharedPref = getSharedPreferences("QuizPrefs", MODE_PRIVATE)
        val answeredCities = sharedPref.getStringSet("answered_cities", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        cityName?.let { answeredCities.add(it) }
        sharedPref.edit {
            putStringSet("answered_cities", answeredCities)
        }
    }
}