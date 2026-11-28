package gay.bellewoof.patanote.utils

class BoundedStack<T>(private val maxSize: Int) {
    private val items = ArrayDeque<T>()

    val size get() = items.size
    fun isEmpty() = items.isEmpty()

    fun push(item: T) {
        items.addLast(item)
        if (items.size > maxSize) items.removeFirst()   // drop the oldest
    }

    fun pop(): T? = items.removeLastOrNull()
    fun clear() = items.clear()
}