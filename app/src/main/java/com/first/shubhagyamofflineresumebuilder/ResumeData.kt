package com.first.shubhagyamofflineresumebuilder

data class ResumeData(
    val name: String,
    val email: String,
    val phone: String,
    val objective: String,
    val education: List<Education>,
    val skills: List<Skill>,
    val projects: List<project>

)
