package com.bettacare.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.bettacare.R
import com.bettacare.data.model.BettaFish
import com.bettacare.data.model.EducationArticle
import com.bettacare.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object BettaRepository {

    private const val PREFS_NAME = "bettacare_user_prefs"
    private const val KEY_COLLECTION_IDS = "collection_ids"
    private const val KEY_FAVORITE_IDS = "favorite_ids"
    private const val KEY_USERNAME = "username"
    private var prefs: SharedPreferences? = null

    private val _fishList = MutableStateFlow(
        listOf(
            BettaFish(
                id = "nemo_galaxy",
                name = "Nemo Galaxy Koi Plakat",
                category = "Plakat",
                grade = "Grade A+",
                rating = 5.0,
                price = 490000,
                volumeReq = "Soliter 3-5L",
                difficulty = "Pemula Ramah",
                phIdeal = "6.5 - 7.5",
                tempIdeal = "26°C - 28°C",
                dietIdeal = "Pelet Pro + Cacing Sutra / Jentik",
                originDesc = "Nemo Galaxy Koi Plakat merupakan hasil persilangan mutasi pigmen warna Koi tradisional dengan glitter galaxy iridescence multi-lapisan. Dikembangkan di peternakan selektif Thailand dan Indonesia.",
                physicalTraits = "Bukaan sirip anal dan ekor simetris 180° (Over Halfmoon Plakat). Sirip dorsal tegak dan proporsional.",
                colorPattern = "Corak bintik marbel jingga segar, hitam arang pekat, dan serpihan biru galaxy yang berkilau di bawah lampu soliter.",
                temperament = "Sangat aktif dan memiliki mental petarung berani. Sigap saat flaring terhadap lawan atau cermin.",
                geneticDiagnosis = "Mempertahankan mutasi bintik cerah melalui seleksi genetik stabil dan pakan berkarotenoid tinggi.",
                isFavorite = false,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.nemo_galaxy
            ),
            BettaFish(
                id = "black_avatar",
                name = "Black Avatar Gordon Plakat",
                category = "Plakat",
                grade = "Grade 9.9",
                rating = 5.0,
                price = 450000,
                volumeReq = "Soliter 3L",
                difficulty = "Kolektor",
                phIdeal = "6.8 - 7.2",
                tempIdeal = "27°C",
                dietIdeal = "Kutu Air Moina & Pelet Butir Halus",
                originDesc = "Galur Gordon Avatar Black murni dengan pigmentasi biru elektrik neon menyala di atas tubuh hitam obsidian pekat.",
                physicalTraits = "Bodi tebal kompak khas Plakat petarung modern dengan tulang sirip kokoh.",
                colorPattern = "Hitam legam pekat 85% dengan sebaran sisik mutiara cyan elektrik di punggung dan kepala.",
                temperament = "Agresif, territorial, dan sangat responsif terhadap ketukan wadah.",
                geneticDiagnosis = "Galur stabil generasi F4 dengan risiko pemudaran warna rendah.",
                isFavorite = false,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.black_avatar
            ),
            BettaFish(
                id = "hellboy_plakat",
                name = "Hellboy Plakat Shortfin",
                category = "Plakat",
                grade = "Grade A",
                rating = 4.8,
                price = 375000,
                volumeReq = "Soliter 3L",
                difficulty = "Pemula",
                phIdeal = "6.5 - 7.0",
                tempIdeal = "26°C - 28°C",
                dietIdeal = "Jentik Nyamuk & Pelet Spirulina",
                originDesc = "Varian Hellboy terkenal karena warna merah darah solid dengan topeng hitam tegas di bagian kepala.",
                physicalTraits = "Sirip pendek efisien, gerakan lincah dan cepat.",
                colorPattern = "Merah menyala pekat dengan sedikit aksen marbel gelap kontras.",
                temperament = "Sangat energik, nafsu makan tinggi.",
                geneticDiagnosis = "Pigmen eritrofor stabil.",
                isFavorite = false,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.hellboy_plakat
            ),
            BettaFish(
                id = "halfmoon_mustard",
                name = "Halfmoon Mustard Gas HM",
                category = "Halfmoon",
                grade = "Grade A+",
                rating = 4.9,
                price = 320000,
                volumeReq = "Soliter 4-6L",
                difficulty = "Menengah",
                phIdeal = "6.8 - 7.2",
                tempIdeal = "26°C - 27°C",
                dietIdeal = "Artemia & Pelet Protein Tinggi",
                originDesc = "Kombinasi klasik biru gelap berkilau dengan sirip kuning mentega (mustard) transparan yang mempesona.",
                physicalTraits = "Ekor membuka lebar penuh setengah lingkaran 180 derajat saat mengembang.",
                colorPattern = "Gradasi biru metalik gelap menuju kuning keemasan di tepian sirip.",
                temperament = "Anggun, tenang, namun memukau saat melebarkan sirip ekornya.",
                geneticDiagnosis = "Perlu perhatian kualitas air ekstra agar sirip lembut tidak robek.",
                isFavorite = false,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.halfmoon_mustard
            ),
            BettaFish(
                id = "crowntail_orchid",
                name = "Crowntail King Black Orchid",
                category = "Crowntail",
                grade = "Grade IBC",
                rating = 4.9,
                price = 295000,
                volumeReq = "Soliter 3.5L",
                difficulty = "Menengah",
                phIdeal = "6.8 - 7.4",
                tempIdeal = "27°C",
                dietIdeal = "Cacing Beku & Pelet Mikro",
                originDesc = "Cupang serit asli inovasi breeder Indonesia dengan anyaman sinar sirip tajam mirip mahkota raja.",
                physicalTraits = "Duri sirip ekor ganda (cross ray) terbuka seimbang tanpa lengkungan bengkok.",
                colorPattern = "Hitam gelap berbalut kilau hijau zamrud gelap (orchid iridescence).",
                temperament = "Mental mantap, sangat awas terhadap getaran lingkungan.",
                geneticDiagnosis = "Gen serit dominan, rawat dengan air endapan ketapang teratur.",
                isFavorite = false,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.crowntail_orchid
            ),
            BettaFish(
                id = "blue_rim",
                name = "Blue Rim Clean",
                category = "Plakat",
                grade = "Grade A+",
                rating = 4.9,
                price = 550000,
                volumeReq = "Soliter 2-3L",
                difficulty = "Kolektor Ramah",
                phIdeal = "6.5 - 7.2",
                tempIdeal = "26°C - 28°C",
                dietIdeal = "Pelet Premium & Jentik",
                originDesc = "Varian bergengsi dengan tubuh putih bersih kristal dan lis biru tua yang membingkai seluruh sirip.",
                physicalTraits = "Bodi putih solid tanpa bocor warna merah/hitam.",
                colorPattern = "Tubuh putih marmer dengan tepi sirip biru pekat simetris.",
                temperament = "Aktif dan ramah pengamat.",
                geneticDiagnosis = "Jaga stabilitas suhu agar tidak terjadi mutasi bercak warna hitam.",
                isFavorite = false,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.blue_rim
            ),
            BettaFish(
                id = "super_red_rose",
                name = "Super Red Rose",
                category = "Halfmoon",
                grade = "Full Mask",
                rating = 5.0,
                price = 420000,
                volumeReq = "Soliter 4L",
                difficulty = "Kontes",
                phIdeal = "6.8 - 7.2",
                tempIdeal = "26°C",
                dietIdeal = "Pelet Karoten & Artemia",
                originDesc = "Halfmoon dengan kelopak sirip bertumpuk mirip bunga mawar merah yang mekar.",
                physicalTraits = "Sirip rosetail yang rimbun dan ekor melingkar melebihi 180°.",
                colorPattern = "Merah cabai pekat dari ujung moncong hingga ujung ekor.",
                temperament = "Agak tenang karena beban sirip yang tebal, namun mempesona.",
                geneticDiagnosis = "Kombinasi genetik rosetail murni.",
                isFavorite = true,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.super_red_rose
            ),
            BettaFish(
                id = "black_samurai",
                name = "Black Samurai",
                category = "Plakat",
                grade = "Dragon Scale",
                rating = 4.8,
                price = 380000,
                volumeReq = "Soliter 3L",
                difficulty = "Kolektor",
                phIdeal = "6.5 - 7.0",
                tempIdeal = "27°C",
                dietIdeal = "Cacing Darah & Pelet",
                originDesc = "Plakat dengan sisik perak metalik tegas di punggung seperti baju zirah samurai Jepang.",
                physicalTraits = "Bodi tebal kokoh, sisik dragon menutupi punggung sempurna.",
                colorPattern = "Tubuh bawah hitam pekat, helm dan punggung perak menyilaukan.",
                temperament = "Sangat galak dan defensif.",
                geneticDiagnosis = "Gen dragon kuat, awasi agar sisik tidak menutup mata (diamond eye).",
                isFavorite = false,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.black_samurai
            ),
            // --- VARIETAS TAMBAHAN BARU ---
            BettaFish(
                id = "giant_candy",
                name = "Giant Nemo Candy Multi",
                category = "Giant",
                grade = "Giant IBC 6.5cm",
                rating = 5.0,
                price = 680000,
                volumeReq = "Soliter 6-8L",
                difficulty = "Kolektor",
                phIdeal = "6.8 - 7.4",
                tempIdeal = "27°C - 29°C",
                dietIdeal = "Pelet Jumbo & Cacing Sutra Segar",
                originDesc = "Ukuran bodi masif di atas 6.5 cm hasil persilangan selektif genetik raksasa dengan corak warna permen perpaduan kuning, merah, dan biru galaxy.",
                physicalTraits = "Bodi tebal berotot dengan ketebalan tulang sirip dua kali lipat cupang standar.",
                colorPattern = "Kombinasi 4 warna permen (kuning neon, jingga, bintik biru elektrik, dan merah delima).",
                temperament = "Sangat lahap makan dan memiliki daya tahan tubuh lebih kuat.",
                geneticDiagnosis = "Gen gigantisme stabil generasi G3.",
                isFavorite = true,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.giant_candy
            ),
            BettaFish(
                id = "crowntail_red_dragon",
                name = "Crowntail King Red Dragon",
                category = "Crowntail",
                grade = "Grade A+",
                rating = 4.8,
                price = 310000,
                volumeReq = "Soliter 3.5L",
                difficulty = "Menengah",
                phIdeal = "6.8 - 7.2",
                tempIdeal = "26°C - 28°C",
                dietIdeal = "Jentik Nyamuk & Pelet Spirulina",
                originDesc = "Cupang serit unik dengan kontras tajam antara sirip duri merah menyala dan lapisan sisik naga putih perak tebal di bodi.",
                physicalTraits = "Duri serit tegak lurus terbagi rapi tanpa lengkungan bengkok.",
                colorPattern = "Sisik perak tebal di punggung, sirip merah darah membara.",
                temperament = "Sangat teritorial, aktif menari saat melihat bayangan.",
                geneticDiagnosis = "Dominan gen serit dan naga.",
                isFavorite = false,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.crowntail_red_dragon
            ),
            BettaFish(
                id = "hm_white_platinum",
                name = "Halfmoon White Platinum Pure",
                category = "Halfmoon",
                grade = "Grade SNI Pure",
                rating = 4.9,
                price = 350000,
                volumeReq = "Soliter 4-5L",
                difficulty = "Pemula Ramah",
                phIdeal = "6.5 - 7.0",
                tempIdeal = "26°C - 27°C",
                dietIdeal = "Pelet Mikro Protein Tinggi",
                originDesc = "Warna putih salju berkilau platinum solid dari ujung mulut hingga sirip ekor tanpa noda bercak.",
                physicalTraits = "Sirip ekor membentang 180 derajat penuh seperti kipas sutra putih.",
                colorPattern = "Putih susu mengilap dengan pantulan mutiara saat terkena cahaya soliter.",
                temperament = "Kalem, anggun, sangat cocok untuk aquascape display soliter.",
                geneticDiagnosis = "Galur pigmen non-merah murni (albino-leucistic carrier).",
                isFavorite = true,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.hm_white_platinum
            ),
            BettaFish(
                id = "dt_royal_blue",
                name = "Double Tail Halfmoon Royal Blue",
                category = "Double Tail",
                grade = "Grade A+",
                rating = 4.9,
                price = 390000,
                volumeReq = "Soliter 4L",
                difficulty = "Kolektor",
                phIdeal = "6.8 - 7.2",
                tempIdeal = "26°C - 28°C",
                dietIdeal = "Artemia Kering & Cacing Beku",
                originDesc = "Sirip ekor terbelah dua sempurna simetris dengan bukaan sirip dorsal (punggung) ganda yang luar biasa lebar.",
                physicalTraits = "Pangkal sirip ekor ganda (double lobe) membagi ekor menjadi dua kipas setengah lingkaran.",
                colorPattern = "Biru royal metalik pekat menyeluruh di sekujur bodi dan sirip.",
                temperament = "Sangat percaya diri dan berani saat berhadapan dengan cermin.",
                geneticDiagnosis = "Gen double tail resesif, butuh penyeleksian bentuk tulang punggung lurus.",
                isFavorite = false,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.dt_royal_blue
            ),
            BettaFish(
                id = "giant_super_black",
                name = "Giant Super Black Melano",
                category = "Giant",
                grade = "Giant 7.0cm",
                rating = 5.0,
                price = 750000,
                volumeReq = "Soliter 7-10L",
                difficulty = "Kolektor",
                phIdeal = "6.8 - 7.4",
                tempIdeal = "27°C - 28°C",
                dietIdeal = "Pelet Formula Khusus & Pakan Hidup",
                originDesc = "Ukuran bodi raksasa mencapai 7 cm dengan warna hitam doff legam tanpa sedikitpun pantulan sisik metalik (melano gene).",
                physicalTraits = "Bodi sangat kekar, kepala pipih petarung kuat, sirip pendek proporsional.",
                colorPattern = "Hitam kelam 100% mirip batu arang tanpa warna lain.",
                temperament = "Tenang namun mematikan saat flaring, mental predator sejati.",
                geneticDiagnosis = "Galur Melano murni steril jantan unggulan.",
                isFavorite = true,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.giant_super_black
            ),
            BettaFish(
                id = "plakat_yellow_tiger",
                name = "Plakat Yellow Tiger Fancy",
                category = "Plakat",
                grade = "Grade A",
                rating = 4.7,
                price = 340000,
                volumeReq = "Soliter 3L",
                difficulty = "Pemula Ramah",
                phIdeal = "6.5 - 7.2",
                tempIdeal = "26°C - 28°C",
                dietIdeal = "Pelet Spirulina & Kutu Air",
                originDesc = "Warna dasar kuning lemon cerah bergaris loreng hitam tegas mirip corak loreng harimau rimba.",
                physicalTraits = "Bodi atletis, sirip rapi dengan bukaan anal fin yang sejajar.",
                colorPattern = "Kuning cerah menyala dengan loreng garis hitam marbel simetris.",
                temperament = "Lincah, selalu berenang ke permukaan saat pemilik mendekati wadah.",
                geneticDiagnosis = "Gen xantofore kuning kuat.",
                isFavorite = false,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.plakat_yellow_tiger
            ),
            BettaFish(
                id = "crowntail_blue_rim",
                name = "Crowntail King Blue Rim Mask",
                category = "Crowntail",
                grade = "Grade IBC Kontes",
                rating = 4.9,
                price = 420000,
                volumeReq = "Soliter 3.5L",
                difficulty = "Kontes",
                phIdeal = "6.8 - 7.2",
                tempIdeal = "27°C",
                dietIdeal = "Cacing Sutra Bersih & Pelet Halus",
                originDesc = "Inovasi langka galur serit cross ray dengan tubuh putih mutiara bersih berbalut duri sirip biru pekat berjarak rapi.",
                physicalTraits = "Duri sirip ekor membuka 180° menyerupai jarum kristal es.",
                colorPattern = "Tubuh putih marmer, sirip biru tua kontras.",
                temperament = "Aktif dan sangat peka terhadap perubahan intensitas cahaya soliter.",
                geneticDiagnosis = "Kombinasi gen blue rim dan ray crowntail yang sangat langka.",
                isFavorite = true,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.crowntail_blue_rim
            ),
            BettaFish(
                id = "hm_copper_alien",
                name = "Halfmoon Copper Alien Hybrid",
                category = "Halfmoon",
                grade = "Alien Hybrid",
                rating = 5.0,
                price = 520000,
                volumeReq = "Soliter 4L",
                difficulty = "Kolektor",
                phIdeal = "6.5 - 7.0",
                tempIdeal = "26°C - 27°C",
                dietIdeal = "Kutu Air Moina & Cacing Darah",
                originDesc = "Hasil kawin silang Betta splendens dengan cupang alam liar Betta mahachaiensis menghasilkan kilau tembaga metalik (copper).",
                physicalTraits = "Sirip setengah lingkaran 180° dengan pola jaring sisik menyerupai sisik ular reptil.",
                colorPattern = "Hijau tembaga berkilauan saat terkena sudut pencahayaan berbeda.",
                temperament = "Cerdik, gesit, dan memiliki insting berburu pakan hidup yang sangat tinggi.",
                geneticDiagnosis = "F1 Wild Hybrid hasil penangkaran steril terkontrol.",
                isFavorite = false,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.hm_copper_alien
            ),
            BettaFish(
                id = "dt_koi_multi",
                name = "Double Tail Plakat Koi Multicolor",
                category = "Double Tail",
                grade = "Grade A+",
                rating = 4.8,
                price = 360000,
                volumeReq = "Soliter 3L",
                difficulty = "Pemula Ramah",
                phIdeal = "6.5 - 7.2",
                tempIdeal = "26°C - 28°C",
                dietIdeal = "Pelet Butir Halus & Artemia",
                originDesc = "Ekor ganda simetris dengan sirip pendek petarung dan perpaduan 5 warna koi tradisional (merah, kuning, hitam, putih, oranye).",
                physicalTraits = "Dua ekor pendek sejajar, gerakan lincah dan cepat.",
                colorPattern = "Bintik marbel aneka warna layaknya ikan koi Kohaku dan Sanke.",
                temperament = "Ramah, nafsu makan stabil di berbagai kondisi air soliter.",
                geneticDiagnosis = "Mutasi marbel jumping genetik.",
                isFavorite = true,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.dt_koi_multi
            ),
            BettaFish(
                id = "giant_avatar_electric",
                name = "Giant Avatar Gordon Electric",
                category = "Giant",
                grade = "Grand Champion",
                rating = 5.0,
                price = 890000,
                volumeReq = "Soliter 8-10L",
                difficulty = "Kontes",
                phIdeal = "6.8 - 7.4",
                tempIdeal = "27°C",
                dietIdeal = "Pelet Monster & Pakan Alami",
                originDesc = "Koleksi paling dicari para penghobi kontes, berukuran raksasa 6.8 cm dengan corak Avatar elektrik neon pekat di bodi obsidian.",
                physicalTraits = "Ukuran bodi spektakuler dengan bukaan insang (operculum) sangat lebar dan menakutkan lawan.",
                colorPattern = "Hitam mutlak dengan taburan mutiara cyan elektrik menyala.",
                temperament = "Sangat dominan, berani mengintimidasi ikan lain di soliter sebelah.",
                geneticDiagnosis = "Galur Giant F5 stabil murni pemenang piala kontes.",
                isFavorite = false,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.giant_avatar_electric
            ),
            BettaFish(
                id = "plakat_super_gold",
                name = "Plakat Super Gold 24 Karat",
                category = "Plakat",
                grade = "Grade 24K Pure",
                rating = 4.9,
                price = 480000,
                volumeReq = "Soliter 3L",
                difficulty = "Kolektor",
                phIdeal = "6.5 - 7.2",
                tempIdeal = "26°C - 28°C",
                dietIdeal = "Pelet Gold & Cacing Sutra",
                originDesc = "Warna emas murni berkilau 24 karat di seluruh bodi dan sirip, tanpa bercak kotor.",
                physicalTraits = "Bodi padat berisi dengan kilau reflektif cermin emas di bawah pencahayaan LED.",
                colorPattern = "Kuning keemasan 24 karat berkilau mewah.",
                temperament = "Anggun, tenang, namun sigap saat waktu makan tiba.",
                geneticDiagnosis = "Galur pigmen emas murni selektif.",
                isFavorite = false,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.plakat_super_gold
            ),
            BettaFish(
                id = "hm_dumbo_lavender",
                name = "Halfmoon Dumbo Ear Lavender",
                category = "Halfmoon",
                grade = "Big Ear / Dumbo",
                rating = 4.9,
                price = 410000,
                volumeReq = "Soliter 5L",
                difficulty = "Menengah",
                phIdeal = "6.8 - 7.2",
                tempIdeal = "26°C - 27°C",
                dietIdeal = "Artemia & Pelet Premium",
                originDesc = "Memiliki sirip dada (pectoral fin) super lebar menyerupai telinga gajah Dumbo berwarna putih gading dan tubuh ungu lavender.",
                physicalTraits = "Sirip telinga mengembang lebar ke samping saat berenang, dipadu ekor 180°.",
                colorPattern = "Badan ungu lavender lembut dengan sirip dada putih salju kontras.",
                temperament = "Sangat atraktif, gerakannya menyerupai tarian di dalam air soliter.",
                geneticDiagnosis = "Gen sirip dumbo dominan generasi F3.",
                isFavorite = true,
                inCollection = false,
                collectionStatus = null,
                imageRes = R.drawable.hm_dumbo_lavender
            )
        )
    )
    val fishList: StateFlow<List<BettaFish>> = _fishList.asStateFlow()

    val educationArticles = listOf(
        EducationArticle(
            id = "alert_whitespot",
            title = "Pertolongan Pertama: White Spot (Ich) & Fin Rot Membusuk",
            category = "Penyakit",
            readTime = "3 mnt",
            summary = "Langkah karantina darurat dengan air garam 10g/L, naikkan suhu ke 29°C, dan gunakan methylene blue.",
            fullContent = "White Spot (Ich) dan Fin Rot (busuk sirip) merupakan dua penyakit paling umum akibat penurunan kualitas air atau perubahan suhu mendadak.\n\n" +
                    "Langkah Penanganan Darurat:\n" +
                    "1. Pisahkan ikan yang terinfeksi ke wadah karantina bersih berukuran 2-3 liter.\n" +
                    "2. Kuras 100% air lama, ganti dengan air endapan baru yang suhunya disamakan.\n" +
                    "3. Tambahkan garam ikan non-yodium sebanyak 1/2 sendok teh per 2 liter air.\n" +
                    "4. Teteskan Methylene Blue atau Acriflavine sesuai takaran (1-2 tetes) serta rendaman daun ketapang tua olahan.\n" +
                    "5. Jika tersedia heater, stabilkan suhu di angka 29°C selama 3-5 hari untuk memutus siklus parasit.\n" +
                    "6. Puasakan ikan pada hari pertama pengobatan agar amonia tidak naik, lalu berikan pakan hidup secukupnya mulai hari kedua.",
            isAlert = true
        ),
        EducationArticle(
            id = "art_1",
            title = "Cara Mengobati Fin Rot & Velvet Tanpa Merusak Sirip Halus",
            category = "Penyakit",
            readTime = "5 mnt",
            summary = "Metode isolasi dan rendaman ekstrak daun ketapang tua olahan fermentasi untuk regenerasi jaringan sirip.",
            fullContent = "Sirip cupang yang tipis seperti Halfmoon dan Crowntail sangat rentan rusak akibat obat kimia keras. Metode alami menjadi solusi paling aman untuk pemulihan jaringan sirip.\n\n" +
                    "Protokol Pengobatan Lembut:\n" +
                    "1. Siapkan ekstrak daun ketapang tua yang telah dicuci bersih dan dijemur kering agar tidak membawa kotoran.\n" +
                    "2. Rendam air hingga berwarna cokelat keemasan (air teh) — zat tanin di dalamnya bersifat antibakteri alami dan mempertebal selaput lendir ikan.\n" +
                    "3. Khusus untuk infeksi Velvet (debu emas), tutup dinding soliter menggunakan kain gelap (blackout) karena parasit Oodinium bergantung pada cahaya untuk bertahan hidup.\n" +
                    "4. Lakukan penggantian air sebanyak 50% setiap 2 hari sekali sampai ujung sirip kembali memutih bening (tanda pertumbuhan jaringan baru).",
            isAlert = false
        ),
        EducationArticle(
            id = "art_2",
            title = "Siklus Pemijahan: Perjodohan hingga Burayak Umur 15 Hari",
            category = "Budidaya",
            readTime = "7 mnt",
            summary = "Langkah pengkondisian pakan jantan betina, pembuatan sarang busa, hingga pemberian infusoria.",
            fullContent = "Keberhasilan budidaya ikan cupang dimulai dari kesiapan kedua indukan dan kestabilan lingkungan pemijahan.\n\n" +
                    "Ringkasan Siklus Pemijahan:\n" +
                    "• Hari 1–7 (Kondisioning): Pisahkan jantan dan betina namun dekatkan wadah agar saling melihat. Beri pakan jentik nyamuk atau kutu air bergizi.\n" +
                    "• Hari 8–9 (Penjodohan): Siapkan lubuk pemijahan dengan air ketinggian 12-15 cm, tambahkan daun ketapang dan plastik bening mengapung. Masukkan jantan terlebih dahulu, lalu masukkan betina ke dalam botol transparan.\n" +
                    "• Hari 10 (Pemijahan): Setelah jantan membuat sarang busa tebal, lepaskan betina di sore hari. Angkat betina segera setelah bertelur agar tidak diserang.\n" +
                    "• Hari 11–25 (Perawatan Burayak): Telur menetas dalam 36 jam. Beri Infusoria pada hari ke-4 saat burayak mulai berenang horizontal, lalu ganti ke Artemia atau kutu air saring mulai hari ke-7.",
            isAlert = false
        ),
        EducationArticle(
            id = "art_3",
            title = "Perbedaan Karakteristik Anatomi Cupang Jantan vs Betina",
            category = "Genetika",
            readTime = "4 mnt",
            summary = "Mengenali egg spot (bintik telur putih), panjang ventral fin, serta bukaan membran operculum.",
            fullContent = "Membedakan jenis kelamin cupang muda — khususnya pada galur Plakat berekor pendek — membutuhkan pengamatan detail pada beberapa titik anatomi utama.\n\n" +
                    "Ciri Utama Cupang Jantan:\n" +
                    "• Bentuk tubuh lebih ramping memanjang dengan warna cenderung lebih cerah mencolok.\n" +
                    "• Sirip perut (dasi/ventral fin) tumbuh lebih panjang dan meruncing.\n" +
                    "• Saat bercermin (flaring), jubah insang (operculum) membuka sangat lebar memanjang ke bawah.\n\n" +
                    "Ciri Utama Cupang Betina:\n" +
                    "• Perut terlihat lebih membulat gemuk terutama bila sudah matang telur.\n" +
                    "• Memiliki 'Egg Spot': bintik putih kecil seperti sebutir garam di bagian bawah perut di antara pangkal sirip ventral dan anal.\n" +
                    "• Pada beberapa betina dewasa terlihat garis vertikal samar (breeding stripes) saat siap kawin.",
            isAlert = false
        ),
        EducationArticle(
            id = "art_4",
            title = "Panduan Infusoria & Kutu Air: Pakan Hidup Pertama Burayak",
            category = "Nutrisi",
            readTime = "6 mnt",
            summary = "Kultur mandiri mikroorganisme air kolam untuk pertumbuhan maksimal burayak usia kritis 3-10 hari.",
            fullContent = "Penyebab utama kematian massal burayak usia 4–7 hari adalah ketiadaan pakan berukuran mikro yang muat di mulut burayak.\n\n" +
                    "Cara Kultur Infusoria Praktis di Rumah:\n" +
                    "1. Gunakan toples kaca bening berisi air kolam atau air bekas endapan ikan.\n" +
                    "2. Masukkan 1 lembar daun kubis/selada yang telah diseduh air panas atau kulit pisang kering secukupnya.\n" +
                    "3. Tutup dengan kain kasa agar tidak dimasuki nyamuk, simpan di tempat teduh berudara baik.\n" +
                    "4. Dalam 3–4 hari, air akan keruh keputihan lalu jernih kembali dengan ribuan mikroorganisme bergerak halus.\n" +
                    "5. Ambil air lapisan atas menggunakan pipet dan teteskan perlahan ke area burayak sebanyak 2 kali sehari secukupnya.",
            isAlert = false
        )
    )

    fun addToCollection(fishId: String) {
        _fishList.update { list ->
            val updated = list.map { fish ->
                if (fish.id == fishId) fish.copy(inCollection = true, collectionStatus = "Sehat") else fish
            }
            saveUserSelections(updated)
            updated
        }
    }

    fun removeFromCollection(fishId: String) {
        _fishList.update { list ->
            val updated = list.map { fish ->
                if (fish.id == fishId) fish.copy(inCollection = false, collectionStatus = null) else fish
            }
            saveUserSelections(updated)
            updated
        }
    }

    fun clearCollection() {
        _fishList.update { list ->
            val updated = list.map { fish ->
                fish.copy(inCollection = false, isFavorite = false, collectionStatus = null)
            }
            saveUserSelections(updated)
            updated
        }
    }

    fun toggleFavorite(fishId: String) {
        _fishList.update { list ->
            val updated = list.map { fish ->
                if (fish.id == fishId) fish.copy(isFavorite = !fish.isFavorite) else fish
            }
            saveUserSelections(updated)
            updated
        }
    }

    private fun saveUserSelections(list: List<BettaFish>) {
        val collectionIds = list.filter { it.inCollection }.map { it.id }.toHashSet()
        val favoriteIds = list.filter { it.isFavorite }.map { it.id }.toHashSet()
        prefs?.edit()
            ?.putStringSet(KEY_COLLECTION_IDS, collectionIds)
            ?.putStringSet(KEY_FAVORITE_IDS, favoriteIds)
            ?.commit() // Simpan sinkron ke storage agar aman dari force close
    }

    private val _currentUser = MutableStateFlow<UserProfile?>(
        UserProfile(
            username = "Aquarist BettaCare",
            registryId = "BC-OFFLINE-2026",
            memberTier = "Aquarist Offline",
            avatarEmoji = "🐠"
        )
    )
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    fun updateUsername(newName: String) {
        val clean = newName.trim()
        if (clean.isNotBlank()) {
            _currentUser.update { current ->
                current?.copy(username = clean)
            }
            prefs?.edit()?.putString(KEY_USERNAME, clean)?.apply()
        }
    }

    private val _diseaseList = MutableStateFlow(
        listOf(
            DiseaseInfo(
                id = "fin_rot",
                name = "Fin Rot / Busuk Sirip",
                pathogen = "Bakteri Aeromonas / Pseudomonas / Jamur Saprolegnia",
                symptoms = listOf(
                    "Ujung sirip ekor menghitam atau memerah dan tampak sobek",
                    "Sirip menyusut dan rontok bertahap",
                    "Ikan malas bergerak dan nafsu makan menurun"
                ),
                treatment = "Karantina di soliter bersih. Kuras air 100%, berikan garam ikan 1 sendok teh per 3 liter air + ekstrak daun ketapang tua olahan (air cokelat pekat). Jika parah, gunakan Blitz Ich / Acriflavine 1-2 tetes.",
                medication = "Acriflavine, Garam Ikan Non-Yodium, Daun Ketapang Laut Olahan",
                prevention = "Ganti air 30-50% setiap 3-4 hari, jangan biarkan kotoran dan sisa pakan mengendap di dasar soliter."
            ),
            DiseaseInfo(
                id = "white_spot",
                name = "White Spot / Ich (Bintik Putih)",
                pathogen = "Parasit Protozoa Ichthyophthirius multifiliis",
                symptoms = listOf(
                    "Bintik-bintik putih menyerupai taburan garam di badan dan sirip",
                    "Ikan sering menggesekkan badan ke dinding kaca soliter (flashing)",
                    "Sirip menguncup (clamped fins)"
                ),
                treatment = "Naikkan suhu air soliter menjadi 29-30°C menggunakan heater mini untuk mempercepat siklus hidup parasit. Tambahkan Methylene Blue 2 tetes per liter + garam ikan. Lakukan pergantian air 50% setiap 24 jam.",
                medication = "Methylene Blue, Heater 30°C, Garam Ikan",
                prevention = "Hindari perubahan suhu air mendadak saat pergantian air (water change)."
            ),
            DiseaseInfo(
                id = "velvet",
                name = "Velvet Disease (Karat / Debu Emas)",
                pathogen = "Parasit Oodinium pilularis (Dinoflagellata)",
                symptoms = listOf(
                    "Lapisan debu halus berwarna kuning emas atau karat terlihat saat disorot senter di ruangan gelap",
                    "Ikan kesulitan bernapas di permukaan air",
                    "Mata sayu dan sirip kuncup total"
                ),
                treatment = "Tutup wadah karantina agar gelap total (parasit membutuhkan cahaya untuk fotosintesis). Berikan Copper Sulfate (tembaga sulfat) atau kombinasi Acriflavine + garam ikan. Pertahankan suhu 28-29°C.",
                medication = "Copper Sulfate, Acriflavine, Penutupan Gelap (Blackout)",
                prevention = "Karantina pakan hidup dari alam (jentik/cacing) sebelum diberikan ke cupang."
            ),
            DiseaseInfo(
                id = "dropsy",
                name = "Dropsy / Sisik Nanas",
                pathogen = "Infeksi Bakteri Internal Organ (Gagal Ginjal)",
                symptoms = listOf(
                    "Perut membuncit keras dan sisik di seluruh badan terangkat keluar menyerupai kulit buah nanas",
                    "Mata tampak menonjol keluar (pop eye)",
                    "Ikan pasif di dasar atau permukaan tanpa nafsu makan"
                ),
                treatment = "Penyakit kritis. Pindahkan ke wadah dangkal dengan air rendaman garam Epsom (Magnesium Sulfat) 1/2 sdt per liter untuk mengurangi retensi cairan tubuh. Berikan antibiotik internal seperti Kanamycin atau Metronidazole.",
                medication = "Garam Epsom, Kanamycin / Metronidazole",
                prevention = "Jangan memberi pakan hidup kotor atau overfeeding pakan kering berkualitas rendah."
            )
        )
    )
    val diseaseList: StateFlow<List<DiseaseInfo>> = _diseaseList.asStateFlow()

    private val _breedingGuideList = MutableStateFlow(
        listOf(
            BreedingStageInfo(
                stage = 1,
                title = "Kondisioning Indukan (Hari 1-7)",
                duration = "7 Hari",
                action = "Pisahkan jantan dan betina di wadah berdampingan agar saling melihat (penjodohan visual). Berikan pakan hidup berprotein tinggi (jentik nyamuk / kutu air) 2-3 kali sehari.",
                notes = "Pastikan betina sudah memiliki bintik putih telur (egg spot) di bawah perut dan perut membulat penuh telur."
            ),
            BreedingStageInfo(
                stage = 2,
                title = "Penyatuan & Pembuatan Sarang Busa (Hari 8-9)",
                duration = "24-48 Jam",
                action = "Siapkan wadah pemijahan dengan ketinggian air 10-15 cm, beri daun ketapang atau potongan plastik bening di permukaan air sebagai tempat jantan membuat sarang busa (bubble nest). Masukkan jantan, lalu masukkan betina di dalam botol kaca transparan.",
                notes = "Setelah jantan selesai membuat busa tebal dan menampilkan tarian kawin, lepaskan betina sore hari."
            ),
            BreedingStageInfo(
                stage = 3,
                title = "Proses Pemijahan & Pengambilan Betina (Hari 10)",
                duration = "3-6 Jam",
                action = "Jantan akan melingkari tubuh betina di bawah sarang busa (nuptial embrace). Telur yang keluar akan dipungut jantan dan diletakkan ke dalam sarang busa. Setelah selesai, angkat indukan betina perlahan.",
                notes = "Biarkan indukan jantan sendiri menjaga telur sampai menetas. Jangan ganggu wadah."
            ),
            BreedingStageInfo(
                stage = 4,
                title = "Perawatan Burayak (Hari 11-30)",
                duration = "20 Hari",
                action = "Telur menetas dalam 24-36 jam. Pada usia 1-3 hari burayak masih memiliki kuning telur (yolk sac). Di hari ke-4, berikan pakan mikro seperti infusoria atau air hijau (green water). Di hari ke-7 mulai berikan Artemia nauplii.",
                notes = "Angkat indukan jantan saat burayak sudah bisa berenang bebas horizontal (hari ke-5)."
            )
        )
    )
    val breedingGuideList: StateFlow<List<BreedingStageInfo>> = _breedingGuideList.asStateFlow()

    fun loadFromJson(context: Context) {
        try {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedCollections = prefs?.getStringSet(KEY_COLLECTION_IDS, emptySet()) ?: emptySet()
            val savedFavorites = prefs?.getStringSet(KEY_FAVORITE_IDS, emptySet()) ?: emptySet()
            val savedUsername = prefs?.getString(KEY_USERNAME, null)

            if (!savedUsername.isNullOrBlank()) {
                _currentUser.update { it?.copy(username = savedUsername) }
            }

            val loaded = BettaJsonLoader.loadSpecies(context)
            val baseList = if (loaded.isNotEmpty()) loaded else _fishList.value
            _fishList.value = baseList.map { fish ->
                val inCol = savedCollections.contains(fish.id)
                val isFav = savedFavorites.contains(fish.id)
                fish.copy(
                    inCollection = inCol,
                    isFavorite = isFav,
                    collectionStatus = if (inCol) "Sehat" else null
                )
            }

            val diseases = BettaJsonLoader.loadDiseases(context)
            if (diseases.isNotEmpty()) {
                _diseaseList.value = diseases
            }
            val breeding = BettaJsonLoader.loadBreedingGuide(context)
            if (breeding.isNotEmpty()) {
                _breedingGuideList.value = breeding
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
