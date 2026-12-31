package com.simurg.asistani.modules.cargo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CargoRuleStoreTest {
    private class FakeCargoRuleStore {
        private var list: List<CargoRule> = emptyList()
        fun rules(): List<CargoRule> {
            if (list.isEmpty()) resetDefaults()
            return list
        }
        fun save(rules: List<CargoRule>) { list = rules.toList() }
        fun resetDefaults() { list = CargoRuleDefaults.defaults() }
    }

    @Test
    fun rulesEmptyReturnsDefaults() {
        val store = FakeCargoRuleStore()
        val rules = store.rules()
        assertTrue(rules.isNotEmpty())
        assertTrue(rules.any { it.stage == CargoStage.YOLDA })
    }

    @Test
    fun saveThenRulesReturnsSaved() {
        val store = FakeCargoRuleStore()
        val custom = listOf(CargoRule("x", listOf("abc"), CargoStage.KURYEDE))
        store.save(custom)
        assertEquals(custom, store.rules())
    }

    @Test
    fun resetDefaultsRestoresDefaults() {
        val store = FakeCargoRuleStore()
        store.save(listOf(CargoRule("x", listOf("abc"), CargoStage.KURYEDE)))
        store.resetDefaults()
        assertTrue(store.rules().any { it.id == "yurtici" })
    }
}
