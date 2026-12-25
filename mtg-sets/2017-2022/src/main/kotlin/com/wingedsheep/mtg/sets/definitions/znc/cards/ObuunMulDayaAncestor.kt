package com.wingedsheep.mtg.sets.definitions.znc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ObuunMulDayaAncestor = card("Obuun, Mul Daya Ancestor") {
    manaCost = "{1}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Elf Spirit"
    power = 3
    toughness = 3
    oracleText = "At the beginning of combat on your turn, up to one target land you control becomes an X/X " +
        "Elemental creature with trample and haste until end of turn, where X is Obuun's power. It's still " +
        "a land.\n" +
        "Landfall — Whenever a land you control enters, put a +1/+1 counter on target creature."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val land = target(TargetFilter(GameObjectFilter.Land.youControl()), optional = true)
        effect = Effects.BecomeCreature(
            target = land,
            power = DynamicAmounts.sourcePower(),
            toughness = DynamicAmounts.sourcePower(),
            keywords = setOf(Keyword.TRAMPLE, Keyword.HASTE),
            creatureTypes = setOf("Elemental"),
            duration = Duration.EndOfTurn
        )
        description = "At the beginning of combat on your turn, up to one target land you control becomes an " +
            "X/X Elemental creature with trample and haste until end of turn, where X is Obuun's power. " +
            "It's still a land."
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        val creature = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature)
        description = "Landfall — Whenever a land you control enters, put a +1/+1 counter on target creature."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Chris Rallis"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/8319b155-0fba-4d30-9481-bf01afbd3457.jpg?1783929495"
        ruling("2020-09-25", "Obuun's first ability can target a land that's already a creature. This overwrites any previous effects that set the land creature's power and/or toughness to specific values. Other effects that set these characteristics to specific values that start to apply after the ability resolves will overwrite that part of the effect.")
        ruling("2020-09-25", "Effects that modify the power or toughness of the land creature without setting it will apply to its new base power and toughness no matter when they started to take effect. The same is true for counters that change its power and toughness.")
        ruling("2020-09-25", "Obuun's first ability doesn't remove any abilities the land creature has.")
        ruling("2024-11-08", "A landfall ability doesn't trigger if a permanent already on the battlefield becomes a land.")
        ruling("2024-11-08", "A landfall ability triggers whenever a land you control enters for any reason. It triggers whenever you play a land, as well as whenever a spell or ability puts a land onto the battlefield under your control.")
        ruling("2024-11-08", "Whenever a land you control enters, each landfall ability of the permanents you control will trigger. You can put them   on the stack in any order. The last ability you put on the stack will be the first one to resolve (As a result, you can have those abilities resolve in the order of your choosing.).")
    }
}
