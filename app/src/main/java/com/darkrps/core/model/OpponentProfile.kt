package com.darkrps.core.model

/**
 * 可选档案字段。当前策略引擎尚未按性别/年龄段差异化；
 * Wang et al. (2014) 表明 social cycling 在性别间较稳健，先存档案供后续扩展。
 */
enum class Gender(val label: String) {
    UNKNOWN("未设置"),
    MALE("男"),
    FEMALE("女"),
    ;

    companion object {
        fun fromStored(value: String?): Gender =
            entries.firstOrNull { it.name == value } ?: UNKNOWN
    }
}

enum class AgeGroup(val label: String) {
    UNKNOWN("未设置"),
    CHILD("12岁及以下"),
    TEEN("13–17岁"),
    ADULT("18–59岁"),
    SENIOR("60岁及以上"),
    ;

    companion object {
        fun fromStored(value: String?): AgeGroup =
            entries.firstOrNull { it.name == value } ?: UNKNOWN
    }
}
