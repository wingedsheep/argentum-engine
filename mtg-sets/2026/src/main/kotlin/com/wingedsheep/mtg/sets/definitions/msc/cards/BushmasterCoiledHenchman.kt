package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BushmasterCoiledHenchman = card("Bushmaster, Coiled Henchman") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Snake Human Villain"
    power = 2
    toughness = 1
    oracleText = "Deathtouch\n" +
        "Each other creature you control with a +1/+1 counter on it has deathtouch."

    keywords(Keyword.DEATHTOUCH)

    staticAbility {
        ability = GrantKeyword(Keyword.DEATHTOUCH, GroupFilter(GameObjectFilter.Creature.youControl().withCounter(CounterType.PLUS_ONE_PLUS_ONE), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "716"
        artist = "Milivoj Ćeran"
        flavorText = "\"Lost my limbs in an accident. Roxxon labs put me back together as a snake. Zemo offers me a job . . . I go where I'm wanted.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e249024-f9d6-459e-ac2e-53209abb7d53.jpg?1783903041"
    }
}
