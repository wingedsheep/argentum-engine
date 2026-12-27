package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy

val StuntDouble = card("Stunt Double") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 0
    toughness = 0
    oracleText = "Flash\n" +
        "You may have this creature enter as a copy of any creature on the battlefield."

    keywords(Keyword.FLASH)
    replacementEffect(EntersAsCopy())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Joseph Meehan"
        flavorText = "No duelist is without equal in Paliano."
        imageUri = "https://cards.scryfall.io/normal/front/3/3/3344c1ea-e8b2-481e-b9eb-604c87e34925.jpg?1783937355"
        ruling("2016-08-23", "If the chosen creature is a token, Stunt Double copies the original characteristics of that token as stated by the effect that put the token onto the battlefield. Stunt Double isn’t a token.")
        ruling("2016-08-23", "If the copied creature has {X} in its mana cost, that X is considered to be 0.")
        ruling("2016-08-23", "Any enters-the-battlefield abilities of the copied creature will trigger when Stunt Double enters the battlefield. Any “as [this creature] enters the battlefield” or “[this creature] enters the battlefield with” abilities of the chosen creature will also work.")
        ruling("2016-08-23", "Stunt Double copies exactly what was printed on the original creature (unless that creature is copying something else or is a token; see below). It doesn’t copy whether that creature is tapped or untapped, whether it has any counters on it or any Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, or so on.")
        ruling("2016-08-23", "If Stunt Double somehow enters the battlefield at the same time as another creature, it can’t become a copy of that creature. You may choose only a creature that’s already on the battlefield.")
        ruling("2016-08-23", "You can choose not to copy anything. In that case, Stunt Double enters the battlefield as a 0/0 creature, and is put into the graveyard immediately (unless something else is raising its toughness).")
        ruling("2016-08-23", "If the chosen creature is copying something else (for example, if the chosen creature is another Stunt Double), then Stunt Double enters the battlefield as whatever the chosen creature copied.")
    }
}
