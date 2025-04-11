package com.example.travelapp.ui.utils

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class UploadedFileAdapterTest {

    private lateinit var adapter: UploadedFileAdapter
    private val files = mutableListOf<UploadedFileData>()

    @Before
    fun setup() {
        adapter = UploadedFileAdapter(files)
    }

    @Test
    fun `item count is correct after adding a file`() {
        adapter.addFile(UploadedFileData(fileName = "test.png"))
        assertEquals(1, adapter.itemCount)
    }

    @Test
    fun `item count is correct after removing a file`() {
        val file = UploadedFileData(fileName = "test.png")
        adapter.addFile(file)
        adapter.removeAt(0)
        assertEquals(0, adapter.itemCount)
    }
}
