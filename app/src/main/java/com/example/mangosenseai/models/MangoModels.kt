package com.example.mangosenseai.models

import java.util.Date

enum class Ripeness(val label: String, val color: Long) {
    Unripe("Unripe", 0xFF4CAF50),
    PartiallyRipe("Partially Ripe", 0xFF8BC34A),
    Ripe("Ripe", 0xFFFF9800),
    Overripe("Overripe", 0xFFF44336);

    companion object {
        fun fromLabel(label: String): Ripeness {
            val clean = label.trim().lowercase()
            return when {
                clean.contains("partially") -> PartiallyRipe
                clean.contains("overripe") -> Overripe
                clean.contains("unripe") -> Unripe
                clean.contains("ripe") -> Ripe
                else -> entries.find { it.label.equals(label, ignoreCase = true) } ?: Ripe
            }
        }
    }
}

enum class Grade(val label: String, val color: Long) {
    ExtraClass("Extra Class", 0xFF2E7D32),
    ClassI("Class I", 0xFF388E3C),
    ClassII("Class II", 0xFFF57C00),
    Reject("Reject", 0xFFC62828);

    companion object {
        fun fromLabel(label: String): Grade {
            val clean = label.trim().lowercase()
            return when {
                clean.contains("extra") || clean == "grade a" || clean == "gradea" -> ExtraClass
                clean.contains("class ii") || clean.contains("class 2") || clean == "grade c" || clean == "gradec" -> ClassII
                clean.contains("class i") || clean.contains("class 1") || clean == "grade b" || clean == "gradeb" -> ClassI
                clean.contains("reject") -> Reject
                else -> entries.find { it.label.equals(label, ignoreCase = true) } ?: ExtraClass
            }
        }
    }
}

enum class Size(val label: String, val color: Long) {
    Small("Small", 0xFF81C784),
    Medium("Medium", 0xFF4CAF50),
    Large("Large", 0xFFFF9800);

    companion object {
        fun fromLabel(label: String): Size {
            val clean = label.trim().lowercase()
            return when {
                clean.contains("small") -> Small
                clean.contains("large") -> Large
                clean.contains("medium") -> Medium
                else -> entries.find { it.label.equals(label, ignoreCase = true) } ?: Medium
            }
        }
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
    val varietyConfidence: Float = 0f,
    val ripenessConfidence: Float = 0f,
    val gradeConfidence: Float = 0f,
    val sizeConfidence: Float = 0f,
    val width: String = "",
    val height: String = "",
    val area: String = "",
    val diameter: String = "",
    val predictionTime: String = "",
    val apiTime: String = "",
    val modelVersion: String = "",
    val timestamp: Date = Date()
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
            id = "1", image = MANGO_IMAGES[0], ripeness = Ripeness.Ripe, grade = Grade.ExtraClass, size = Size.Large,
            variety = "Carabao", lengthCm = "12.5", widthCm = "8.2",
            confidence = 96.42f, varietyConfidence = 0.9642f, ripenessConfidence = 0.88f, gradeConfidence = 0.92f, sizeConfidence = 0.85f,
            width = "8.2 cm", height = "12.5 cm", area = "63.4 cm²", diameter = "8.95 cm",
            predictionTime = "1.23s", apiTime = "0.87s", modelVersion = "v2.4.1",
            timestamp = Date(System.currentTimeMillis() - 1000 * 60 * 15)
        ),
        MangoRecord(
            id = "2", image = MANGO_IMAGES[1], ripeness = Ripeness.PartiallyRipe, grade = Grade.ClassI, size = Size.Medium,
            variety = "Carabao", lengthCm = "10.8", widthCm = "7.5",
            confidence = 88.15f, varietyConfidence = 0.8815f, ripenessConfidence = 0.80f, gradeConfidence = 0.85f, sizeConfidence = 0.78f,
            width = "7.5 cm", height = "10.8 cm", area = "48.2 cm²", diameter = "7.8 cm",
            predictionTime = "1.05s", apiTime = "0.72s", modelVersion = "v2.4.1",
            timestamp = Date(System.currentTimeMillis() - 1000 * 60 * 60 * 2)
        ),
        MangoRecord(
            id = "3", image = MANGO_IMAGES[2], ripeness = Ripeness.Unripe, grade = Grade.ClassII, size = Size.Large,
            variety = "Indian", lengthCm = "14.2", widthCm = "9.5",
            confidence = 94.78f, varietyConfidence = 0.9478f, ripenessConfidence = 0.673f, gradeConfidence = 0.875f, sizeConfidence = 0.515f,
            width = "9.5 cm", height = "14.2 cm", area = "94.8 cm²", diameter = "10.95 cm",
            predictionTime = "1.31s", apiTime = "0.91s", modelVersion = "v2.4.1",
            timestamp = Date(System.currentTimeMillis() - 1000 * 60 * 60 * 5)
        )
    )
}
