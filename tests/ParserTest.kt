package eu.kanade.tachiyomi.animeextension.all.extremeiptv

fun main() {
    var passed = 0
    var failed = 0
    fun check(name: String, actual: XtreamCredentials?, server: String, user: String, pass: String) {
        val ok = actual != null && actual.server == server && actual.username == user && actual.password == pass
        if (ok) {
            passed++
            println("PASS $name -> ${actual!!.server} / ${actual.username} / ***")
        } else {
            failed++
            println("FAIL $name -> $actual (expected $server / $user / ***)")
        }
    }
    fun checkNull(name: String, actual: XtreamCredentials?) {
        if (actual == null) {
            passed++
            println("PASS $name -> null")
        } else {
            failed++
            println("FAIL $name -> $actual (expected null)")
        }
    }

    check(
        "get.php link",
        XtreamLinkParser.parseLink("http://example.com:8080/get.php?username=alice&password=s3cret&type=m3u_plus&output=ts"),
        "http://example.com:8080", "alice", "s3cret",
    )
    check(
        "player_api.php link",
        XtreamLinkParser.parseLink("https://tv.example.net:8443/player_api.php?username=bob&password=hunter2"),
        "https://tv.example.net:8443", "bob", "hunter2",
    )
    check(
        "path link",
        XtreamLinkParser.parseLink("http://example.com:8080/carol/p4ss/12345.ts"),
        "http://example.com:8080", "carol", "p4ss",
    )
    check(
        "movie path link",
        XtreamLinkParser.parseLink("http://example.com/movie/dan/pw99/678.mkv"),
        "http://example.com", "dan", "pw99",
    )
    check(
        "no scheme",
        XtreamLinkParser.parseLink("example.com:25461/get.php?username=eve&password=zz"),
        "http://example.com:25461", "eve", "zz",
    )
    check(
        "separate host:port",
        XtreamLinkParser.parseSeparate("example.com:8080", "frank", "pw"),
        "http://example.com:8080", "frank", "pw",
    )
    check(
        "separate full server url",
        XtreamLinkParser.parseSeparate("https://example.com:8443/", "gina", "pw2"),
        "https://example.com:8443", "gina", "pw2",
    )
    checkNull("empty", XtreamLinkParser.parseLink(""))
    checkNull("no creds", XtreamLinkParser.parseLink("http://example.com:8080/get.php?type=m3u_plus"))
    checkNull("separate missing password", XtreamLinkParser.parseSeparate("example.com:8080", "hank", ""))

    require(XtreamLinkParser.parseLink("http://h.com/movie/user/pass+word/1.mkv")?.password == "pass+word") { "plus in path" }
    require(XtreamLinkParser.parseSeparate("https://h.com/panel/api", "alice", "secret")?.server == "https://h.com/panel/api") { "base path" }
    require(XtreamLinkParser.parseSeparate("h.com/panel/player_api.php", "a", "b")?.server == "http://h.com/panel") { "script tail" }
    require(XtreamLinkParser.parseSeparate("http://h.com/get.php?username=x&password=y", "a", "b")?.server == "http://h.com") { "full link" }
    println("RESULT passed=$passed failed=$failed")
    if (failed > 0) kotlin.system.exitProcess(1)
}
