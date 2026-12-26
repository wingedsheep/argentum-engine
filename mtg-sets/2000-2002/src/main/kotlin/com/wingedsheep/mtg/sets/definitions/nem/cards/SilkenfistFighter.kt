package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SilkenfistFighter = card("Silkenfist Fighter") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Soldier"
    power = 1
    toughness = 3
    oracleText = "Whenever this creature becomes blocked, untap it."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "19"
        artist = "Mark Brill"
        flavorText = "Simple wooden staff\nMade from life, protecting life,\nStronger than cold steel."
        imageUri = "https://cards.scryfall.io/normal/front/3/4/3480efc4-1078-4c63-a94c-d00a7507f6b1.jpg?1783945839"
    }
}
