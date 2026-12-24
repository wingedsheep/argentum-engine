package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost

val RedGhostIntangibleGenius = card("Red Ghost, Intangible Genius") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Scientist Villain"
    power = 2
    toughness = 3
    oracleText = "Ward {2}\n" +
        "Red Ghost can't be blocked.\n" +
        "Whenever you draw your second card each turn, create a 3/3 red Ape Villain creature token with " +
        "haste."

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    staticAbility {
        ability = CantBeBlocked()
    }

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Ape", "Villain"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.HASTE),
            imageUri = "https://cards.scryfall.io/normal/front/b/0/b0212004-3d0b-4dcd-b166-e5f80cb150a1.jpg?1783902809"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "Nathaniel Himawan"
        flavorText = "\"To me, my Super Apes!\""
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35bae013-51e9-4047-91e3-3b366ad0764e.jpg?1783903265"
    }
}
