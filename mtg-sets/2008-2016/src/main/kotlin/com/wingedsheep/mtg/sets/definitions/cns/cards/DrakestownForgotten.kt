package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val DrakestownForgotten = card("Drakestown Forgotten") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 0
    toughness = 0
    oracleText = "This creature enters with X +1/+1 counters on it, where X is the number of creature cards in all graveyards.\n" +
        "{2}{B}, Remove a +1/+1 counter from this creature: Target creature gets -1/-1 until end of turn."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.zone(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Creature).count()))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{B}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-1, -1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Steve Prescott"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7c62b27-35da-4c2b-b6b7-aeeb2f167899.jpg?1783939375"
        ruling("2014-05-29", "If Drakestown Forgotten enters the battlefield from a graveyard, it counts itself when determining the value of X.")
    }
}
