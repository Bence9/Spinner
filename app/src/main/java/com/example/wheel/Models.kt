package com.example.wheel

enum class Screen { Start, Wheels, NewWheel, Spin, EditWheel }

// image: a kép fájlneve az app saját tárhelyén (null = nincs kép)
// textPos: a szöveg helye a képen (0 = fent, 1 = középen, 2 = lent)
// textColor: 0 = auto, 1..n = TextColors index
data class Item(
    val text: String,
    val color: Int,
    val image: String? = null,
    val textPos: Int = 1,
    val textColor: Int = 0
)

data class Wheel(
    val name: String,
    val items: List<Item>,
    val preset: Boolean = false,
    val spinSeconds: Int = 4,
    val mystery: Boolean = false,
    val bgColor: Int = 0 // a kerék képernyő háttere (BackgroundColors index)
)

fun defaultWheels(): List<Wheel> =
    listOf(Wheel("Yes / No", listOf(Item("Yes", 1), Item("No", 2)), preset = true))