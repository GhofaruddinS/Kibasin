package com.example.kibasin.domain

enum class StatusMK(val label: String) {
    AMAN("Aman"),
    WASPADA("Waspada"),
    HARUS_DIKIBAS("Harus Dikibas"),
    TIDAK_REALISTIS("Tidak Realistis"),
    TERKIBAS("Terkibas"),
    BELUM_TERCAPAI("Belum Tercapai"),
    BELUM_DIATUR("Belum Diatur");

    val selesai: Boolean get() = this == TERKIBAS || this == BELUM_TERCAPAI
    val perluPerhatian: Boolean
        get() = this == WASPADA || this == HARUS_DIKIBAS || this == TIDAK_REALISTIS
}
