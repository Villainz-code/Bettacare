package com.bettacare.data.repository

import android.content.Context
import com.bettacare.R
import com.bettacare.data.model.BettaFish
import org.json.JSONObject

data class DiseaseInfo(
    val id: String,
    val name: String,
    val pathogen: String,
    val symptoms: List<String>,
    val treatment: String,
    val medication: String,
    val prevention: String
)

data class BreedingStageInfo(
    val stage: Int,
    val title: String,
    val duration: String,
    val action: String,
    val notes: String
)

object BettaJsonLoader {

    private const val DATABASE_FILENAME = "betta_database.json"

    fun loadRawJson(context: Context): String {
        return context.assets.open(DATABASE_FILENAME).bufferedReader().use { it.readText() }
    }

    fun loadSpecies(context: Context): List<BettaFish> {
        return try {
            val jsonStr = loadRawJson(context)
            val root = JSONObject(jsonStr)
            val speciesArray = root.getJSONArray("species")
            val list = mutableListOf<BettaFish>()

            for (i in 0 until speciesArray.length()) {
                val obj = speciesArray.getJSONObject(i)
                val imgName = obj.optString("image_res_name", "")
                val drawableRes = mapImageNameToDrawable(imgName)

                list.add(
                    BettaFish(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        category = obj.getString("category"),
                        scientificName = obj.optString("scientific_name", ""),
                        grade = obj.optString("grade", "Grade A"),
                        rating = obj.optDouble("rating", 4.8),
                        price = obj.optLong("price", 300000L),
                        volumeReq = obj.optString("volume_req", "Soliter 3-5L"),
                        difficulty = obj.optString("difficulty", "Pemula"),
                        phIdeal = obj.optString("ph_ideal", "6.5 - 7.5"),
                        tempIdeal = obj.optString("temp_ideal", "26°C - 28°C"),
                        dietIdeal = obj.optString("diet_ideal", "Pelet + Pakan Hidup"),
                        originDesc = obj.optString("origin_desc", ""),
                        physicalTraits = obj.optString("physical_traits", ""),
                        colorPattern = obj.optString("color_pattern", ""),
                        temperament = obj.optString("temperament", ""),
                        geneticDiagnosis = obj.optString("genetic_diagnosis", ""),
                        isFavorite = false,
                        inCollection = false,
                        collectionStatus = null,
                        imageRes = drawableRes
                    )
                )
            }
            list
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun loadDiseases(context: Context): List<DiseaseInfo> {
        return try {
            val jsonStr = loadRawJson(context)
            val root = JSONObject(jsonStr)
            val arr = root.optJSONArray("disease_treatments") ?: return emptyList()
            val list = mutableListOf<DiseaseInfo>()

            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val symptomsJson = obj.optJSONArray("symptoms")
                val symptomsList = mutableListOf<String>()
                if (symptomsJson != null) {
                    for (j in 0 until symptomsJson.length()) {
                        symptomsList.add(symptomsJson.getString(j))
                    }
                }

                list.add(
                    DiseaseInfo(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        pathogen = obj.optString("pathogen"),
                        symptoms = symptomsList,
                        treatment = obj.optString("treatment"),
                        medication = obj.optString("medication"),
                        prevention = obj.optString("prevention")
                    )
                )
            }
            list
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun loadBreedingGuide(context: Context): List<BreedingStageInfo> {
        return try {
            val jsonStr = loadRawJson(context)
            val root = JSONObject(jsonStr)
            val arr = root.optJSONArray("breeding_guide") ?: return emptyList()
            val list = mutableListOf<BreedingStageInfo>()

            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    BreedingStageInfo(
                        stage = obj.optInt("stage", i + 1),
                        title = obj.optString("title", ""),
                        duration = obj.optString("duration", ""),
                        action = obj.optString("action", ""),
                        notes = obj.optString("notes", "")
                    )
                )
            }
            list
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun mapImageNameToDrawable(imageName: String): Int {
        return when (imageName) {
            // Plakat
            "nemo_galaxy" -> R.drawable.nemo_galaxy
            "blue_rim" -> R.drawable.blue_rim
            "hmpk_red_samurai" -> R.drawable.hmpk_red_samurai
            "pkhm_marble_tricolor" -> R.drawable.pkhm_marble_tricolor
            "plakat_super_gold" -> R.drawable.plakat_super_gold
            "pez_koi_plakat" -> R.drawable.pez_koi_plakat
            "contest_plakat_01" -> R.drawable.contest_plakat_01
            "contest_black_star" -> R.drawable.contest_black_star
            "macro_yellow_splendens" -> R.drawable.macro_yellow_splendens
            "macro_fancy_splendens" -> R.drawable.macro_fancy_splendens
            "macro_red_fighter" -> R.drawable.macro_red_fighter
            "macro_copper_splendens" -> R.drawable.macro_copper_splendens
            "black_samurai" -> R.drawable.black_samurai

            // Halfmoon
            "halfmoon_yellow" -> R.drawable.halfmoon_yellow
            "halfmoon_orange" -> R.drawable.halfmoon_orange
            "super_red_rose" -> R.drawable.super_red_rose
            "hm_white_platinum" -> R.drawable.hm_white_platinum
            "hm_rosetail_blue" -> R.drawable.hm_rosetail_blue
            "ohm_armageddon_meteor" -> R.drawable.ohm_armageddon_meteor
            "alien_metallic" -> R.drawable.alien_metallic
            "cellophane_big_ear" -> R.drawable.cellophane_big_ear
            "queen_rose_lavender" -> R.drawable.queen_rose_lavender
            "contest_halfmoon_master" -> R.drawable.contest_halfmoon_master
            "macro_dark_melano" -> R.drawable.macro_dark_melano
            "hm_opaque_white" -> R.drawable.hm_opaque_white

            // Crowntail
            "crowntail_orchid" -> R.drawable.crowntail_orchid
            "crowntail_red_dragon" -> R.drawable.crowntail_red_dragon
            "crowntail_blue_male" -> R.drawable.crowntail_blue_male
            "crowntail_plakat_multi" -> R.drawable.crowntail_plakat_multi
            "crowntail_hector" -> R.drawable.crowntail_hector
            "crowntail_silver_ray" -> R.drawable.crowntail_silver_ray
            "contest_crowntail_exotic" -> R.drawable.contest_crowntail_exotic

            // Double Tail
            "dt_royal_blue" -> R.drawable.dt_royal_blue
            "dt_plakat_female" -> R.drawable.dt_plakat_female
            "dt_classic" -> R.drawable.dt_classic

            // Veiltail
            "veiltail_cambodian" -> R.drawable.veiltail_cambodian
            "veiltail_royal_purple" -> R.drawable.veiltail_royal_purple
            "super_delta_blue" -> R.drawable.super_delta_blue
            "bicolor_red_white" -> R.drawable.bicolor_red_white

            // Giant
            "contest_giant_plakat" -> R.drawable.contest_giant_plakat

            else -> R.drawable.nemo_galaxy
        }
    }
}
