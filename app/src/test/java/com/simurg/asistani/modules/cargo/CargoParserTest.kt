package com.simurg.asistani.modules.cargo

import com.simurg.asistani.modules.notifications.NotificationRecord
import org.junit.Assert.assertEquals
import org.junit.Test

class CargoParserTest {
    private val rules = listOf(
        CargoRule("yolda", listOf("kargonuz yola", "yola çıktı", "yola cikti", "yurtici"), CargoStage.YOLDA),
        CargoRule("teslim", listOf("teslim edildi", "teslimat tamamlandı"), CargoStage.TESLIM_EDILDI),
        CargoRule("kurye", listOf("kuryede", "kuryeye teslim"), CargoStage.KURYEDE),
        CargoRule("toplama", listOf("toplandı", "alındı"), CargoStage.MAL_TOPLANDI)
    )

    private fun rec(pkg: String, text: String) = NotificationRecord(pkg, "t", text, 1L, "kargo")

    @Test
    fun yolaCiktiMatchesYolda() {
        val result = CargoParser.parse(listOf(rec("com.y", "Paketiniz YOLA ÇIKTI")), rules)
        assertEquals(CargoStage.YOLDA, result["com.y"])
    }

    @Test
    fun teslimEdildiMatchesTeslim() {
        val result = CargoParser.parse(listOf(rec("com.x", "Sipariş teslim edildi")), rules)
        assertEquals(CargoStage.TESLIM_EDILDI, result["com.x"])
    }

    @Test
    fun noMatchReturnsBilinmiyor() {
        val result = CargoParser.parse(listOf(rec("com.x", "merhaba")), rules)
        assertEquals(CargoStage.BILINMIYOR, result["com.x"])
    }

    @Test
    fun emptyListReturnsEmptyMap() {
        assertEquals(emptyMap<String, CargoStage>(), CargoParser.parse(emptyList(), rules))
    }

    @Test
    fun samePackageLatestMatchByRecordOrderWins() {
        val records = listOf(rec("com.x", "toplandı"), rec("com.x", "teslim edildi"))
        val result = CargoParser.parse(records, rules)
        assertEquals(CargoStage.TESLIM_EDILDI, result["com.x"])
    }
}
