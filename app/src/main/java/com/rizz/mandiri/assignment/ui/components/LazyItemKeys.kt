package com.rizz.mandiri.assignment.ui.components

internal fun uniqueItemKey(baseKey: Any?, index: Int): String {
    val value = baseKey?.toString().orEmpty()
    return if (value.isBlank()) {
        "item-$index"
    } else {
        "$value-$index"
    }
}
