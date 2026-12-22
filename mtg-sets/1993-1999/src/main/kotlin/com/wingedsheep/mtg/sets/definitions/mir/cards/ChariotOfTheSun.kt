package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ChariotOfTheSun = card("Chariot of the Sun") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Until end of turn, target creature you control gains flying and has base toughness 1."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val creature = target(TargetFilter.Creature.youControl())
        effect = Effects.GrantKeyword(Keyword.FLYING, creature) then
            Effects.SetBaseToughness(creature, DynamicAmounts.fixed(1), Duration.EndOfTurn)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "297"
        artist = "Gerry Grace"
        flavorText = "\"Sun follows Moon until she tires, then carries her until she's strong / and runs ahead of him again.\"\n—\"Love Song of Night and Day\""
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e3bc470-cfcc-4835-b46f-c08d698ee1ab.jpg?1783947044"
        ruling("2004-10-04", "The entire effect lasts until end of turn, not just the toughness reduction.")
    }
}
