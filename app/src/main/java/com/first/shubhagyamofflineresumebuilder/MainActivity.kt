package com.first.shubhagyamofflineresumebuilder

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etObjective: EditText
    private lateinit var etSkill: EditText
    private lateinit var etproject: EditText


    private lateinit var etDegree: EditText
    private lateinit var etCollege: EditText
    private lateinit var etYear: EditText

    private lateinit var btnAddEducation: Button
    private lateinit var btnAddSkill: Button
    private lateinit var btnAddproject: Button
    private lateinit var btnGenerate: Button

    private lateinit var recyclerEducation: RecyclerView
    private lateinit var recyclerSkill: RecyclerView
    private lateinit var recyclerproject: RecyclerView


    private val educationList = mutableListOf<Education>()
    private val skillList = mutableListOf<Skill>()
    private val projectList = mutableListOf<project>()


    private lateinit var educationAdapter: EducationAdapter
    private lateinit var skillAdapter: SkillAdapter
    private lateinit var projectAdapter: ProjectAdapter



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ===== INIT VIEWS =====
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        etObjective = findViewById(R.id.etObjective)
        etSkill = findViewById(R.id.etSkill)
        etproject = findViewById(R.id.etproject)


        etDegree = findViewById(R.id.etDegree)
        etCollege = findViewById(R.id.etCollege)
        etYear = findViewById(R.id.etYear)

        btnAddEducation = findViewById(R.id.btnAddEducation)
        btnAddSkill = findViewById(R.id.btnAddSkill)
        btnAddproject = findViewById(R.id.btnAddproject)
        btnGenerate = findViewById(R.id.btnGenerate)

        recyclerEducation = findViewById(R.id.recyclerEducation)
        recyclerSkill = findViewById(R.id.recyclerSkill)
        recyclerproject = findViewById(R.id.recyclerproject)


        // ===== RECYCLER SETUP =====
        educationAdapter = EducationAdapter(educationList)
        recyclerEducation.layoutManager = LinearLayoutManager(this)
        recyclerEducation.adapter = educationAdapter

        skillAdapter = SkillAdapter(skillList)
        recyclerSkill.layoutManager = LinearLayoutManager(this)
        recyclerSkill.adapter = skillAdapter

        projectAdapter = ProjectAdapter(projectList)
        recyclerproject.layoutManager = LinearLayoutManager(this)
        recyclerproject.adapter = projectAdapter


        // ===== ADD EDUCATION =====
        btnAddEducation.setOnClickListener {
            val degree = etDegree.text.toString().trim()
            val college = etCollege.text.toString().trim()
            val year = etYear.text.toString().trim()

            if (degree.isEmpty() || college.isEmpty() || year.isEmpty()) {
                etDegree.error = "Required"
                etCollege.error = "Required"
                etYear.error = "Required"
                return@setOnClickListener
            }

            educationList.add(Education(degree, college, year))
            educationAdapter.notifyItemInserted(educationList.size - 1)

            etDegree.text.clear()
            etCollege.text.clear()
            etYear.text.clear()
        }

        // ===== ADD SKILL =====
        btnAddSkill.setOnClickListener {
            val skillText = etSkill.text.toString().trim()

            if (skillText.isNotEmpty()) {
                skillList.add(Skill(skillText))
                skillAdapter.notifyItemInserted(skillList.size - 1)
                etSkill.text.clear()
            } else {
                etSkill.error = "Enter skill"
            }
        }

        //=========ADD PROJECT========
        btnAddproject.setOnClickListener {
            val projectText = etproject.text.toString().trim()

            if (projectText.isNotEmpty()) {
                projectList.add(project(projectText))
                projectAdapter.notifyItemInserted(projectList.size - 1)
                etproject.text.clear()
            } else {
                etproject.error = "Enter project"
            }
        }

        btnGenerate.setOnClickListener {

            val resume = ResumeData(
                name = etName.text.toString(),
                email = etEmail.text.toString(),
                phone = etPhone.text.toString(),
                objective = etObjective.text.toString(),
                education = educationList,
                skills = skillList,
                projects = projectList
            )

            // 🔹 Generate PDF
            val pdfFile: File = PdfGenerator.generate(this, resume)

            val uri = FileProvider.getUriForFile(
                this,
                "$packageName.provider",
                pdfFile
            )

            // 🔹 External PDF viewer intent
            val pdfIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            if (pdfIntent.resolveActivity(packageManager) != null) {
                // ✅ PDF viewer available
                startActivity(pdfIntent)
            } else {
                // ❌ No PDF viewer → open our own preview
                val previewIntent = Intent(this, PdfPreviewActivity::class.java)
                previewIntent.putExtra("pdf_path", pdfFile.absolutePath)
                startActivity(previewIntent)
            }
        }


    }
}
