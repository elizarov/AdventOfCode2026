fun main() {
    val s = readInput("Day02")[0]
    val cycle = "roygbv"
    val cnt = s.groupingBy { it }.eachCount()
    var sum = 0
    var p = 0
    for (i0 in 0 downTo -cycle.length  + 1) {
        val q = (i0 + cycle.length) % cycle.length
        val c = cycle[q]
        if (cnt[c] == null) continue
        sum += if (p == q) cycle.length else (q - p + cycle.length) % cycle.length
        sum += (cnt[c]!! - 1) * cycle.length
        p = q
    }
    println(sum)
}