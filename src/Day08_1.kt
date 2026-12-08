fun main() {
    val input = readInput("Day08")
    val seed = input[0].substringAfter(": ")
    val start = input[1].substringAfter(": ").toInt()
    val len = input[2].substringAfter(": ").toInt()
    val s = StringBuilder(seed)
    var i = 1
    while (s.length < start + len) {
        s.append(s.substring(i - 1, 2 * i - 1).reversed())
        i++
    }
    println(s.substring(start - 1, start - 1 + len))
}