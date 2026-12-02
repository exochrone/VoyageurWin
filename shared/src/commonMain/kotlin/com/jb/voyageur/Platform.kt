package com.jb.voyageur

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform