package com.wacner.zoosim.domain.model

/**
 * Matriz de especies zootécnicas (PRD sección 4.3 + ficha técnica de razas,
 * edades y ganancias de peso del docente).
 *
 * monthlyGainPastureKg / monthlyGainConfinementKg alimentan la tasa de
 * crecimiento del motor de simulación; animalsPerHa define la densidad
 * técnica máxima usada en el factor de riesgo epidemiológico.
 */
enum class Species(
    val label: String,
    val breeds: List<String>,
    val purposes: List<ProductionPurpose>,
    val confinementOnly: Boolean,
    val initialWeightKg: Double,
    val monthlyGainPastureKg: Double,
    val monthlyGainConfinementKg: Double,
    val animalsPerHa: Int,
    val ageClasses: List<String>
) {
    BOVINOS(
        label = "Bovinos",
        breeds = listOf("Carora Mestizo", "Pardo Suizo/Cebú", "Brahman", "Nelore", "Guzerat", "Gyr"),
        purposes = listOf(ProductionPurpose.CARNE, ProductionPurpose.LECHE, ProductionPurpose.DOBLE_PROPOSITO),
        confinementOnly = false,
        initialWeightKg = 40.0,
        monthlyGainPastureKg = 21.0,
        monthlyGainConfinementKg = 45.0,
        animalsPerHa = 3,
        ageClasses = listOf("Ternero", "Vaquillona/Novillo", "Adulto")
    ),
    CAPRINOS(
        label = "Caprinos",
        breeds = listOf("Alpina", "Nubia", "Saanen", "Caribeña/Pelona", "Criollos", "Mestizos"),
        purposes = listOf(ProductionPurpose.LECHE, ProductionPurpose.CARNE, ProductionPurpose.DOBLE_PROPOSITO),
        confinementOnly = false,
        initialWeightKg = 10.0,
        monthlyGainPastureKg = 5.0,
        monthlyGainConfinementKg = 9.0,
        animalsPerHa = 10,
        ageClasses = listOf("Cabrito", "Cabrito en recría", "Adulto")
    ),
    OVINOS(
        label = "Ovinos",
        breeds = listOf("Mestizo", "West African", "Barbados Barriga Negra", "Persa Cabeza Negra", "Dorper", "Pelibuey"),
        purposes = listOf(ProductionPurpose.CARNE, ProductionPurpose.LECHE, ProductionPurpose.DOBLE_PROPOSITO),
        confinementOnly = false,
        initialWeightKg = 15.0,
        monthlyGainPastureKg = 4.5,
        monthlyGainConfinementKg = 8.0,
        animalsPerHa = 12,
        ageClasses = listOf("Cordero", "Borrego/Borrega", "Oveja")
    ),
    SUINOS(
        label = "Suinos",
        breeds = listOf("Landrace", "Yorkshire", "Duroc", "Hampshire", "Pietrain"),
        purposes = listOf(ProductionPurpose.CARNE),
        confinementOnly = true,
        initialWeightKg = 8.0,
        monthlyGainPastureKg = 12.0,
        monthlyGainConfinementKg = 18.0,
        animalsPerHa = 200,
        ageClasses = listOf("Lechón", "Lechón destetado", "Cría/recría", "Ceba", "Verraco", "Marrana")
    ),
    BUFALINOS(
        label = "Bufalinos",
        breeds = listOf("Búfalo de agua", "Búfalo de río"),
        purposes = listOf(ProductionPurpose.LECHE, ProductionPurpose.CARNE, ProductionPurpose.DOBLE_PROPOSITO),
        confinementOnly = false,
        initialWeightKg = 45.0,
        monthlyGainPastureKg = 20.0,
        monthlyGainConfinementKg = 40.0,
        animalsPerHa = 2,
        ageClasses = listOf("Búfalo joven", "Adulto")
    ),
    AVES_ENGORDE(
        label = "Aves de Engorde",
        breeds = listOf("Cobb 500", "Ross 308"),
        purposes = listOf(ProductionPurpose.CARNE),
        confinementOnly = true,
        initialWeightKg = 0.05,
        monthlyGainPastureKg = 1.5,
        monthlyGainConfinementKg = 2.5,
        animalsPerHa = 10000,
        ageClasses = listOf("Iniciación (1-20 d)", "Crecimiento (21-30 d)", "Finalización (31+ d)")
    ),
    AVES_PONEDORAS(
        label = "Aves Ponedoras",
        breeds = listOf("Leghorn Blanca", "Isa Brown", "Maracay", "IPA"),
        purposes = listOf(ProductionPurpose.HUEVOS),
        confinementOnly = true,
        initialWeightKg = 0.04,
        monthlyGainPastureKg = 0.4,
        monthlyGainConfinementKg = 0.6,
        animalsPerHa = 8000,
        ageClasses = listOf("Pollita (0-6 sem)", "Recría (7-17 sem)", "Inicio de postura (18-20 sem)", "Productiva (20+ sem)")
    )
}

enum class ProductionPurpose(val label: String) {
    CARNE("Carne"),
    LECHE("Leche"),
    DOBLE_PROPOSITO("Doble Propósito"),
    HUEVOS("Huevos")
}

enum class Sex(val label: String) {
    MACHO("Macho"),
    HEMBRA("Hembra")
}
