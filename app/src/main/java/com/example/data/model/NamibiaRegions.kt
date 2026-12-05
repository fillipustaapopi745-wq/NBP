package com.example.data.model

data class MajorCity(
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double
)

data class NamibiaRegion(
    val name: String,
    val majorCities: List<MajorCity>
)

object NamibiaGeography {
    val regions: List<NamibiaRegion> = listOf(
        NamibiaRegion(
            name = "Khomas",
            majorCities = listOf(
                MajorCity("Windhoek", "Khomas", -22.5609, 17.0658)
            )
        ),
        NamibiaRegion(
            name = "Erongo",
            majorCities = listOf(
                MajorCity("Walvis Bay", "Erongo", -22.9575, 14.5053),
                MajorCity("Swakopmund", "Erongo", -22.6792, 14.5272)
            )
        ),
        NamibiaRegion(
            name = "Oshana",
            majorCities = listOf(
                MajorCity("Oshakati", "Oshana", -17.7883, 15.7044),
                MajorCity("Ongwediva", "Oshana", -17.7833, 15.7667),
                MajorCity("Ondangwa", "Oshana", -17.9167, 15.9500)
            )
        ),
        NamibiaRegion(
            name = "Oshikoto",
            majorCities = listOf(
                MajorCity("Tsumeb", "Oshikoto", -19.2333, 17.7167),
                MajorCity("Omuthiya", "Oshikoto", -18.3667, 16.5833)
            )
        ),
        NamibiaRegion(
            name = "Otjozondjupa",
            majorCities = listOf(
                MajorCity("Otjiwarongo", "Otjozondjupa", -20.4637, 16.6477),
                MajorCity("Okahandja", "Otjozondjupa", -21.9833, 16.9167),
                MajorCity("Grootfontein", "Otjozondjupa", -19.5667, 18.1167)
            )
        ),
        NamibiaRegion(
            name = "Kavango East",
            majorCities = listOf(
                MajorCity("Rundu", "Kavango East", -17.9333, 19.7667)
            )
        ),
        NamibiaRegion(
            name = "Kavango West",
            majorCities = listOf(
                MajorCity("Nkurenkuru", "Kavango West", -17.6167, 18.6000)
            )
        ),
        NamibiaRegion(
            name = "Zambezi",
            majorCities = listOf(
                MajorCity("Katima Mulilo", "Zambezi", -17.5000, 24.2667)
            )
        ),
        NamibiaRegion(
            name = "//Kharas",
            majorCities = listOf(
                MajorCity("Keetmanshoop", "//Kharas", -26.5833, 18.1333),
                MajorCity("Luderitz", "//Kharas", -26.6481, 15.1594)
            )
        ),
        NamibiaRegion(
            name = "Hardap",
            majorCities = listOf(
                MajorCity("Mariental", "Hardap", -24.6333, 17.9667),
                MajorCity("Rehoboth", "Hardap", -23.3167, 17.0833)
            )
        ),
        NamibiaRegion(
            name = "Omaheke",
            majorCities = listOf(
                MajorCity("Gobabis", "Omaheke", -22.4500, 18.9667)
            )
        ),
        NamibiaRegion(
            name = "Kunene",
            majorCities = listOf(
                MajorCity("Opuwo", "Kunene", -18.0607, 13.8400)
            )
        ),
        NamibiaRegion(
            name = "Ohangwena",
            majorCities = listOf(
                MajorCity("Eenhana", "Ohangwena", -17.4667, 16.3333),
                MajorCity("Helao Nafidi", "Ohangwena", -17.4000, 15.9000)
            )
        ),
        NamibiaRegion(
            name = "Omusati",
            majorCities = listOf(
                MajorCity("Outapi", "Omusati", -17.5000, 14.9833)
            )
        )
    )

    val allMajorCities: List<MajorCity> = regions.flatMap { it.majorCities }

    fun citiesForRegion(regionName: String?): List<MajorCity> {
        if (regionName.isNullOrBlank()) return allMajorCities
        return regions.firstOrNull { it.name == regionName }?.majorCities ?: emptyList()
    }

    fun findCity(cityName: String?): MajorCity? {
        if (cityName.isNullOrBlank()) return null
        return allMajorCities.firstOrNull { it.name.equals(cityName, ignoreCase = true) }
    }
}
