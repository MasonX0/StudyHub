package ru.sdevo09.subject.domain.model

import ru.sdevo09.lector.domain.model.Lector

class Subject (
    val subjectId : String,
    val name : String,
    val group: String,
    val typeOfAssessment:String,
    val grade : String,
    val semester : Int,
    val lectors: List<Lector>,
    val lectorContact: String,
    val department : Department,
    val notes : List<Note>,
    val tests: List<Test>,
    val media: List<Media>,
    val myWorks: List<StudentWork>
) {}
class Note {}
class Department {}
class Media {}
class Test {}

class StudentWork {}