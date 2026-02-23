package murdle

fun <T> Array<T>.indexOfOrThrow(element: T): Int {
    if (indexOf(element) != -1) {
        return indexOf(element)
    }
    throw IllegalArgumentException("Could not find $element")
}