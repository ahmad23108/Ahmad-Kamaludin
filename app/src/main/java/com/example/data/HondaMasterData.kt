package com.example.data

object HondaMasterData {

    val symptomCategories: List<String> = listOf(
        "Mesin & Injeksi",
        "Stater & Kelistrikan",
        "CVT/Transmisi/Rantai",
        "Pendingin/Radiator",
        "Rem & Kaki-Kaki",
        "Smart Key & ISS"
    )

    val motorFilters: List<String> = listOf("Semua", "Matic", "Bebek", "Sport")

    val historyFilters: List<String> = listOf(
        "Semua",
        "Servis",
        "Diagnosa Suara",
        "Diagnosa Kerusakan"
    )

    val voiceExamples: List<String> = listOf(
        "Motor Vario 160 saya gredek pas angkatan awal dan tarikan berat",
        "Beat ESP susah distarter pagi hari lampu kuning kedip 12 kali",
        "PCX 160 mesin cepat panas dan air radiator cepat habis",
        "Supra X 125 brebet pas hujan dan knalpot nembak"
    )

    val models: List<HondaModel> = listOf(
        HondaModel("beat", "Honda BeAT (FI/eSP)", listOf("beat", "bit", "beat esp", "beat fi"), "Matic", "109,5 cc SOHC eSP", "Udara", "CVT", "0,65 L", smartKey = false, iss = true),
        HondaModel("scoopy", "Honda Scoopy (FI/eSP)", listOf("scoopy", "skupi"), "Matic", "109,5 cc SOHC eSP", "Udara", "CVT", "0,65 L", smartKey = true, iss = true),
        HondaModel("genio", "Honda Genio (eSP)", listOf("genio"), "Matic", "109,5 cc SOHC eSP", "Udara", "CVT", "0,65 L", smartKey = false, iss = true),
        HondaModel("vario125", "Honda Vario 125 (eSP)", listOf("vario 125", "vario125"), "Matic", "124,8 cc SOHC eSP", "Cairan", "CVT", "0,8 L", smartKey = true, iss = true),
        HondaModel("vario160", "Honda Vario 160 (eSP+)", listOf("vario 160", "vario160", "vario"), "Matic", "156,9 cc 4V eSP+", "Cairan", "CVT", "0,8 L", smartKey = true, iss = true),
        HondaModel("pcx160", "Honda PCX 160 (eSP+)", listOf("pcx", "pcx 160", "pcx160"), "Matic", "156,9 cc 4V eSP+", "Cairan", "CVT", "0,8 L", smartKey = true, iss = true),
        HondaModel("adv160", "Honda ADV 160 (eSP+)", listOf("adv", "adv 160", "adv160"), "Matic", "156,9 cc 4V eSP+", "Cairan", "CVT", "0,8 L", smartKey = true, iss = true),
        HondaModel("stylo160", "Honda Stylo 160 (eSP+)", listOf("stylo", "stylo 160", "stylo160"), "Matic", "156,9 cc 4V eSP+", "Cairan", "CVT", "0,8 L", smartKey = true, iss = true),
        HondaModel("revox", "Honda Revo X / Fit (PGM-FI)", listOf("revo", "revo x", "revo fit"), "Bebek", "109,17 cc SOHC PGM-FI", "Udara", "Manual", "0,8 L", smartKey = false, iss = false),
        HondaModel("suprax125", "Honda Supra X 125 FI", listOf("supra x", "supra 125", "supra"), "Bebek", "124,89 cc SOHC PGM-FI", "Udara", "Manual", "0,7 L", smartKey = false, iss = false),
        HondaModel("supragtr150", "Honda Supra GTR 150", listOf("gtr", "supra gtr", "gtr 150"), "Bebek", "149,16 cc DOHC 6-Speed", "Cairan", "Manual", "1,1 L", smartKey = false, iss = false),
        HondaModel("cb150r", "Honda CB150R StreetFire", listOf("cb150r", "cb 150", "streetfire"), "Sport", "149,16 cc DOHC 6-Speed", "Cairan", "Manual", "1,1 L", smartKey = false, iss = false),
        HondaModel("cbr150r", "Honda CBR150R", listOf("cbr150r", "cbr 150", "cbr"), "Sport", "149,16 cc DOHC 6-Speed", "Cairan", "Manual", "1,1 L", smartKey = false, iss = false),
        HondaModel("crf150l", "Honda CRF150L", listOf("crf", "crf 150", "crf150l"), "Sport", "149,15 cc SOHC 5-Speed", "Udara", "Manual", "1,0 L", smartKey = false, iss = false)
    )

