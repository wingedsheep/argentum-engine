package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction

val AdarkarUnicorn = card("Adarkar Unicorn") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "WU"
    typeLine = "Creature — Unicorn"
    power = 2
    toughness = 2
    oracleText = "{T}: Add {U} or {C}{U}. Spend this mana only to pay cumulative upkeep costs."

    for (withColorless in listOf(false, true)) {
        activatedAbility {
            cost = Costs.Tap
            val upkeep = ManaRestriction.CumulativeUpkeepOnly
            val blue = Effects.AddMana(Color.BLUE, 1, restriction = upkeep)
            effect = if (withColorless) Effects.AddColorlessMana(1, restriction = upkeep) then blue else blue
            manaAbility = true
            timing = TimingRule.ManaAbility
            val symbols = if (withColorless) "{C}{U}" else "{U}"
            description = "{T}: Add $symbols. Spend this mana only to pay cumulative upkeep costs."
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "1"
        artist = "Quinton Hoover"
        flavorText = "\"There is no nobler creature in all of Terisiare.\"\n—General Jarkeld, the Arctic Fox"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0ba7526f-dba8-4483-b925-946164fc0ae9.jpg?1783947531"
    }
}
