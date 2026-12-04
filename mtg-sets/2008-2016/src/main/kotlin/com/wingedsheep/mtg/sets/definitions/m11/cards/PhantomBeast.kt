package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Phantom Beast — Magic 2011 #69
 * {3}{U} · Creature — Illusion Beast · 4/5
 *
 * When this creature becomes the target of a spell or ability, sacrifice it.
 */
val PhantomBeast = card("Phantom Beast") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion Beast"
    power = 4
    toughness = 5
    oracleText = "When this creature becomes the target of a spell or ability, sacrifice it."

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "69"
        artist = "Ryan Yee"
        flavorText = "As insubstantial as fear, and as dangerous."
        imageUri = "https://cards.scryfall.io/normal/front/5/7/572df99b-af44-4128-8b2c-e40b1cea816b.jpg?1783941823"
    }
}
