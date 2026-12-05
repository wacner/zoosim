package com.wacner.zoosim.data.seed

import com.wacner.zoosim.data.local.entity.DiseaseEntity
import com.wacner.zoosim.data.local.entity.DrugEntity
import com.wacner.zoosim.data.local.entity.FeedEntity
import com.wacner.zoosim.domain.model.Species

/**
 * Datos semilla construidos a partir de las tablas de enfermedades y fármacos
 * provistas por el docente (ovinos, bovinos, cerdos, pollos de engorde y
 * gallinas ponedoras) y de la matriz epidemiológica del PRD.
 */
object CatalogSeed {

    val DRUGS: List<DrugEntity> = listOf(
        DrugEntity(101, "Ivermectina 1%", "Ivermectina", "1 ml por cada 50 kg de peso vivo", "Dosis única. Vía subcutánea (SC)", listOf("OVINOS", "BOVINOS", "CAPRINOS"), false),
        DrugEntity(102, "Triclabendazol 10%", "Triclabendazol", "1 ml por cada 10 kg de peso vivo", "Dosis única. Vía oral (PO). Repetir a las 8-10 semanas si la carga es alta", listOf("OVINOS", "BOVINOS"), false),
        DrugEntity(103, "Oxitetraciclina L.A. 20%", "Oxitetraciclina", "1 ml por cada 10 kg de peso vivo (20 mg/kg)", "Dosis única (Larga Acción). Vía intramuscular (IM) profunda", listOf("OVINOS", "CAPRINOS", "BOVINOS", "SUINOS", "AVES_ENGORDE", "AVES_PONEDORAS"), false),
        DrugEntity(104, "Toltrazuril 5%", "Toltrazuril", "1 ml por cada 2.5 kg de peso vivo (20 mg/kg)", "Dosis única. Vía oral (PO)", listOf("OVINOS", "CAPRINOS", "AVES_ENGORDE"), false),
        DrugEntity(105, "Penicilina G Procaínica", "Penicilina G + Estreptomicina", "1 ml por cada 20-25 kg de peso vivo (20.000-40.000 UI/kg)", "Cada 24 h por 3-5 días. Vía intramuscular (IM)", listOf("OVINOS", "CAPRINOS", "BOVINOS", "SUINOS"), false),
        DrugEntity(106, "Enrofloxacina 10%", "Enrofloxacina", "1 ml por cada 20 kg de peso vivo (10 mg/kg)", "Cada 24 h por 3-5 días. Vía IM o subcutánea", listOf("OVINOS", "CAPRINOS", "SUINOS", "AVES_ENGORDE", "AVES_PONEDORAS"), false),
        DrugEntity(107, "Doramectina 1%", "Doramectina + spray larvicida", "1 ml por cada 50 kg de peso vivo (inyectable)", "Dosis única. Vía subcutánea. Spray local diario en la herida", listOf("OVINOS", "BOVINOS"), false),
        DrugEntity(108, "Tilosina", "Tilosina (tartrato/base)", "50-100 mg/kg de peso vivo", "3 a 5 días. Vía agua de bebida o inyectable", listOf("AVES_ENGORDE", "AVES_PONEDORAS", "SUINOS", "OVINOS"), false),
        DrugEntity(109, "Florfenicol", "Florfenicol", "20-30 mg/kg de peso vivo", "3 a 5 días. Vía inyectable IM o agua de bebida", listOf("BOVINOS", "SUINOS", "AVES_ENGORDE"), false),
        DrugEntity(110, "Ceftiofur", "Ceftiofur sódico", "1-2.2 mg/kg de peso vivo", "Cada 12-24 h por 3-5 días. Vía IM/SC", listOf("BOVINOS", "BUFALINOS"), false),
        DrugEntity(111, "Imidocarb", "Imidocarb dipropionato", "2.5 mg/kg de peso vivo", "1-2 dosis con 7 días de intervalo. Vía IM/SC", listOf("BOVINOS"), false),
        DrugEntity(112, "Diminazeno Aceturato", "Diminazeno aceturato", "3.5 mg/kg de peso vivo", "Dosis única. Vía intramuscular (IM)", listOf("BOVINOS"), false),
        DrugEntity(113, "Ca-Boro-Gluconato", "Calcio boro gluconato", "500 ml (adulto)", "Dosis única, repetir a las 12 h si es necesario. Vía IV lenta", listOf("BOVINOS", "BUFALINOS"), false),
        DrugEntity(114, "Propilenglicol", "Propilenglicol", "250-500 ml/día", "2 veces/día por 3-5 días. Vía oral", listOf("BOVINOS"), false),
        DrugEntity(115, "Halofuginona", "Halofuginona lactato", "1 ml por cada 10 kg de peso vivo", "Cada 24 h por 7 días. Vía oral", listOf("BOVINOS", "SUINOS"), false),
        DrugEntity(116, "Solución Electrolítica", "Electrolitos orales", "2-4 L/día según deshidratación", "Cada 6-8 h. Vía oral", listOf("BOVINOS", "BUFALINOS", "SUINOS", "OVINOS", "CAPRINOS", "AVES_ENGORDE", "AVES_PONEDORAS"), false),
        DrugEntity(117, "Amprolio", "Amprolio (Amprolium)", "10-20 mg/kg de peso vivo", "5 a 7 días. Vía agua de bebida. 0 días de retiro en huevo", listOf("AVES_PONEDORAS", "AVES_ENGORDE"), false),
        DrugEntity(118, "Levamisol", "Levamisol", "20-25 mg/kg de peso vivo", "Dosis única en agua. Repetir a los 21 días", listOf("AVES_PONEDORAS", "OVINOS", "CAPRINOS"), false),
        DrugEntity(119, "Sulfametoxazol + Trimetoprim", "Sulfametoxazol/Trimetoprim", "20-30 mg/kg de peso vivo", "5 a 7 días. Vía agua de bebida", listOf("AVES_ENGORDE", "AVES_PONEDORAS"), false),
        DrugEntity(120, "Amoxicilina", "Amoxicilina", "15-20 mg/kg de peso vivo", "3 a 5 días. Vía agua de bebida o inyectable", listOf("AVES_ENGORDE", "AVES_PONEDORAS"), false),
        DrugEntity(121, "Tiamulina", "Tiamulina", "10-15 mg/kg de peso vivo", "3 a 5 días. Vía agua de bebida (masiva) o IM cada 24 h", listOf("SUINOS"), false),
        DrugEntity(122, "Tulatromicina", "Tulatromicina", "2.5 mg/kg (1 ml/40 kg)", "Dosis única (Larga Acción). Vía SC/IM en el cuello", listOf("BOVINOS", "SUINOS"), false),
        DrugEntity(123, "Vacuna Clostridial Polivalente", "Bacterina clostridial", "Según etiqueta (2 ml)", "Revacunar cada 6 meses. Vía subcutánea", listOf("OVINOS", "CAPRINOS", "BOVINOS"), true),
        DrugEntity(124, "Vacuna contra Erisipela", "Erysipelothrix rhusiopathiae atenuada", "1 ml", "Revacunar cada 6 meses. Vía IM", listOf("SUINOS"), true),
        DrugEntity(125, "Vacuna Newcastle + Bronquitis", "Virus vivos liofilizados", "Según etiqueta (agua de bebida)", "Programa según edad del lote. Vía agua de bebida", listOf("AVES_ENGORDE", "AVES_PONEDORAS"), true),
        DrugEntity(126, "Desparasitación Interna Preventiva", "Ivermectina (perfilaxis)", "1 ml por cada 50 kg de peso vivo", "Cada 90 días. Vía subcutánea", listOf("OVINOS", "CAPRINOS", "BOVINOS", "BUFALINOS"), true),
        DrugEntity(127, "Espinosad", "Spinosad", "Según producto comercial", "Aplicación externa sobre aves e instalaciones. Repetir a los 7 días", listOf("AVES_PONEDORAS"), false),
        DrugEntity(128, "Cipermetrina (Spray)", "Cipermetrina", "Dilución para baño/spray según etiqueta", "Rociar de noche sobre aves, nidos y jaulas. Repetir a los 7 días", listOf("AVES_PONEDORAS", "AVES_ENGORDE"), false),
        DrugEntity(129, "Piperazina", "Piperazina", "100-200 mg/kg de peso vivo", "Dosis única en el agua de la mañana. Repetir a los 21 días", listOf("AVES_PONEDORAS"), false),
        DrugEntity(130, "Bacitracina", "Bacitracina metileno disalicilato", "20 mg/kg de peso vivo", "3 a 5 días. Vía agua de bebida", listOf("AVES_ENGORDE"), false)
    )

