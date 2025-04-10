package com.example.travelapp.ui.utils

fun extractFileName(url: String): String {
    // This extracts everything after the last slash and before any query parameters.
    return url.substringAfterLast("/").substringBefore("?")
}
