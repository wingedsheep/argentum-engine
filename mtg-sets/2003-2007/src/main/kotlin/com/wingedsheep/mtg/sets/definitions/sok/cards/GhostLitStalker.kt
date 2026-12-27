package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val GhostLitStalker = card("Ghost-Lit Stalker") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "{4}{B}, {T}: Target player discards two cards. Activate only as a sorcery.\n" +
        "Channel — {5}{B}{B}, Discard this card: Target player discards four cards. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}{B}"), Costs.Tap)
        val t = target(Targets.Player)
        effect = Patterns.Hand.discardCards(2, t)
        timing = TimingRule.SorcerySpeed
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}{B}{B}"), Costs.DiscardSelf)
        val t = target(Targets.Player)
        effect = Patterns.Hand.discardCards(4, t)
        timing = TimingRule.SorcerySpeed
        activateFromZone = Zone.HAND
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "69"
        artist = "Hideaki Takamura"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d3cc092-b673-4f4e-b9a8-8e60ff562dbd.jpg?1783944155"
    }
}
