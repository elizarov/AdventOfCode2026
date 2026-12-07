fun main() {
    val ls = read07Input()
    val desc = ls.associateBy { it.name }
    val known = HashMap<String, Fix>()
    for (l in ls) if (l is Fix) known[l.name] = l
    fun find(name: String): Fix {
        known[name]?.let { return it }
        val l = desc[name]!!
        val res = when (l) {
            is Fix -> l
            is Ofs -> {
                val b = find(l.base)
                Fix(name, b.x + l.x, b.y + l.y)
            }
            is Mid -> {
                val a = find(l.na)
                val b = find(l.nb)
                Fix(name, (a.x + b.x) / 2, (a.y + b.y) / 2)
            }
        }
        known[name] = res
        return res
    }
    val s = find("SHOVEL")
    println("${s.x},${s.y}")
}
