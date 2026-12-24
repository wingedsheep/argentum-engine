package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EventidesShadow = card("Eventide's Shadow") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Remove any number of counters from among permanents on the battlefield. You draw cards and lose " +
        "life equal to the number of counters removed this way."

    spell {
        val counters = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Permanent).totalCounters()
        val removed = DynamicAmounts.storedNumber("before") - counters
        effect = Effects.StoreNumber("before", counters) then
            Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Permanent.withAnyCounter()),
                Effects.RemoveAnyNumberOfCounters(EffectTarget.IterationEntity)
            ) then
            Effects.StoreNumber("removed", removed) then
            Effects.DrawCards(DynamicAmounts.storedNumber("removed")) then
            Effects.LoseLife(DynamicAmounts.storedNumber("removed"), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Jabari Weathers"
        flavorText = "Ajani's heart went out to those changed by the aurora's tides. Having selfhood ripped away was still a painfully familiar feeling."
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c5d71a6-8e68-4aee-b781-486276d17fce.jpg?1783904606"
        ruling("2025-11-17", "Eventide's Shadow allows you to remove counters from permanents controlled by any player, not just permanents you control.")
    }
}
