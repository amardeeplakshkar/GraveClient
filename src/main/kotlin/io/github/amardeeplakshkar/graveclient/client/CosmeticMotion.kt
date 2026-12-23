package io.github.amardeeplakshkar.graveclient.client

enum class CosmeticMotion(private val label: String) {
    FULL("Full"),

    REDUCED("Reduced"),

    OFF("Off");

    override fun toString(): String = label
}
