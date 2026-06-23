package com.rspkt.arteri.data.model

//models untuk master barang
data class Barang(
    val id: Int,
    val nama: String,
    val quantity: Int,
    val nilai: Double,
    val kondisi: String,
    val merek: String,
    val lokasi: String
)
