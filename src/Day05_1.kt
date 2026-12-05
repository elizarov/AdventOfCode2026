fun main() {
    val ops = readInput("Day05")[0].split(" ").map {
        it.drop(1).dropLast(1)
    }
    val seen = HashSet<String>()
    fun scan(cur: String, steps: Int) {
        if (steps == 0) {
            seen += cur
            return
        }
        for (op in ops) {
            val next = when {
                op == "oct" -> cur.toLong().toString(8)
                op == "bksp" -> if (cur.length == 1) "0" else cur.dropLast(1)
                op[0] == '*' -> (cur.toLong() * op.substring(1).toLong()).toString()
                op[0] == '/' -> (cur.toLong() / op.substring(1).toLong()).toString()
                op.getOrNull(1) == '-' -> {
                    check(op[2] == '>')
                    cur.replace(op[0], op[3])
                }
                else -> if (cur == "0") op else cur + op
            }
            scan(next, steps - 1)
        }
    }
    scan("0", 3)
    println(seen.sumOf { it.toLong() })
}