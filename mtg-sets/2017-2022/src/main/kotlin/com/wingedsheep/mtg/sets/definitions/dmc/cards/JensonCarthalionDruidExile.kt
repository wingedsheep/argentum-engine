package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val JensonCarthalionDruidExile = card("Jenson Carthalion, Druid Exile") {
    manaCost = "{G}{W}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Creature — Human Druid"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast a multicolored spell, scry 1. If that spell was all colors, create a 4/4 white " +
        "Angel creature token with flying and vigilance.\n" +
        "{5}, {T}: Add {W}{U}{B}{R}{G}."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Multicolored)
        effect = Effects.Scry(1) then
            Effects.If(Conditions.TriggeringSpellMatches(GameObjectFilter.Any.exactlyColors(5)), Effects.CreateToken(
            power = 4, toughness = 4, count = 1,
            creatureTypes = setOf("Angel"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.FLYING, Keyword.VIGILANCE),
                imageUri = "https://cards.scryfall.io/normal/front/f/8/f8ed0c17-c5e4-4d78-8eee-34c57dd7ce55.jpg?1783921133"
            ))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}"), Costs.Tap)
        effect = Effects.AddMana(Color.WHITE) then
            Effects.AddMana(Color.BLUE) then
            Effects.AddMana(Color.BLACK) then
            Effects.AddMana(Color.RED) then
            Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Livia Prima"
        flavorText = "He was born with the crescent-moon Mark of the Elder Druid, tying his fate to the druids of the Juniper Order."
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a67f32c-4c9a-4bda-92f4-037b99999777.jpg?1783921477"
    }
}
