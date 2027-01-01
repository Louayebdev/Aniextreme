package eu.kanade.tachiyomi.animeextension.all.extremeiptv

private var passed = 0
private fun check(name: String, cond: Boolean) {
    if (!cond) throw AssertionError("FAIL: $name")
    passed++; println("ok - $name")
}

fun main() {
    // Duplicate normalization / grouping keys
    check("4K and HD variants group together",
        TitleNormalizer.groupKey("Dune Part Two (2024) 4K MULTISUB", false) ==
            TitleNormalizer.groupKey("Dune Part Two 2024 [HD] VF", false))
    check("different years do not group",
        TitleNormalizer.groupKey("Dune (1984) HD", false) !=
            TitleNormalizer.groupKey("Dune (2021) HD", false))
    check("movie and series do not group",
        TitleNormalizer.groupKey("Fargo (2014)", false) !=
            TitleNormalizer.groupKey("Fargo (2014)", true))
    check("accents normalized",
        TitleNormalizer.normalize("Amélie (2001) VOSTFR") == "amelie")
    check("clean display keeps title+year",
        TitleNormalizer.cleanDisplay("Dune Part Two (2024) [4K] MULTISUB").contains("Dune Part Two"))
    check("variant label shows quality+format",
        TitleNormalizer.variantLabel("Movie 4K MULTISUB", "mkv") == "4K • MULTISUB • mkv")
    check("variant label standard fallback",
        TitleNormalizer.variantLabel("Movie", null) == "Standard")

    // Fuzzy search ranking
    val titles = listOf("dune part two", "dune", "the dark knight", "dark waters")
        .map { TitleNormalizer.normalize(it) }
    val added = listOf(100L, 50L, 200L, 300L)
    check("exact beats prefix", FuzzySearch.rank("dune", titles, added).first() == 1)
    check("prefix match found", FuzzySearch.rank("dark", titles, added).isNotEmpty())
    check("typo tolerated", FuzzySearch.rank("knigth", titles, added).contains(2))
    check("no match empty", FuzzySearch.rank("zzzzqq", titles, added).isEmpty())
    check("token search", FuzzySearch.rank("part two", titles, added).first() == 0)

    // PIN hash/verify
    val hash = PinLogic.hash("1234", "salt1")
    check("pin verifies", PinLogic.verify("1234", "salt1", hash))
    check("wrong pin rejected", !PinLogic.verify("9999", "salt1", hash))
    check("pin not stored plaintext", hash != "1234" && hash.length == 64)
    check("pin validity", PinLogic.isValidPin("1234") && !PinLogic.isValidPin("12") && !PinLogic.isValidPin("abcd"))

    // Adult detection
    check("adult category detected", AdultFilter.isAdultCategory("🔞 Adult Movies"))
    check("xxx detected", AdultFilter.isAdultCategory("XXX 18+"))
    check("normal category safe", !AdultFilter.isAdultCategory("Action & Adventure"))

    // Expiry warning thresholds
    val now = 1_800_000_000_000L
    val day = 24L * 60 * 60
    check("expiry none when far", ExpiryWarning.level(now / 1000 + 30 * day, now) == ExpiryWarning.Level.NONE)
    check("expiry soon <=7d", ExpiryWarning.level(now / 1000 + 5 * day, now) == ExpiryWarning.Level.SOON)
    check("expiry urgent <=3d", ExpiryWarning.level(now / 1000 + 2 * day, now) == ExpiryWarning.Level.URGENT)
    check("expiry expired", ExpiryWarning.level(now / 1000 - day, now) == ExpiryWarning.Level.EXPIRED)
    check("expiry null none", ExpiryWarning.level(null, now) == ExpiryWarning.Level.NONE)

    // Profile migration + store round-trip
    val migrated = ProfileStore.migrate(emptyList(), "separate", "", "http://host:8080", "user1", "secret")
    check("migration creates Default", migrated.size == 1 && migrated[0].name == "Default")
    check("no migration without login",
        ProfileStore.migrate(emptyList(), "link", "", "", "", "").isEmpty())
    val profiles = ProfileStore.upsert(migrated, Profile("Second", "link", link = "http://h/get.php?username=a&password=b"))
    val roundTrip = ProfileStore.decode(ProfileStore.encode(profiles))
    check("profile round-trip", roundTrip == profiles)
    check("profile remove", ProfileStore.remove(profiles, "default").size == 1)

    // Cache serialization round-trip (sanitized fixtures, no credentials)
    val catalogue = CatalogueCache.CachedCatalogue(
        fetchedAt = 123456789L,
        movieCategories = listOf(CatalogueCache.CachedCategory("1", "Action\tMovies", 42)),
        seriesCategories = listOf(CatalogueCache.CachedCategory("2", "Drama", 7)),
        movies = listOf(CatalogueCache.CachedItem(
            "10", "A Title\nWith Lines \\ test", "http://img/x.jpg", listOf("1", "3"),
            999L, false, "8.5", null, "Action", null, null, "2024-01-01", "mkv")),
        series = listOf(CatalogueCache.CachedItem(
            "20", "Series One", null, listOf("2"), 888L, true, null, "Plot", "Drama",
            "Cast", "Director", "2023", null)),
    )
    val restored = CatalogueCache.deserialize(CatalogueCache.serialize(catalogue))
    check("cache round-trip", restored == catalogue)
    check("corrupt cache rejected", CatalogueCache.deserialize("garbage") == null)
    check("cache key hides username",
        !CatalogueCache.cacheKey("http://host:8080", "someuser").contains("someuser"))

    // Unicode / Arabic titles (real-provider regression: ~12k Arabic titles)
    check("arabic title normalizes non-blank",
        TitleNormalizer.normalize("المحقق كونان مترجم").isNotBlank())
    check("arabic sub/dub variants group",
        TitleNormalizer.groupKey("الغريب مترجم", true) == TitleNormalizer.groupKey("الغريب (مدبلج)", true))
    check("different arabic titles do not group",
        TitleNormalizer.groupKey("أيام مشمسة مترجم", true) != TitleNormalizer.groupKey("البئر المظلم مترجم", true))
    check("bracketed distinguishing text kept",
        TitleNormalizer.groupKey("سلسلة مرايا ( مرايا 99 )", true) !=
            TitleNormalizer.groupKey("سلسلة مرايا ( مرايا 98 )", true))
    check("english is a title word, not a tag",
        TitleNormalizer.normalize("The English Game") != TitleNormalizer.normalize("The Game"))
    check("numeric title not blank", TitleNormalizer.normalize("1992 (2024)").isNotBlank())
    check("arabic search matches",
        FuzzySearch.rank("كونان", listOf(TitleNormalizer.normalize("المحقق كونان مترجم")), listOf(1L)).isNotEmpty())
    check("arabic variant label",
        TitleNormalizer.variantLabel("الغريب مدبلج", "mkv").contains("مدبلج"))
    check("release year separates same-title movies",
        TitleNormalizer.groupKey("War", false, "2007") != TitleNormalizer.groupKey("War", false, "2019"))

    val tagged = AccountTag.add("/vod/5", "abc")
    check("account tag round trip", AccountTag.idOf(tagged) == "abc" && AccountTag.strip(tagged) == "/vod/5")
    check("link without a tag", AccountTag.idOf("/vod/5") == null)
    // A list written by 1.0 with java.util.Base64 must still load
    val old = listOf("Home", "link", "http://h.com/?a=é", "", "", "").joinToString("\u001f") {
        java.util.Base64.getEncoder().encodeToString(it.toByteArray())
    }
    check("old playlists still load", ProfileStore.decode(old).single().link == "http://h.com/?a=é")

    check("word starting like a tag is kept", TitleNormalizer.cleanDisplay("Guardians - Volume 2") == "Guardians - Volume 2")
    check("whole tags are still removed", listOf("VO", "HD", "HDR", "VOSTFR").all { TitleNormalizer.cleanDisplay("Film - $it") == "Film" })

    val episode = AccountTag.add(SeriesTag.add("/play/series/9.mkv", "45"), "abc")
    val path = AccountTag.strip(episode)
    check("series id round trip", SeriesTag.idOf(path) == "45" && SeriesTag.strip(path) == "/play/series/9.mkv")
    check("episode link without series id", SeriesTag.idOf("/play/series/9.mkv") == null)
    check("http warns", XtreamLinkParser.httpWarning(XtreamLinkParser.parseLink("h.com/get.php?username=a&password=b")?.server).contains("https://"))
    check("https is quiet", XtreamLinkParser.httpWarning("https://h.com").isEmpty())

    println("FeaturesTest: $passed/$passed passed")
}
