package com.example.mangosenseai.models

import java.util.Date

enum class Ripeness(val label: String, val color: Long) {
    Unripe("Unripe", 0xFF4CAF50),
    PartiallyRipe("Partially Ripe", 0xFF8BC34A),
    Ripe("Ripe", 0xFFFF9800),
    Overripe("Overripe", 0xFFF44336);

    companion object {
        fun fromLabel(label: String) = entries.find { it.label == label } ?: Unripe
    }
}

enum class Grade(val label: String, val color: Long) {
    GradeA("Grade A", 0xFF2E7D32),
    GradeB("Grade B", 0xFF388E3C),
    GradeC("Grade C", 0xFFF57C00),
    Reject("Reject", 0xFFC62828);

    companion object {
        fun fromLabel(label: String) = entries.find { it.label == label } ?: GradeA
    }
}

enum class Size(val label: String, val color: Long) {
    Small("Small", 0xFF81C784),
    Medium("Medium", 0xFF4CAF50),
    Large("Large", 0xFFFF9800),
    ExtraLarge("Extra Large", 0xFFE65100);

    companion object {
        fun fromLabel(label: String) = entries.find { it.label == label } ?: Medium
    }
}

data class MangoRecord(
    val id: String,
    val image: String,
    val ripeness: Ripeness,
    val grade: Grade,
    val size: Size,
    val variety: String,
    val lengthCm: String,
    val widthCm: String,
    val confidence: Float,
    val width: String,
    val height: String,
    val area: String,
    val diameter: String,
    val predictionTime: String,
    val apiTime: String,
    val modelVersion: String,
    val timestamp: Date
)

object SampleData {
    val MANGO_IMAGES = listOf(
        "https://images.unsplash.com/photo-1601493700631-2b16ec4b4716?w=400&h=400&fit=crop&auto=format",
        "https://images.unsplash.com/photo-1553279768-865429fa0078?w=400&h=400&fit=crop&auto=format",
        "https://images.unsplash.com/photo-1591073113125-e46713c829ed?w=400&h=400&fit=crop&auto=format",
        "https://images.unsplash.com/photo-1546548970-71785318a17b?w=400&h=400&fit=crop&auto=format",
        "https://images.unsplash.com/photo-1528825871115-3581a5387919?w=400&h=400&fit=crop&auto=format",
        "https://images.unsplash.com/photo-1609171571827-77e20de1ab5f?w=400&h=400&fit=crop&auto=format"
    )

    val records = listOf(
        MangoRecord(
            id = "1", image = MANGO_IMAGES[0], ripeness = Ripeness.Ripe, grade = Grade.GradeA, size = Size.Large,
            variety = "Carabao", lengthCm = "12.5", widthCm = "8.2",
            confidence = 96.42f, width = "9.2 cm", height = "8.7 cm", area = "63.4 cm²", diameter = "8.95 cm",
            predictionTime = "1.23s", apiTime = "0.87s", modelVersion = "v2.4.1",
            timestamp = Date(System.currentTimeMillis() - 1000 * 60 * 15)
        ),
        MangoRecord(
            id = "2", image = MANGO_IMAGES[1], ripeness = Ripeness.PartiallyRipe, grade = Grade.GradeB, size = Size.Medium,
            variety = "Carabao", lengthCm = "10.8", widthCm = "7.5",
            confidence = 88.15f, width = "8.1 cm", height = "7.5 cm", area = "48.2 cm²", diameter = "7.8 cm",
            predictionTime = "1.05s", apiTime = "0.72s", modelVersion = "v2.4.1",
            timestamp = Date(System.currentTimeMillis() - 1000 * 60 * 60 * 2)
        ),
        MangoRecord(
            id = "3", image = MANGO_IMAGES[2], ripeness = Ripeness.Ripe, grade = Grade.GradeA, size = Size.ExtraLarge,
            variety = "Indian", lengthCm = "14.2", widthCm = "9.5",
            confidence = 94.78f, width = "11.3 cm", height = "10.6 cm", area = "94.8 cm²", diameter = "10.95 cm",
            predictionTime = "1.31s", apiTime = "0.91s", modelVersion = "v2.4.1",
            timestamp = Date(System.currentTimeMillis() - 1000 * 60 * 60 * 5)
        )
    )
}
