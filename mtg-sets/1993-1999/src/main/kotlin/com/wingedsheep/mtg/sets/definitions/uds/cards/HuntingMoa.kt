package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Hunting Moa — Urza's Destiny #109
 * {2}{G} · Creature — Bird Beast · 3/2
 *
 * Echo {2}{G} (At the beginning of your upkeep, if this came under your control since the beginning of
 * your last upkeep, sacrifice it unless you pay its echo cost.)
 * When this creature enters or dies, put a +1/+1 counter on target creature.
 */
val HuntingMoa = card("Hunting Moa") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Bird Beast"
    power = 3
    toughness = 2
    oracleText = "Echo {2}{G} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters or dies, put a +1/+1 counter on target creature."

    echo(ManaCost.parse("{2}{G}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature)
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        val creature = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "109"
        artist = "DiTerlizzi"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/926cefa1-3c5c-4bd6-859b-de620a3ee777.jpg?1783946062"
        ruling(
            "2004-10-04",
            "You get a +1/+1 counter both when it enters and when it goes to a graveyard from the " +
                "battlefield."
        )
    }
}
