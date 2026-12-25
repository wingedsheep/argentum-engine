package com.wingedsheep.mtg.sets.definitions.yotj.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val JetCollector = card("Jet Collector") {
    manaCost = "{1}{G}"
    colorIdentity = "BG"
    typeLine = "Creature — Merfolk Scout"
    power = 2
    toughness = 2
    oracleText = "At the beginning of your second main phase, if four or more cards are in your graveyard, conjure " +
        "a card named Mox Jet into your hand. This ability triggers only once.\n" +
        "{X}{B}: Put target creature card with mana value X from your graveyard onto the battlefield with " +
        "a finality counter on it. Activate only as a sorcery."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.POSTCOMBAT_MAIN)
        triggersOnce = true
        interveningIf = Conditions.CardsInGraveyardAtLeast(4)
        effect = Effects.Conjure("Mox Jet")
    }

    activatedAbility {
        cost = Costs.Mana("{X}{B}")
        val t = target(TargetFilter(GameObjectFilter.Creature.manaValueEqualsDynamic(DynamicAmounts.xValue()).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD, addCounterType = CounterType.FINALITY)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Francis Tneh"
        flavorText = "\"Determination outlasts the cruel.\"\n—Amulet inscription"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d30a0113-f791-4dee-82c7-6b1f0dbc5392.jpg?1793878093"
    }
}
