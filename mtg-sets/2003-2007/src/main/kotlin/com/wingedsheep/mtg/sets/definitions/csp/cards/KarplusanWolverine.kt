package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val KarplusanWolverine = card("Karplusan Wolverine") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Snow Creature — Wolverine Beast"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature becomes blocked, you may have it deal 1 damage to any target."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        val anyTarget = target(Targets.Any)
        effect = Effects.May(Effects.DealDamage(1, anyTarget))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "87"
        artist = "Greg Hildebrandt"
        flavorText = "\"They're not easily trained. Fortunately, they already know how to kill.\"\n—Lovisa Coldeyes, Balduvian chieftain"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/602610ce-8f42-4a1d-8f6e-92424d9d637c.jpg?1783943339"
    }
}