    val DISEASES: List<DiseaseEntity> = listOf(
        DiseaseEntity(201, "Parasitosis Gastrointestinal", "Haemonchus contortus, Trichostrongylus, Teladorsagia", listOf("OVINOS", "CAPRINOS", "BOVINOS"), 0.15, listOf(126), listOf(101, 118)),
        DiseaseEntity(202, "Fasciolosis (Duela del Hígado)", "Fasciola hepatica", listOf("OVINOS", "BOVINOS"), 0.05, emptyList(), listOf(102)),
        DiseaseEntity(203, "Neumonía Ovina (Complejo Respiratorio)", "Pasteurella multocida, Mannheimia haemolytica", listOf("OVINOS", "CAPRINOS"), 0.08, emptyList(), listOf(103, 106)),
        DiseaseEntity(204, "Pododermatitis (Footrot)", "Dichelobacter nodosus, Fusobacterium", listOf("OVINOS"), 0.05, emptyList(), listOf(105)),
        DiseaseEntity(205, "Coccidiosis", "Eimeria spp.", listOf("OVINOS", "CAPRINOS", "AVES_ENGORDE", "AVES_PONEDORAS"), 0.20, emptyList(), listOf(104, 117)),
        DiseaseEntity(206, "Miasis Cutánea (Gusaneras)", "Larvas de moscas (Cochliomyia hominivorax)", listOf("OVINOS"), 0.05, emptyList(), listOf(107)),
        DiseaseEntity(207, "Mastitis Clínica", "Staphylococcus aureus, E. coli", listOf("OVINOS", "CAPRINOS", "BOVINOS", "BUFALINOS"), 0.08, emptyList(), listOf(110, 105, 106)),
        DiseaseEntity(208, "Neumonía (BRD)", "Mannheimia haemolytica, virus IBR/BVD", listOf("BOVINOS"), 0.08, emptyList(), listOf(122, 109, 110)),
        DiseaseEntity(209, "Diarrea Neonatal", "E. coli, rotavirus, coronavirus, Cryptosporidium", listOf("BOVINOS", "SUINOS"), 0.06, emptyList(), listOf(116, 115, 106)),
        DiseaseEntity(210, "Anaplasmosis", "Anaplasma marginale", listOf("BOVINOS"), 0.05, emptyList(), listOf(103, 111)),
        DiseaseEntity(211, "Babesiosis", "Babesia bovis, B. bigemina", listOf("BOVINOS"), 0.04, emptyList(), listOf(111, 112)),
        DiseaseEntity(212, "Clostridiosis (Enterotoxemia)", "Clostridium spp.", listOf("OVINOS", "CAPRINOS", "BOVINOS"), 0.05, listOf(123), listOf(105)),
        DiseaseEntity(213, "Cetosis", "Metabólica (balance energético negativo)", listOf("BOVINOS"), 0.03, emptyList(), listOf(114)),
        DiseaseEntity(214, "Fiebre de Leche (Hipocalcemia)", "Metabólica (hipocalcemia)", listOf("BOVINOS", "BUFALINOS"), 0.03, emptyList(), listOf(113)),
        DiseaseEntity(215, "Dermatofilosis", "Dermatophilus congolensis", listOf("BOVINOS"), 0.03, emptyList(), listOf(103, 110)),
        DiseaseEntity(216, "Queratoconjuntivitis (Ojo Rosado)", "Moraxella bovis", listOf("BOVINOS"), 0.03, emptyList(), listOf(103)),
        DiseaseEntity(217, "Neumonía Enzoótica", "Mycoplasma hyopneumoniae (+ Pasteurella)", listOf("SUINOS"), 0.20, emptyList(), listOf(122, 109)),
        DiseaseEntity(218, "Disentería Porcina / Ileitis", "Brachyspira, Lawsonia intracellularis", listOf("SUINOS"), 0.06, emptyList(), listOf(121, 108)),
        DiseaseEntity(219, "Erisipela (Mal Rojo)", "Erysipelothrix rhusiopathiae", listOf("SUINOS"), 0.05, listOf(124), listOf(105)),
        DiseaseEntity(220, "Sarna Sarcóptica", "Sarcoptes scabiei", listOf("SUINOS", "OVINOS"), 0.05, emptyList(), listOf(101)),
        DiseaseEntity(221, "Síndrome MMA (Mastitis-Metritis-Agalaxia)", "E. coli, Streptococcus", listOf("SUINOS"), 0.03, emptyList(), listOf(103)),
        DiseaseEntity(222, "Enfermedad Respiratoria Crónica (ERC)", "Mycoplasma gallisepticum (+ E. coli)", listOf("AVES_ENGORDE", "AVES_PONEDORAS"), 0.15, listOf(125), listOf(108, 106)),
        DiseaseEntity(223, "Coriza Infecciosa", "Avibacterium paragallinarum", listOf("AVES_ENGORDE", "AVES_PONEDORAS"), 0.10, emptyList(), listOf(119, 103)),
        DiseaseEntity(224, "Enteritis Necrótica", "Clostridium perfringens", listOf("AVES_ENGORDE"), 0.08, emptyList(), listOf(120, 130)),
        DiseaseEntity(225, "Colibacilosis", "Escherichia coli", listOf("AVES_ENGORDE", "AVES_PONEDORAS"), 0.08, emptyList(), listOf(109, 120)),
        DiseaseEntity(226, "Micoplasmosis", "Mycoplasma gallisepticum / synoviae", listOf("AVES_PONEDORAS"), 0.10, listOf(125), listOf(108)),
        DiseaseEntity(227, "Parasitosis Interna (Lombrices)", "Ascaridia galli, Heterakis", listOf("AVES_PONEDORAS"), 0.10, listOf(126), listOf(118, 129)),
        DiseaseEntity(228, "Ácaro Rojo / Piojillo", "Dermanyssus gallinae", listOf("AVES_ENGORDE", "AVES_PONEDORAS"), 0.08, emptyList(), listOf(127, 128)),
        DiseaseEntity(229, "Infección de Oviducto (Salpingitis)", "E. coli (secundaria)", listOf("AVES_PONEDORAS"), 0.03, emptyList(), listOf(120)),
        DiseaseEntity(230, "Desnutrición Crónica", "Inanición / forraje de baja calidad", listOf("BOVINOS", "BUFALINOS", "CAPRINOS", "OVINOS", "SUINOS", "AVES_ENGORDE", "AVES_PONEDORAS"), 0.02, emptyList(), emptyList())
    )

