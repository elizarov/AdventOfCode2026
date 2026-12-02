fun main() {
    val s = readInput("Day02")[0]
    val cycle = "roygbv".withIndex().associateBy({ it.value }, { it.index})
    var sum = 0
    var p = 0
    for (i in 0..<s.length) {
        val q = cycle[s[i]]!!
        sum += if (p == q) cycle.size else (q - p + cycle.size) % cycle.size
        p = q
    }
    println(sum)
}