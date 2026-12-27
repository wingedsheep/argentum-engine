package com.wingedsheep.gameserver.lobby

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.sdk.core.CardType
import kotlinx.serialization.Serializable

/** Quick games choose a product, never an arbitrary client-supplied list of supplementary cards. */
@Serializable
enum class CommanderVariant(private val product: String?) {
    NONE(null), MARCH_OF_THE_MACHINE("MOC"), DOCTOR_WHO("WHO"), ARCHENEMY("DSC");

    val isPlanar: Boolean get() = this == MARCH_OF_THE_MACHINE || this == DOCTOR_WHO

    fun deck(registry: CardRegistry): List<String> {
        if (this == NONE) return emptyList()
        return registry.allCardNames().asSequence().mapNotNull { registry.getCard(it) }
            .filter { it.setCode.equals(product, ignoreCase = true) }
            .filter { card ->
                card.typeLine.cardTypes.any {
                    if (isPlanar) it == CardType.PLANE || it == CardType.PHENOMENON else it == CardType.SCHEME
                }
            }
            .map { it.name }.distinct().sorted().toList()
    }
}
