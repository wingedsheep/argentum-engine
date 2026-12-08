package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Kaleidostone
 * {2}
 * Artifact
 * When this artifact enters, draw a card.
 * {5}, {T}, Sacrifice this artifact: Add {W}{U}{B}{R}{G}.
 */
val Kaleidostone = card("Kaleidostone") {
    manaCost = "{2}"
    colorIdentity = "WUBRG"
    typeLine = "Artifact"
    oracleText = "When this artifact enters, draw a card.\n{5}, {T}, Sacrifice this artifact: Add {W}{U}{B}{R}{G}."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
        description = "When this artifact enters, draw a card."
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.AddMana(Color.WHITE) then
            Effects.AddMana(Color.BLUE) then
            Effects.AddMana(Color.BLACK) then
            Effects.AddMana(Color.RED) then
            Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
        description = "{5}, {T}, Sacrifice this artifact: Add {W}{U}{B}{R}{G}."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "137"
        artist = "Chippy"
        flavorText = "Once broken, who knows what worlds might grow from its shards?"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79826f7f-e46b-489d-8fcb-1712d36e8f60.jpg?1783942462"
    }
}
