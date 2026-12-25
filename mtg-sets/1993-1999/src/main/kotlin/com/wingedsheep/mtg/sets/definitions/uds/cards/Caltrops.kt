package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget


/**
 * Caltrops
 * {3}
 * Artifact
 * Whenever a creature attacks, this artifact deals 1 damage to it.
 */
val Caltrops = card("Caltrops") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever a creature attacks, this artifact deals 1 damage to it."
    triggeredAbility {
        trigger = Triggers.a().attacks()
        effect = Effects.DealDamage(1, EffectTarget.TriggeringEntity)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "129"
        artist = "Jeff Laubenstein"
        flavorText = "Toward the end, Gatha struggled to keep his experiments in and his patrons out."
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9cf74e4-31d2-4cd2-8f3a-b2141301f686.jpg"
    }
}
