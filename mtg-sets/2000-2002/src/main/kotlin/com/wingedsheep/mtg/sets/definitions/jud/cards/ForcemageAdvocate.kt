package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ForcemageAdvocate = card("Forcemage Advocate") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur Shaman"
    power = 2
    toughness = 1
    oracleText = "{T}: Return target card from an opponent's graveyard to their hand. Put a +1/+1 counter on target creature."

    activatedAbility {
        cost = Costs.Tap
        val card = target(TargetFilter(GameObjectFilter.Any.ownedByOpponent(), zone = Zone.GRAVEYARD))
        val creature = target(TargetFilter.Creature)
        effect = Effects.ReturnToHandFromGraveyard(card) then
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "116"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1ad217fe-9309-4c67-8a6a-cfb8b1ce91f1.jpg"
    }
}
