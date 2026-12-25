package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RabidWolverines = card("Rabid Wolverines") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wolverine"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature becomes blocked by a creature, this creature gets +1/+1 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked(by = GameObjectFilter.Creature)
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "119"
        artist = "Daren Bader"
        flavorText = "Is there any other kind?"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/99121a2b-c735-47be-b01e-cdf59809e7f3.jpg?1783946503"
    }
}
