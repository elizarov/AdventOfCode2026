fun main() {
    val input = readInput("Day08")
    val seed = input[0].substringAfter(": ")
    val start = input[1].substringAfter(": ").toLong() + 100000000000000
    val len = input[2].substringAfter(": ").toLong()
    data class Step(val from: Long, val to: Long, val n: Long)
    val steps = ArrayList<Step>()

    fun buildSteps() {
        var from = 0L
        var to = seed.length.toLong()
        while (to < start + len) {
            steps += Step(from, to, from + 1)
            from++
            to += from
        }
    }
    buildSteps()

    fun find(i: Long): Char {
        var cur = i
        while (cur >= seed.length) {
            var l = -1
            var r = steps.size
            while (r - l > 1) {
                val m = (l + r) / 2
                if (steps[m].to > cur) {
                    r = m
                } else {
                    l = m
                }
            }
            val (from, to, n) = steps[l]
            cur = from + (n - 1 - (cur - to))
        }
        return seed[cur.toInt()]
    }

    for (i in 0..<len) {
        print(find(start - 1 + i))
    }
}