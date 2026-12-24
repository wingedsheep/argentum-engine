package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FaerieBladecrafter = card("Faerie Bladecrafter") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Faerie Rogue"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever one or more Faeries you control deal combat damage to a player, put a +1/+1 counter on " +
        "this creature.\n" +
        "When this creature dies, each opponent loses X life and you gain X life, where X is its power."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.youControl().withSubtype("Faerie")).dealsCombatDamage(Recipient.AnyPlayer, batch = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.LoseLife(DynamicAmounts.sourcePower(), EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(DynamicAmounts.sourcePower())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Jodie Muir"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/fffdf7f3-a230-417a-883a-069aabcbcca7.jpg?1783914987"
        ruling("2023-09-01", "Use Faerie Bladecrafter's power from when it was last on the battlefield to determine the value of X.")
        ruling("2023-09-01", "Normally, combat damage is dealt all at the same time. In that case, Faerie Bladecrafter's first triggered ability triggers once for each player that Faeries you control dealt combat damage to, regardless of how many creatures were dealing that damage. If any of those Faeries have double strike or first strike, the ability will trigger once for each player dealt damage in each combat damage step.")
    }
}
