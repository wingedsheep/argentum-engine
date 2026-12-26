package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PhyrexianBloodstock = card("Phyrexian Bloodstock") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Zombie"
    power = 3
    toughness = 3
    oracleText = "When this creature leaves the battlefield, destroy target white creature. It can't be regenerated."

    triggeredAbility {
        trigger = Triggers.self.leaves()
        target(TargetFilter.Creature.withColor(Color.WHITE))
        effect = Effects.Pipeline {
            destroy(gather(CardSource.ChosenTargets), noRegenerate = true)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "50"
        artist = "Mark Tedin"
        flavorText = "It reeks of terror and chaos."
        imageUri = "https://cards.scryfall.io/normal/front/7/8/785e1a67-af94-48e8-bb37-4999d1fb4c66.jpg?1783945620"
    }
}