    val FEEDS: List<FeedEntity> = listOf(
        FeedEntity(name = "Maíz (Grano)", category = "Energético", crudeProteinPercent = 8.75, energyMcalPerKg = 3.3, dryMatterPercent = 90.0, isPasture = false),
        FeedEntity(name = "Sorgo (Grano)", category = "Energético", crudeProteinPercent = 10.0, energyMcalPerKg = 3.1, dryMatterPercent = 90.0, isPasture = false),
        FeedEntity(name = "Trigo (Grano/Subproducto)", category = "Energético", crudeProteinPercent = 13.0, energyMcalPerKg = 3.2, dryMatterPercent = 90.0, isPasture = false),
        FeedEntity(name = "Frijol Chino (Grano)", category = "Proteico", crudeProteinPercent = 24.0, energyMcalPerKg = 3.0, dryMatterPercent = 90.0, isPasture = false),
        FeedEntity(name = "Morera (Hojas)", category = "Proteico / Forraje", crudeProteinPercent = 21.5, energyMcalPerKg = 2.4, dryMatterPercent = 20.0, isPasture = true),
        FeedEntity(name = "Alfalfa (Heno)", category = "Proteico / Fibra", crudeProteinPercent = 19.0, energyMcalPerKg = 2.3, dryMatterPercent = 85.0, isPasture = false),
        FeedEntity(name = "Guácimo (Follaje)", category = "Proteico / Arbustiva", crudeProteinPercent = 15.0, energyMcalPerKg = 1.95, dryMatterPercent = 25.0, isPasture = true),
        FeedEntity(name = "Matarratón (Hojas)", category = "Proteico / Arbórea", crudeProteinPercent = 24.0, energyMcalPerKg = 2.4, dryMatterPercent = 22.0, isPasture = true),
        FeedEntity(name = "Botón de Oro", category = "Proteico / Arbustiva", crudeProteinPercent = 22.0, energyMcalPerKg = 2.25, dryMatterPercent = 20.0, isPasture = true),
        FeedEntity(name = "Pasto Estrella", category = "Gramínea (Pasto)", crudeProteinPercent = 11.5, energyMcalPerKg = 2.0, dryMatterPercent = 20.0, isPasture = true),
        FeedEntity(name = "Pasto Guinea", category = "Gramínea (Pasto)", crudeProteinPercent = 12.0, energyMcalPerKg = 2.15, dryMatterPercent = 20.0, isPasture = true),
        FeedEntity(name = "Pasto Colosuana", category = "Gramínea (Pasto)", crudeProteinPercent = 7.0, energyMcalPerKg = 1.8, dryMatterPercent = 20.0, isPasture = true),
        FeedEntity(name = "Pasto Brachiaria", category = "Gramínea (Pasto)", crudeProteinPercent = 8.5, energyMcalPerKg = 2.0, dryMatterPercent = 20.0, isPasture = true)
    )
}
