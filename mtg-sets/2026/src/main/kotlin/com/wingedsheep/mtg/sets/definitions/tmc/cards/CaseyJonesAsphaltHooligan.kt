package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CaseyJonesAsphaltHooligan = card("Casey Jones, Asphalt Hooligan") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Berserker"
    power = 2
    toughness = 2
    oracleText = "Double strike (This creature deals both first-strike and regular combat damage.)\n" +
        "{4}: Double Casey Jones's power until end of turn. Any player may activate this ability."

    keywords(Keyword.DOUBLE_STRIKE)

    activatedAbility {
        cost = Costs.Mana("{4}")
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
        effect = Effects.ModifyStats(
            DynamicAmounts.powerOf(EffectTarget.Self), DynamicAmounts.fixed(0), EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "115"
        artist = "Jason Kiantoro"
        flavorText = "\"Two minutes for slashing, two minutes for hooking, and my personal favorite, two minutes for high-sticking.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2754751-031f-4682-86fd-ea9a60a33a05.jpg?1783904137"
        ruling("2026-01-27", "To double Casey Jones's power, he gets +X/+0, where X is his power when his last ability resolves.")
    }
}
