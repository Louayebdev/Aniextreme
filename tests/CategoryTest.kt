package eu.kanade.tachiyomi.animeextension.all.extremeiptv

fun main() {
    var passed = 0
    var failed = 0
    fun check(name: String, actual: Any?, expected: Any?) {
        if (actual == expected) {
            passed++
            println("PASS $name")
        } else {
            failed++
            println("FAIL $name -> $actual (expected $expected)")
        }
    }

    // Sanitised fixtures mirroring real provider shapes (example ids only).
    check("string id", CategoryLogic.normalizeId("99"), "99")
    check("int id", CategoryLogic.normalizeId(99), "99")
    check("null id", CategoryLogic.normalizeId(null), null)
    check("blank id", CategoryLogic.normalizeId("  "), null)
    check("merge single+array dedup", CategoryLogic.mergeIds("99", listOf(99, "12")), listOf("99", "12"))
    check("merge array only", CategoryLogic.mergeIds(null, listOf("7", 8)), listOf("7", "8"))
    check("merge empty", CategoryLogic.mergeIds(null, emptyList()), emptyList<String>())
    check("match in list", CategoryLogic.matches(listOf("99", "12"), "12"), true)
    check("no match", CategoryLogic.matches(listOf("99"), "12"), false)
    check("null selection", CategoryLogic.matches(listOf("99"), null), false)

    println("CategoryTest: $passed passed, $failed failed")
    if (failed > 0) throw AssertionError("$failed category tests failed")
}
