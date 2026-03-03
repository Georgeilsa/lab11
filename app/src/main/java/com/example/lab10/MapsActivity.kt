package com.example.lab10

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.MapObjectTapListener
import com.yandex.mapkit.mapview.MapView

class MapsActivity : AppCompatActivity() {

    private lateinit var mapView: MapView

    // Список городов с координатами
    private val cities = listOf(
        CityData("Москва", 55.7558, 37.6173, "Россия"),
        CityData("Париж", 48.8566, 2.3522, "Франция"),
        CityData("Рио-де-Жанейро", -22.9068, -43.1729, "Бразилия"),
        CityData("Лондон", 51.5074, -0.1278, "Великобритания"),
        CityData("Токио", 35.6895, 139.6917, "Япония")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MapKitFactory.initialize(this)
        setContentView(R.layout.activity_main)

        mapView = findViewById(R.id.mapView)
        setupMap()
    }

    private fun setupMap() {
        val map = mapView.map

        // Центрируем карту на Европе
        map.move(
            CameraPosition(
                Point(48.8566, 2.3522),
                3.0f, 0.0f, 0.0f
            )
        )

        // Добавляем маркеры для всех городов
        addMarkers()
    }

    private fun addMarkers() {
        val mapObjects = mapView.map.mapObjects
        val answeredCities = getAnsweredCities()

        for (city in cities) {
            val point = Point(city.lat, city.lng)
            val placemark = mapObjects.addPlacemark(point)

            // ИСПРАВЛЕНИЕ: убрали использование Color, так как Яндекс Карты не используют android.graphics.Color для маркеров
            // В Яндекс Картах цвет маркера задается иначе, но для простоты просто добавляем маркер без цвета

            placemark.userData = city
            placemark.addTapListener(placemarkTapListener)
        }
    }

    // Обработчик нажатия на маркер
    private val placemarkTapListener = MapObjectTapListener { mapObject, _ ->
        val cityData = mapObject.userData as? CityData
        if (cityData != null) {
            val answeredCities = getAnsweredCities()

            if (answeredCities.contains(cityData.name)) {
                Toast.makeText(this, "Город ${cityData.name} уже изучен!", Toast.LENGTH_SHORT).show()
            } else {
                // Переход к викторине
                val intent = Intent(this, QuizActivity::class.java)
                intent.putExtra("CITY_NAME", cityData.name)
                intent.putExtra("CITY_COUNTRY", cityData.country)
                startActivity(intent)
            }
            return@MapObjectTapListener true
        }
        false
    }

    private fun getAnsweredCities(): Set<String> {
        val sharedPref = getSharedPreferences("QuizPrefs", MODE_PRIVATE)
        return sharedPref.getStringSet("answered_cities", mutableSetOf()) ?: mutableSetOf()
    }

    override fun onResume() {
        super.onResume()
        // Обновляем маркеры при возвращении на карту
        mapView.map.mapObjects.clear()
        addMarkers()
    }

    override fun onStart() {
        super.onStart()
        MapKitFactory.getInstance().onStart()
        mapView.onStart()
    }

    override fun onStop() {
        mapView.onStop()
        MapKitFactory.getInstance().onStop()
        super.onStop()
    }

    data class CityData(val name: String, val lat: Double, val lng: Double, val country: String)
}