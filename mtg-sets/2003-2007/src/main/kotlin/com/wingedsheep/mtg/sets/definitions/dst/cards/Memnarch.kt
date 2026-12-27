package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Memnarch = card("Memnarch") {
    manaCost = "{7}"
    colorIdentity = "U"
    typeLine = "Legendary Artifact Creature — Wizard"
    power = 4
    toughness = 5
    oracleText = "{1}{U}{U}: Target permanent becomes an artifact in addition to its other types. (This effect " +
        "lasts indefinitely.)\n" +
        "{3}{U}: Gain control of target artifact. (This effect lasts indefinitely.)"

    activatedAbility {
        cost = Costs.Mana("{1}{U}{U}")
        val t = target(TargetFilter.Permanent)
        effect = Effects.AddCardType("ARTIFACT", t)
    }

    activatedAbility {
        cost = Costs.Mana("{3}{U}")
        val t = target(TargetFilter.Artifact)
        effect = Effects.GainControl(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "129"
        artist = "Carl Critchlow"
        flavorText = "In the blur between metal and flesh, Memnarch found madness."
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57ae2417-b859-4254-a3a5-6bff159447ca.jpg?1783944422"
        ruling("2004-12-01", "The effects of Memnarch’s abilities don’t end at end of turn, and they don’t end when Memnarch leaves the battlefield. Both effects last until the affected permanent leaves the battlefield.")
        ruling("2004-12-01", "You can use the first ability on a nonartifact permanent, wait for the ability to resolve, and then use the second ability on that permanent.")
    }
}
