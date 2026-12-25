package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CaveTiger = card("Cave Tiger") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Cat"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature becomes blocked by a creature, this creature gets +1/+1 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked(by = GameObjectFilter.Creature)
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "241"
        artist = "Hannibal King"
        flavorText = "The druids found a haven in the cool limestone tunnels beneath Argoth. The invaders found only tigers."
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c782eb28-0cdd-4c3d-9d89-8b23c29cddd4.jpg?1783946319"
    }
}
