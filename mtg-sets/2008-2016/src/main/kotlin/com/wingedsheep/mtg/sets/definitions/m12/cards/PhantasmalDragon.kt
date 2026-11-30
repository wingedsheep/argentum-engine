package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Phantasmal Dragon — Magic 2012 #71
 * {2}{U}{U} · Creature — Dragon Illusion · 5/5
 *
 * Flying
 * When this creature becomes the target of a spell or ability, sacrifice it.
 */
val PhantasmalDragon = card("Phantasmal Dragon") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Dragon Illusion"
    power = 5
    toughness = 5
    oracleText = "Flying\nWhen this creature becomes the target of a spell or ability, sacrifice it."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "71"
        artist = "Wayne Reynolds"
        flavorText = "Its hunger and ire are no less for being wrought of lies and mist."
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2cd015c-0569-4e7f-9daf-b39e67fc7096.jpg?1783941092"
    }
}
