package eu.kanade.tachiyomi.animeextension.all.extremeiptv

fun main() {
    var passed = 0
    var failed = 0
    fun check(name: String, actual: String, expected: String) {
        if (actual == expected) {
            passed++
            println("PASS $name -> $actual")
        } else {
            failed++
            println("FAIL $name -> $actual (expected $expected)")
        }
    }
    // 2027-03-12T00:00:00Z = 1804809600; now = 2027-01-29T00:00:00Z = 1801180800 (42 days before)
    // Note: formatted date uses device timezone; assert on the stable parts instead.
    val future = AccountInfoFormatter.formatExpiry(1804809600L, 1801180800_000L)
    check("future contains days left", future.contains("42 days left").toString(), "true")
    check("future starts Expires", future.startsWith("Expires:").toString(), "true")
    check("null expiry", AccountInfoFormatter.formatExpiry(null), "No expiry date reported by provider")
    check("zero expiry", AccountInfoFormatter.formatExpiry(0L), "No expiry date reported by provider")
    val past = AccountInfoFormatter.formatExpiry(1801180800L, 1804809600_000L)
    check("past expired", past.startsWith("Expired:").toString(), "true")
    check("past days ago", past.contains("42 days ago").toString(), "true")
    val info = AccountInfo("alice", "Active", 1804809600L, true, "1", "2", null)
    check("status", AccountInfoFormatter.formatStatus(info), "Active • Trial account • User: alice")
    check("connections", AccountInfoFormatter.formatConnections(info) ?: "", "1 of 2 connections in use")
    println("RESULT passed=$passed failed=$failed")
    if (failed > 0) kotlin.system.exitProcess(1)
}
