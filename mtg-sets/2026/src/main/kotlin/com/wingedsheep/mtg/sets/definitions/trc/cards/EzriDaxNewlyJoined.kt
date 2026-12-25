package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions

val EzriDaxNewlyJoined = card("Ezri Dax, Newly Joined") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Trill Advisor"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "You may have Ezri Dax enter as a copy of any creature card in your graveyard that was put there " +
        "from the battlefield this turn, except her name is Ezri Dax, Newly Joined and she's a legendary " +
        "Trill in addition to her other types."

    keywords(Keyword.FLASH)

    replacementEffect(
        EntersAsCopy(
            copyFromZone = Zone.GRAVEYARD,
            copyFilter = GameObjectFilter.Creature.ownedByYou().putIntoGraveyardFromBattlefieldThisTurn(),
            nameOverride = "Ezri Dax, Newly Joined",
            exceptions = CopyExceptions(
                addedSupertypes = setOf(Supertype.LEGENDARY),
                addedSubtypes = setOf(Subtype("Trill"))
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Lius Lasahido"
        flavorText = "\"It'll be just like old times! Except different.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f46512c2-0d03-406d-a37c-5e4cb8d5a465.jpg?1793111694"
        ruling("2026-10-07", "Treat Ezri Dax as though she were the chosen card entering the battlefield, except she's also a legendary Trill named Ezri Dax, Newly Joined. Any \"As [this creature] enters,\" \"[This creature] enters with,\" and \"When [this creature] enters\" abilities of the chosen card will work.")
        ruling("2026-10-07", "If the copied card has {X} in its mana cost, X is 0.")
    }
}
