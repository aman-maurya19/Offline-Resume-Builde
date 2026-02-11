package com.first.shubhagyamofflineresumebuilder

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class PdfPreviewActivity : AppCompatActivity() {

    private lateinit var pdfRenderer: PdfRenderer
    private lateinit var page: PdfRenderer.Page

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔹 1. GET PDF PATH FROM INTENT (YAHI ADD KARNA THA)
        val pdfPath = intent.getStringExtra("pdf_path")
        if (pdfPath.isNullOrEmpty()) {
            finish()
            return
        }

        val pdfFile = File(pdfPath)

        // 🔹 2. OPEN PDF
        val fileDescriptor =
            ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)

        pdfRenderer = PdfRenderer(fileDescriptor)
        page = pdfRenderer.openPage(0)

        // 🔹 3. RENDER FIRST PAGE
        val bitmap = Bitmap.createBitmap(
            page.width,
            page.height,
            Bitmap.Config.ARGB_8888
        )

        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

        // 🔹 4. SHOW IN IMAGEVIEW
        val imageView = ImageView(this)
        imageView.setImageBitmap(bitmap)
        imageView.adjustViewBounds = true
        setContentView(imageView)
    }

    override fun onDestroy() {
        page.close()
        pdfRenderer.close()
        super.onDestroy()
    }
}
