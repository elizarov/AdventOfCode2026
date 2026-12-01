fun main() {
    val a = readInput("Day01").map { it.toLong() }
        .groupingBy { it }.eachCount().toList()
        .sortedByDescending { it.second }
        .take(3).map { it.first }.fold(1L) { a, b -> a * b }
    println(a)
}