package io.happytalk.api

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class HappytalkBackendDddApplication

fun main(args: Array<String>) {
    runApplication<HappytalkBackendDddApplication>(*args)
}
