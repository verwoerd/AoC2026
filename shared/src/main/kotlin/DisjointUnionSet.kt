class DisjointUnionSet(size: Int) {
  private val parent = IntArray(size)
  private val rank = ByteArray(size)
  var count = size
    private set

  init {
    parent.indices.forEach { parent[it] = it }
  }

  fun connected(v: Int, w:Int) = find(v) == find(w)

  fun find(v: Int): Int {
    var current = v
    while(parent[current] != current) {
      parent[current] = parent[parent[current]]
      current = parent[current]
    }
    return current
  }

  fun union(v: Int, w: Int) {
    val rootV = find(v)
    val rootW = find(w)
    when {
      rootV == rootW -> return
      rank[rootV] > rank[rootW] -> parent[rootW] = rootV
      rank[rootW] > rank[rootV] -> parent[rootV] = rootW
      else -> {
        parent[rootV] = rootW
        rank[rootW]++
      }
    }
    count --
  }
}
