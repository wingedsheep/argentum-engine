package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NantukoMonastery = card("Nantuko Monastery") {
    colorIdentity = "WG"
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "Threshold — {G}{W}: This land becomes a 4/4 green and white Insect Monk creature with first strike until end of turn. It's still a land. Activate only if there are seven or more cards in your graveyard."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{G}{W}")
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.CardsInGraveyardAtLeast(7)))
        effect = Effects.BecomeCreature(
            power = 4,
            toughness = 4,
            keywords = setOf(Keyword.FIRST_STRIKE),
            colors = setOf(Color.GREEN.name, Color.WHITE.name),
        ) then
            Effects.AddSubtype("Insect", EffectTarget.Self) then
            Effects.AddSubtype("Monk", EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "142"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb870406-9d59-4493-9f81-0f4b84642001.jpg"
        ruling("2022-12-08", "The land keeps its abilities when it becomes a creature.")
        ruling("2022-12-08", "Once you activate the ability, reducing your graveyard below seven cards will not stop the land from becoming or remaining a creature that turn.")
        ruling("2022-12-08", "Once animated, the land needs haste to attack or tap for mana unless you have controlled it continuously since your most recent turn began.")
    }
}
