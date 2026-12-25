package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GeneralLeoCristophe = card("General Leo Cristophe") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier"
    power = 2
    toughness = 2
    oracleText = "When General Leo Cristophe enters, return up to one target creature card with mana value 3 or " +
        "less from your graveyard to the battlefield. Then put a +1/+1 counter on General Leo Cristophe " +
        "for each creature you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Creature.ownedByYou().manaValueAtMost(3), zone = Zone.GRAVEYARD), optional = true)
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD) then
            Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.creaturesYouControl(), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Lee Woo-chul"
        flavorText = "\"You're a human being before you're a soldier.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/9/39384ab7-54da-43e3-8fbc-5c171b7ca7f4.jpg?1783906369"
        ruling("2025-06-06", "If the target creature card is an illegal target as General Leo Cristophe's ability tries to resolve, it won't resolve and none of its effects will happen. You won't put +1/+1 counters on General Leo Cristophe.")
        ruling("2025-06-06", "If a card in your graveyard has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
    }
}