    val symptoms: List<Symptom> = listOf(
        Symptom(
            id = "cvt-gredek",
            title = "Gredek / Getar di Tarikan Awal (CVT)",
            category = "CVT/Transmisi/Rantai",
            severity = Severity.SEDANG,
            applyTo = { it.category == "Matic" },
            keywords = listOf("gredek", "getar", "tarikan awal", "angkatan awal", "cvt", "kampas ganda", "mangkok"),
            causes = listOf("Kampas ganda & mangkok kopling kotor penuh debu", "Mangkok kopling gosong/bergaris", "Roller CVT sudah peyang atau aus", "Per centrik lemah"),
            selfCheck = listOf("Amati apakah getaran hanya muncul di RPM rendah (0–20 km/jam).", "Hindari menahan gas dan rem secara bersamaan saat macet."),
            ahassAction = listOf("Bongkar dan bersihkan seluruh area CVT dari debu.", "Amplaskan ringan/ganti kampas ganda & mangkok bila sudah gosong.", "Periksa keausan roller dan beri grease khusus CVT secukupnya.")
        ),
        Symptom(
            id = "vbelt-bunyi",
            title = "V-Belt Bunyi Berdecit / Berisik",
            category = "CVT/Transmisi/Rantai",
            severity = Severity.SEDANG,
            applyTo = { it.category == "Matic" },
            keywords = listOf("vbelt", "v-belt", "berisik", "bunyi", "decit", "cvt", "putus"),
            causes = listOf("V-Belt sudah retak/getas melewati usia pakai (±24.000 km)", "V-Belt terkena rembesan oli dari sil kruk as/gardan", "Slider piece rumah roller aus"),
            selfCheck = listOf("Catat jarak tempuh terakhir ganti V-Belt.", "Cek apakah ada bekas oli menetes di bawah cover CVT."),
            ahassAction = listOf("Bongkar CVT dan cek kelenturan serta keretakan V-Belt.", "Ganti V-Belt set dengan roller & slider piece bila sudah retak.", "Ganti sil kruk as jika ditemukan kebocoran oli.")
        ),
        Symptom(
            id = "oli-gardan-bocor",
            title = "Suara Dengung dari Belakang / Oli Gardan",
            category = "CVT/Transmisi/Rantai",
            severity = Severity.KRITIS,
            safetyWarning = "Jangan teruskan perjalanan jarak jauh bila gardan mendengung keras agar gigi rasio tidak rontok.",
            applyTo = { it.category == "Matic" },
            keywords = listOf("gardan", "dengung", "oli gardan", "belakang", "bocor", "rembes", "bearing"),
            causes = listOf("Oli gardan kering atau tercampur air hujan", "Bearing roda belakang / as puli aus", "Rasio gigi gardan aus karena telat ganti oli"),
            selfCheck = listOf("Cek kolong belakang motor apakah ada rembesan oli.", "Pastikan selang pernapasan gardan tidak lepas/robek."),
            ahassAction = listOf("Kuras oli gardan (cek apakah warnanya putih susu tanda kemasukan air).", "Ganti bearing rasio/roda yang oblak dan isi oli gardan baru sesuai takaran.")
        ),
        Symptom(
            id = "rantai-kendor",
            title = "Rantai Kendor, Berisik atau Terasa Hentakan",
            category = "CVT/Transmisi/Rantai",
            severity = Severity.SEDANG,
            applyTo = { it.category == "Bebek" || it.category == "Sport" },
            keywords = listOf("rantai", "gir", "gear", "kendor", "berisik", "hentakan", "bunyi"),
            causes = listOf("Jarak main rantai melebihi standar (25–35 mm)", "Rantai kering kurang pelumas", "Mata gir sudah runcing/aus tidak merata"),
            selfCheck = listOf("Standar tengah motor, tekan rantai ke atas dan bawah untuk cek jarak mainnya.", "Bersihkan kotoran dan semprotkan chain lube tiap 500–1.000 km."),
            ahassAction = listOf("Setel ulang kekencangan rantai dan kelurusan roda belakang.", "Ganti 1 set rantai & gir (gear set) bila mata gir sudah runcing.")
        ),
        Symptom(
            id = "kopling-selip",
            title = "Kopling Selip / Tarikan Mesin Ngempos",
            category = "CVT/Transmisi/Rantai",
            severity = Severity.SEDANG,
            applyTo = { it.category == "Bebek" || it.category == "Sport" },
            keywords = listOf("kopling", "selip", "berat", "ngempos", "kampas kopling"),
            causes = listOf("Setelan kabel kopling terlalu rapat", "Kampas kopling aus atau gosong", "Per kopling melemah / oli tidak sesuai JASO MA"),
            selfCheck = listOf("Periksa jarak main bebas tuas kopling (ideal 10–20 mm).", "Pastikan memakai oli JASO MA/MA2 untuk motor kopling basah."),
            ahassAction = listOf("Setel ulang kabel kopling.", "Bongkar bak kopling untuk mengecek ketebalan kampas & pelat gesek.")
        ),
        Symptom(
            id = "overheat-radiator",
            title = "Mesin Overheat / Indikator Suhu Merah Menyala",
            category = "Pendingin/Radiator",
            severity = Severity.KRITIS,
            safetyWarning = "BAHAYA! Segera menepi dan matikan mesin. JANGAN membuka tutup radiator saat mesin masih panas.",
            applyTo = { it.cooling == "Cairan" },
            keywords = listOf("radiator", "overheat", "panas", "suhu", "merah", "coolant", "kipas", "habis"),
            causes = listOf("Air radiator (coolant) habis atau bocor", "Kipas radiator macet / sensor ECT bermasalah", "Thermostat macet tertutup", "Kisi-kisi radiator tertutup lumpur tebal"),
            selfCheck = listOf("Setelah mesin benar-benar dingin, cek ketinggian coolant di tabung reservoir.", "Bersihkan lumpur di kisi radiator dengan semprotan air lembut."),
            ahassAction = listOf("Lakukan bleeding udara palsu di sistem pendingin.", "Uji kerja kipas radiator, thermostat, dan sensor ECT.", "Periksa kebocoran pada sil waterpump atau selang radiator.")
        ),
        Symptom(
            id = "smartkey-gagal",
            title = "Smart Key (Keyless) Tidak Terdeteksi",
            category = "Smart Key & ISS",
            severity = Severity.SEDANG,
            applyTo = { it.smartKey },
            keywords = listOf("smart key", "keyless", "remote", "baterai", "knob", "tidak terdeteksi"),
            causes = listOf("Baterai remote fob lemah atau habis (CR2032)", "Interferensi sinyal", "Aki motor lemah"),
            selfCheck = listOf("Pastikan lampu LED di remote menyala hijau.", "Ganti baterai remote CR2032 baru.", "Gunakan Emergency ID Tag bila darurat."),
            ahassAction = listOf("Periksa tegangan aki motor dan soket receiver Smart Key.")
        ),
        Symptom(
            id = "iss-tidak-aktif",
            title = "Idling Stop System (ISS) Tidak Aktif",
            category = "Smart Key & ISS",
            severity = Severity.RINGAN,
            applyTo = { it.iss },
            keywords = listOf("iss", "idling stop", "mati otomatis", "aki", "indikator"),
            causes = listOf("Saklar ISS posisi OFF", "Suhu mesin belum mencapai ±60°C", "Tegangan aki di bawah standar"),
            selfCheck = listOf("Pastikan saklar ISS di stang kanan dalam posisi ON.", "Jalankan motor minimal 10 km/jam agar suhu mesin tercapai."),
            ahassAction = listOf("Ukur tegangan & kesehatan aki dengan battery tester.")
        ),
        Symptom(
            id = "sulit-starter",
            title = "Sulit Distarter / Aki Soak / Susah Nyala",
            category = "Stater & Kelistrikan",
            severity = Severity.SEDANG,
            applyTo = { true },
            keywords = listOf("starter", "stater", "aki", "soak", "tekor", "susah nyala", "mogok", "pagi", "mati", "klik"),
            causes = listOf("Tegangan aki turun di bawah 12,4 Volt", "Switch rem belakang/depan kotor", "Kiprok bermasalah tidak mengisi aki", "Busi basah/kotor"),
            selfCheck = listOf("Cek nyala lampu depan & bunyi klakson; bila redup/pelan berarti aki soak.", "Tarik penuh tuas rem kiri atau kanan sambil menekan tombol starter."),
            ahassAction = listOf("Cek beban pengisian spul dan kiprok menggunakan multimeter.", "Setrum ulang atau ganti aki (GTZ5S/GTZ6V sesuai model).")
        ),
        Symptom(
            id = "mesin-brebet",
            title = "Mesin Brebet, Nembak, Ngempos & Tarikan Berat",
            category = "Mesin & Injeksi",
            severity = Severity.SEDANG,
            applyTo = { true },
            keywords = listOf("brebet", "nembak", "ngempos", "tersendat", "injeksi", "busi", "filter", "berat", "hujan", "mogok"),
            causes = listOf("Busi aus/kotor atau kop busi kemasukan air (saat hujan)", "Filter udara tersumbat debu tebal", "Injektor / throttle body kotor", "Tekanan pompa bensin (fuel pump) melemah"),
            selfCheck = listOf("Periksa kop busi bila brebet muncul saat hujan.", "Cek apakah lampu MIL kuning berkedip di spidometer."),
            ahassAction = listOf("Bersihkan throttle body & infus injektor.", "Ganti busi dan filter udara (JANGAN disemprot angin bertekanan tinggi).", "Ukur tekanan fuel pump (standar ±294 kPa).")
        ),
        Symptom(
            id = "asap-knalpot",
            title = "Knalpot Keluar Asap Putih / Hitam (Ngebul)",
            category = "Mesin & Injeksi",
            severity = Severity.KRITIS,
            safetyWarning = "Asap putih tebal tanda oli ikut terbakar. Segera cek volume oli agar mesin tidak macet (ngejim)!",
            applyTo = { true },
            keywords = listOf("asap", "knalpot", "putih", "hitam", "oli", "ngebul", "boros"),
            causes = listOf("Asap putih: ring piston aus atau sil klep bocor", "Asap hitam: campuran BBM terlalu boros"),
            selfCheck = listOf("Cek dipstick oli; jika oli cepat berkurang dan asap putih berbau sangit, segera ke bengkel."),
            ahassAction = listOf("Uji kompresi silinder & top overhaul bila asap putih.", "Diagnosa injeksi dengan HDS untuk asap hitam.")
        ),
        Symptom(
            id = "lampu-klakson-mati",
            title = "Lampu Redup / Klakson Mati / Kelistrikan Drop",
            category = "Stater & Kelistrikan",
            severity = Severity.RINGAN,
            applyTo = { true },
            keywords = listOf("lampu", "klakson", "redup", "kelistrikan", "drop", "sekring", "putus", "mati"),
            causes = listOf("Sekring (fuse) putus", "Kabel massa berkarat atau longgar", "Kiprok lemah"),
            selfCheck = listOf("Cek kotak sekring dekat aki.", "Lepas sementara aksesori non-standar."),
            ahassAction = listOf("Ukur tegangan pengisian di RPM 5.000 (ideal 13,5 – 14,8 V).")
        ),
        Symptom(
            id = "rem-bunyi",
            title = "Rem Bunyi Berdecit / Kurang Pakem / Blong",
            category = "Rem & Kaki-Kaki",
            severity = Severity.KRITIS,
            safetyWarning = "Sistem rem vital untuk keselamatan. Jangan tunda penggantian bila kampas rem sudah tipis!",
            applyTo = { true },
            keywords = listOf("rem", "bunyi", "decit", "pakem", "kampas", "cakram", "blong"),
            causes = listOf("Kampas rem aus/habis atau kotor", "Piringan cakram bergelombang", "Minyak rem kotor / kemasukan angin palsu"),
            selfCheck = listOf("Intip ketebalan kampas rem cakram dari celah kaliper (ganti jika < 2 mm)."),
            ahassAction = listOf("Bersihkan kaliper & kampas rem, ganti bila tipis.", "Kuras dan bleeding minyak rem DOT 3/4 setiap 2 tahun.")
        ),
        Symptom(
            id = "komsteer-oblak",
            title = "Setang / Komstir Goyang & Ban / Velg Oleng",
            category = "Rem & Kaki-Kaki",
            severity = Severity.SEDANG,
            applyTo = { true },
            keywords = listOf("ban", "velg", "oleng", "goyang", "komstir", "komsteer", "oblak", "setang", "kaki"),
            causes = listOf("Tekanan angin ban kurang", "Bearing komstir aus/kendur", "Laher (bearing) roda oblak atau velg penyok"),
            selfCheck = listOf("Cek tekanan angin ban (Depan 29 psi, Belakang 33 psi).", "Standar tengah motor, goyangkan ban ke kiri-kanan untuk cek laher."),
            ahassAction = listOf("Setel ulang atau ganti 1 set komstir.", "Ganti bearing roda yang aus / press velg.")
        )
    )

