package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PermanentsEnterTapped
import com.wingedsheep.sdk.scripting.TimingRule

val FalseFloor = card("False Floor") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters tapped.\n" +
        "Creatures enter tapped.\n" +
        "{2}, {T}, Exile this artifact: Exile all untapped creatures. Activate only as a sorcery."

    replacementEffect(EntersTapped())

    replacementEffect(PermanentsEnterTapped(
        appliesTo = EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Creature, to = Zone.BATTLEFIELD)
    ))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.ExileSelf)
        effect = Effects.Pipeline {
            exile(gather(GameObjectFilter.Creature.untapped()))
        }
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "James Paick"
        flavorText = "\"That performance was truly the pits.\"\n—Jetmir"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e6c8cc86-229b-45c3-bb68-f613636a55be.jpg?1783923345"
    }
}
