package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ActivatedSleeper = card("Activated Sleeper") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Shapeshifter"
    power = 0
    toughness = 0
    oracleText = "Flash\n" +
        "You may have this creature enter as a copy of any creature card in a graveyard that was put there " +
        "from the battlefield this turn, except it's a Phyrexian in addition to its other types."

    keywords(Keyword.FLASH)

    replacementEffect(
        EntersAsCopy(
            copyFilter = GameObjectFilter.Creature.putIntoGraveyardFromBattlefieldThisTurn(),
            copyFromZone = Zone.GRAVEYARD,
            additionalSubtypes = listOf("Phyrexian")
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Mathias Kollros"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/343d01cf-9806-4c2d-a993-ddc9ed248d7f.jpg?1783921470"
        ruling("2022-09-09", "You don't have to choose a card to copy. If you don't, Activated Sleeper enters the battlefield as a 0/0 creature and is probably put into your graveyard immediately, unless something is increasing its toughness to keep it alive.")
        ruling("2022-09-09", "If the chosen creature card has {X} in its mana cost, X is considered to be zero.")
        ruling("2022-09-09", "Treat Activated Sleeper as though it were the chosen card entering the battlefield, except it's also a Phyrexian. Any \"As [this creature] enters the battlefield,\" \"[This creature] enters the battlefield with,\" and \"When [this creature] enters the battlefield\" abilities of the chosen card will work.")
    }
}
