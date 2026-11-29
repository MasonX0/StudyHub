package ru.sdevo09.design_system.component.organism.lessoncard

import ru.sdevo09.domain.model.Priority

data class LessonCardState(

    val discipline:String,
    val time:String,
    val type:String, //CКорее енум
    val subgroupNumber:Int, //тоже позже в енум
    val lector:String,
    val location:String,
    val noteType: Priority? = null,
)
