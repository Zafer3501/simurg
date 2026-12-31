package com.simurg.asistani.modules.cargo

data class CargoRule(
    val id: String,
    val keywords: List<String>,
    val stage: CargoStage
)
