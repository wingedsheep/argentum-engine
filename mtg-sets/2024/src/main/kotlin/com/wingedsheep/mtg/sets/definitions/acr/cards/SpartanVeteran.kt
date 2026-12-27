package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SpartanVeteran = card("Spartan Veteran") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 1
    oracleText = "During your turn, this creature has first strike. (It deals combat damage before creatures without first strike.)\n" +
        "{2}: This creature gets +1/+0 until end of turn."

    staticAbility {
        condition = Conditions.IsYourTurn
        ability = GrantKeyword(Keyword.FIRST_STRIKE, Filters.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "292"
        artist = "Bartek Fedyczak"
        flavorText = "The Spartans attack relentlessly, giving their opponents no time to think or breathe."
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b16fba05-25d7-4495-a9f6-cec6b3aabbbd.jpg?1783910892"
    }
}
