package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val AncientHydra = card("Ancient Hydra") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Hydra"
    power = 5
    toughness = 1
    oracleText = "Fading 5 (This creature enters with five fade counters on it. At the beginning of your upkeep, " +
        "remove a fade counter from it. If you can't, sacrifice it.)\n" +
        "{1}, Remove a fade counter from this creature: It deals 1 damage to any target."

    keywordAbility(KeywordAbility.fading(5))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.RemoveCounterFromSelf(CounterType.FADE))
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "76"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5de57c84-38b9-4606-b934-0ab270496582.jpg?1783945823"
    }
}
