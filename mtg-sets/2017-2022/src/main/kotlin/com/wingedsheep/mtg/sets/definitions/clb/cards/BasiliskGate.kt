package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val BasiliskGate = card("Basilisk Gate") {
    colorIdentity = ""
    typeLine = "Land — Gate"
    oracleText = "{T}: Add {C}.\n" +
        "{2}, {T}: Target creature gets +X/+X until end of turn, where X is the number of Gates you " +
        "control. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Gate")).count(), DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Gate")).count(), t)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "346"
        artist = "Julian Kok Joon Wen"
        flavorText = "The eastern passage into the city is filled with reminders that the patriars are literally looking down on you."
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a306025-d429-4006-b7ed-bdb287e83f57.jpg?1783922660"
    }
}
