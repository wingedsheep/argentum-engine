package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ConiferWurm = card("Conifer Wurm") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Snow Creature — Wurm"
    power = 4
    toughness = 4
    oracleText = "Trample\n" +
        "{3}{G}: This creature gets +X/+X until end of turn, where X is the number of snow permanents you control."

    keywords(Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.Mana("{3}{G}")
        val x = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.snow()).count()
        effect = Effects.ModifyStats(x, x, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "159"
        artist = "Raoul Vitale"
        flavorText = "During seasonal thaws, the wurms slough their skin against trees to promote growth."
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84f99d23-5d3e-4f36-b1c7-3a893e4b4c32.jpg?1783933099"
        ruling("2019-06-14", "Because Conifer Wurm is itself a snow permanent, its ability will usually give it at least +1/+1.")
        ruling("2019-06-14", "The value of X is determined only as Conifer Wurm's ability begins to resolve. It won't change later in the turn if the number of snow permanents you control changes.")
    }
}
