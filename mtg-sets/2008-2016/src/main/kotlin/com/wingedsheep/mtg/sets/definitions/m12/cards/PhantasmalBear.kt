package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Phantasmal Bear — Magic 2012 #70
 * {U} · Creature — Bear Illusion · 2/2
 *
 * When this creature becomes the target of a spell or ability, sacrifice it.
 */
val PhantasmalBear = card("Phantasmal Bear") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bear Illusion"
    power = 2
    toughness = 2
    oracleText = "When this creature becomes the target of a spell or ability, sacrifice it."

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "70"
        artist = "Ryan Yee"
        flavorText = "\"You know it to be false, but when its claws find you, what you know won't matter much at all.\"\n—Pol Jamaar, illusionist"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06cc574a-f687-4e41-b0a0-62a0eedea7c2.jpg?1783941088"
    }
}
