package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PeliaImmortalInnovator = card("Pelia, Immortal Innovator") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Lanthanite Artificer"
    power = 3
    toughness = 3
    oracleText = "When Pelia enters, return target creature an opponent controls to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.ReturnToHand(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "148"
        artist = "Lie Setiawan"
        flavorText = "\"Lanthanites live a long time, dear. It lets us learn all sorts of things, but you have to make your own fun.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f7ef05c-e9a9-4431-8cd5-4cd41c64de67.jpg?1785981087"
    }
}
