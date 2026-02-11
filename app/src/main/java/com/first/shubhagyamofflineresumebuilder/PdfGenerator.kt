package com.first.shubhagyamofflineresumebuilder

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream

object PdfGenerator {

    fun generate(context: Context, resume: ResumeData): File {

        val file = File(context.filesDir, "resume.pdf")
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)

        val canvas = page.canvas
        val pageWidth = 595f
        val margin = 40f

        // ===== PAINTS =====
        val namePaint = Paint().apply {
            textSize = 28f
            color = Color.parseColor("#1A1A1A") // Very dark
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val sectionTitlePaint = Paint().apply {
            textSize = 18f
            color = Color.parseColor("#2980B9") // Darker blue
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val normalPaint = Paint().apply {
            textSize = 14f
            color = Color.parseColor("#2C2C2C") // Dark gray - clearly visible
            isAntiAlias = true
        }

        val subtextPaint = Paint().apply {
            textSize = 12f
            color = Color.parseColor("#4A4A4A") // Medium dark gray
            isAntiAlias = true
        }

        val contactPaint = Paint().apply {
            textSize = 13f
            color = Color.parseColor("#555555") // Dark enough to read
            isAntiAlias = true
        }

        val linePaint = Paint().apply {
            color = Color.parseColor("#2980B9")
            strokeWidth = 3f
        }

        var y = 60f

        // ===== HEADER SECTION =====
        // Light header bar
        canvas.drawRect(0f, 0f, pageWidth, 120f, Paint().apply {
            color = Color.parseColor("#ECF0F1")
        })

        // Name (centered)
        val nameWidth = namePaint.measureText(resume.name)
        canvas.drawText(resume.name, (pageWidth - nameWidth) / 2, y, namePaint)
        y += 30

        // Contact info (centered)
        val contactInfo = "${resume.email} | ${resume.phone}"
        val contactWidth = contactPaint.measureText(contactInfo)
        canvas.drawText(contactInfo, (pageWidth - contactWidth) / 2, y, contactPaint)
        y += 50

        // ===== OBJECTIVE SECTION =====
        canvas.drawText("OBJECTIVE", margin, y, sectionTitlePaint)
        y += 5
        canvas.drawLine(margin, y, margin + 100, y, linePaint)
        y += 25

        // Wrap objective text
        val objectiveLines = wrapText(resume.objective, pageWidth - 2 * margin, normalPaint)
        objectiveLines.forEach { line ->
            canvas.drawText(line, margin, y, normalPaint)
            y += 20
        }
        y += 20

        // ===== EDUCATION SECTION =====
        canvas.drawText("EDUCATION", margin, y, sectionTitlePaint)
        y += 5
        canvas.drawLine(margin, y, margin + 100, y, linePaint)
        y += 25

        resume.education.forEach { edu ->
            // Degree and Year
            val degreePaint = Paint().apply {
                textSize = 15f
                color = Color.parseColor("#1A1A1A") // Very dark
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }

            canvas.drawText(edu.degree, margin, y, degreePaint)

            val yearWidth = subtextPaint.measureText(edu.year)
            canvas.drawText(edu.year, pageWidth - margin - yearWidth, y, subtextPaint)
            y += 20

            // College
            canvas.drawText(edu.college, margin + 10, y, normalPaint)
            y += 30
        }

        y += 10

        // ===== SKILLS SECTION =====
        canvas.drawText("SKILLS", margin, y, sectionTitlePaint)
        y += 5
        canvas.drawLine(margin, y, margin + 100, y, linePaint)
        y += 25

        // Display skills in 2 columns
        val skillsPerColumn = (resume.skills.size + 1) / 2
        var leftColumnY = y
        var rightColumnY = y

        resume.skills.forEachIndexed { index, skill ->
            if (index < skillsPerColumn) {
                canvas.drawText("• ${skill.name}", margin, leftColumnY, normalPaint)
                leftColumnY += 22
            } else {
                canvas.drawText("• ${skill.name}", pageWidth / 2, rightColumnY, normalPaint)
                rightColumnY += 22
            }
        }

        // ✅ IMPORTANT: Update y to the maximum height reached by both columns
        y = maxOf(leftColumnY, rightColumnY) + 20

        // ===== PROJECTS SECTION =====
        canvas.drawText("PROJECTS", margin, y, sectionTitlePaint)
        y += 5
        canvas.drawLine(margin, y, margin + 100, y, linePaint)
        y += 25

        // Display projects in 2 columns
        val projectsPerColumn = (resume.projects.size + 1) / 2
        var leftColumnY1 = y
        var rightColumnY1 = y

        resume.projects.forEachIndexed { index, project ->
            if (index < projectsPerColumn) {
                canvas.drawText("• ${project.name}", margin, leftColumnY1, normalPaint)
                leftColumnY1 += 22
            } else {
                canvas.drawText("• ${project.name}", pageWidth / 2, rightColumnY1, normalPaint)
                rightColumnY1 += 22
            }
        }

        // Update y after projects section
        y = maxOf(leftColumnY1, rightColumnY1) + 20

        // ===== FOOTER =====
        val footerY = 820f
        canvas.drawLine(margin, footerY - 10, pageWidth - margin, footerY - 10, Paint().apply {
            color = Color.parseColor("#CCCCCC")
            strokeWidth = 1f
        })

        val footerText = "Generated with Resume Builder"
        val footerWidth = subtextPaint.measureText(footerText)
        canvas.drawText(footerText, (pageWidth - footerWidth) / 2, footerY, subtextPaint)

        pdfDocument.finishPage(page)

        FileOutputStream(file).use {
            pdfDocument.writeTo(it)
        }

        pdfDocument.close()

        return file
    }

    // Helper function to wrap text
    private fun wrapText(text: String, maxWidth: Float, paint: Paint): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = ""

        words.forEach { word ->
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(testLine) <= maxWidth) {
                currentLine = testLine
            } else {
                if (currentLine.isNotEmpty()) lines.add(currentLine)
                currentLine = word
            }
        }

        if (currentLine.isNotEmpty()) lines.add(currentLine)
        return lines
    }
}