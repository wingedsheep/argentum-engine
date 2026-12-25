package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantSupertype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val RimefeatherOwl = card("Rimefeather Owl") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Snow Creature — Bird"
    oracleText = "Flying\n" +
        "Rimefeather Owl's power and toughness are each equal to the number of snow permanents on the battlefield.\n" +
        "{1}{S}: Put an ice counter on target permanent.\n" +
        "Permanents with ice counters on them are snow."

    keywords(Keyword.FLYING)

    dynamicStats(DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Permanent.snow()).count())

    activatedAbility {
        cost = Costs.Mana("{1}{S}")
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.AddCounters(CounterType.ICE, 1, permanent)
    }

    staticAbility {
        ability = GrantSupertype("SNOW", GroupFilter(GameObjectFilter.Permanent.withCounter(CounterType.ICE)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Kensuke Okabayashi"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e8e3552-a251-4a80-b0bb-a96a9f8a4c56.jpg?1783943357"
        ruling("2006-07-15", "Rimefeather Owl’s last ability affects all permanents with ice counters on them, whether or not it put the ice counters on them.")
    }
}
