package protect.card_locker

import android.graphics.Color

object StoreCatalog {
    data class Store(val name: String, val color: Int)

    private fun store(name: String, hex: String) = Store(name, Color.parseColor(hex))

    val stores: List<Store> = listOf(
        store("Пятёрочка", "#E31E24"), store("Магнит", "#D9001B"), store("Перекрёсток", "#0B7A3E"),
        store("Лента", "#1C3F94"), store("ВкусВилл", "#2AA24A"), store("Ашан", "#E2001A"),
        store("О'КЕЙ", "#E85D0C"), store("Дикси", "#F58220"), store("SPAR", "#00843D"),
        store("METRO", "#003D7C"), store("Fix Price", "#0070C0"), store("Светофор", "#D71920"),
        store("Самокат", "#FF335F"), store("Ozon", "#005BFF"), store("Wildberries", "#CB11AB"),
        store("Яндекс Маркет", "#FFCC00"), store("М.Видео", "#E30613"), store("Эльдорадо", "#4C9C2E"),
        store("DNS", "#F28C00"), store("Ситилинк", "#FF6A00"), store("Спортмастер", "#0057B8"),
        store("Desport", "#0082C3"), store("Детский мир", "#2E5BFF"), store("Лемана Про", "#6ABF4B"),
        store("OBI", "#FF7E00"), store("Петрович", "#E2231A"), store("Летуаль", "#3A3A3A"),
        store("Золотое яблоко", "#B08D57"), store("Рив Гош", "#111111"), store("Подружка", "#E4007C"),
        store("Улыбка радуги", "#E5007E"), store("Магнит Косметик", "#D9001B"), store("36,6", "#E30613"),
        store("Ригла", "#00A651"), store("Аптека Апрель", "#E4002B"), store("Читай-город", "#E95A0C"),
        store("Gloria Jeans", "#E30613"), store("Lamoda", "#000000"), store("Бургер Кинг", "#D62300"),
        store("Вкусно — и точка", "#264F36"), store("Шоколадница", "#5B3A29"), store("Лукойл", "#E30613"),
        store("Газпромнефть", "#0079C2"), store("Роснефть", "#FFCC00"), store("Аэрофлот Бонус", "#02458D"),
        store("РЖД Бонус", "#E21A1A")
    )

    @JvmStatic
    fun names(): List<String> = stores.map { it.name }

    @JvmStatic
    fun colorFor(name: String): Int? = stores.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }?.color
}
