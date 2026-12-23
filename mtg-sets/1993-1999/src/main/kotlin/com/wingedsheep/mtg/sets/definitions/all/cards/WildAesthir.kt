package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WildAesthir = card("Wild Aesthir") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird"
    power = 1
    toughness = 1
    oracleText = "Flying, first strike\n" +
        "{W}{W}: This creature gets +2/+0 until end of turn. Activate only once each turn."

    keywords(Keyword.FLYING, Keyword.FIRST_STRIKE)

    activatedAbility {
        cost = Costs.Mana("{W}{W}")
        effect = Effects.ModifyStats(2, 0, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "21a"
        artist = "Greg Simanson"
        flavorText = "\"High in the Karplusans, death is swift and razor-clawed.\"\n—Arna Kennerüd, Skycaptain"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd0decda-d77a-4b7b-8ca4-08528d476f51.jpg?1783947198"
    }
}
