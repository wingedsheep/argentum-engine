package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Raking Canopy
 * {1}{G}{G}
 * Enchantment
 * Whenever a creature with flying attacks you, this enchantment deals 4 damage to it.
 *
 * An ANY-binding attack trigger fires once per declared attacker with flying that attacks you
 * (the player — not your planeswalkers), as Circle of Flame's mirror-image trigger does.
 */
val RakingCanopy = card("Raking Canopy") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature with flying attacks you, this enchantment deals 4 damage to it."

    triggeredAbility {
        trigger = Triggers.a(
            GameObjectFilter.Creature.withKeyword(Keyword.FLYING).attackingPlayer(EffectTarget.Controller)
        ).attacks()
        effect = Effects.DealDamage(4, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "127"
        artist = "Heather Hudson"
        flavorText = "\"Raven's Run has awoken, and ravens will no longer cry in its branches.\"\n—Roon Ghastbark"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df529b30-9ac6-4944-9d21-ecf6d64a8845.jpg?1783942740"
    }
}
