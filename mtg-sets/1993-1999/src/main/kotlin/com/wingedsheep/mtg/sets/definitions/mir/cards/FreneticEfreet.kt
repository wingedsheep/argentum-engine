package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FreneticEfreet = card("Frenetic Efreet") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Efreet"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "{0}: Flip a coin. If you win the flip, this creature phases out. If you lose the flip, sacrifice " +
        "this creature. (While it's phased out, it's treated as though it doesn't exist. It phases in " +
        "before you untap during your next untap step.)"

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{0}")
        effect = Effects.FlipCoin(
            wonEffect = Effects.PhaseOut(),
            lostEffect = Effects.SacrificeTarget(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "264"
        artist = "Thomas Gianni"
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50d4468b-f7de-44fe-898a-4125d26d242f.jpg?1783947052"
    }
}
