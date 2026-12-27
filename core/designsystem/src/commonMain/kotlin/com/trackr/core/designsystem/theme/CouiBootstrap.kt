package com.trackr.core.designsystem.theme

/**
 * 兼容旧 COUI-Kit 全局初始化入口：Miuix 无需进程级初始化，保留空实现以免改动调用方。
 */
object CouiSupport {
    fun initialize() = Unit
}