    val milCodes: List<MilCode> = listOf(
        MilCode(1, "Sensor MAP", "Manifold Absolute Pressure (tekanan udara intake)", "Mesin sulit hidup, langsam tidak stabil, bensin boros.", "Cek soket sensor MAP/TP & pastikan kabel tidak putus."),
        MilCode(7, "Sensor EOT / ECT", "Engine Oil / Coolant Temperature (suhu mesin)", "Sulit starter saat dingin, kipas radiator nyala terus.", "Periksa soket & kabel sensor suhu di blok silinder / thermostat."),
        MilCode(8, "Sensor TP", "Throttle Position (posisi bukaan gas)", "Akselerasi tersendat/brebet, tenaga drop.", "Bersihkan throttle body & periksa soket sensor TP."),
        MilCode(9, "Sensor IAT", "Intake Air Temperature (suhu udara masuk)", "Campuran BBM kurang akurat saat suhu berubah.", "Periksa konektor sensor IAT pada box filter udara."),
        MilCode(11, "Sensor VS", "Vehicle Speed (kecepatan kendaraan)", "Spidometer mati, ISS tidak aktif.", "Cek kabel sensor kecepatan di area gir/roda."),
        MilCode(12, "Injektor", "Sistem pengabutan bahan bakar", "Mesin mati mendadak atau pincang/brebet parah.", "Cek soket injektor, tekanan fuel pump, dan bersihkan injektor."),
        MilCode(21, "Sensor O2", "Oxygen Sensor di leher knalpot", "Konsumsi BBM boros, emisi naik.", "Cek kabel sensor O2 di knalpot apakah putus/terbakar."),
        MilCode(29, "IACV / FIDV", "Idle Air Control Valve (katup stasioner)", "Langsam tinggi atau mudah mati saat gas ditutup.", "Bersihkan ruang katup IACV pada throttle body & reset ECM."),
        MilCode(33, "ECM EEPROM", "Memori internal modul ECM/ECU", "Kinerja injeksi tidak optimal.", "Lakukan reset ECM; bila tetap muncul cek di AHASS dengan HDS."),
        MilCode(52, "Sensor CKP", "Crankshaft Position Sensor (putaran mesin)", "Motor mati total tidak bisa distarter.", "Periksa jalur kabel CKP dari area magnet."),
        MilCode(54, "Bank Angle Sensor", "Sensor sudut kemiringan motor", "Mesin mati otomatis bila motor rebah/jatuh.", "Tegakkan motor, putar kunci OFF lalu ON kembali."),
        MilCode(67, "Sensor O2 (Tipe Baru)", "Heated Oxygen Sensor (beberapa model eSP+)", "Indikator MIL menyala, konsumsi BBM berubah.", "Cek soket & kabel sensor O2 serta lakukan reset ECM.")
    )

    fun modelById(id: String): HondaModel = models.find { it.id == id } ?: models.first()

    fun symptomsFor(model: HondaModel): List<Symptom> = symptoms.filter { it.applyTo(model) }

    fun symptomById(id: String): Symptom? = symptoms.find { it.id == id }

    fun milByCode(code: Int): MilCode? = milCodes.find { it.code == code }
}
