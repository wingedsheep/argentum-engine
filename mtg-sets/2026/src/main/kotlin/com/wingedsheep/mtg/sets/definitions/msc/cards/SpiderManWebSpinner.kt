package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpiderManWebSpinner = card("Spider-Man, Web-Spinner") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Spider Human Hero"
    power = 2
    toughness = 3
    oracleText = "Double strike (This creature deals both first-strike and regular combat damage.)\n" +
        "Haste (This creature can attack and {T} as soon as he comes under your control.)\n" +
        "Whenever Spider-Man attacks, target creature can't block this turn."

    keywords(Keyword.DOUBLE_STRIKE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature)
        effect = Effects.CantBlock(t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "832"
        artist = "Junggeun Yoon"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/acf20da5-e460-4191-ad68-eae398bb7c5d.jpg?1783902999"
    }
}
