package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Illusionary Servant — Magic 2010 #57
 * {1}{U}{U} · Creature — Illusion · 3/4
 *
 * Flying
 * When this creature becomes the target of a spell or ability, sacrifice it.
 */
val IllusionaryServant = card("Illusionary Servant") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 3
    toughness = 4
    oracleText = "Flying\nWhen this creature becomes the target of a spell or ability, sacrifice it."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Dave Kendall"
        flavorText = "\"Illusion is a handy but fragile medium. Use it only in a pinch, or against the dim-witted.\"\n—Jace Beleren"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2348f3e-8c08-4250-95a9-fc5ed63cd725.jpg?1783942392"
    }
}
