package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GoblinScouts = card("Goblin Scouts") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Create three 1/1 red Goblin Scout creature tokens with mountainwalk. (They can't be blocked as " +
        "long as defending player controls a Mountain.)"

    spell {
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Goblin", "Scout"),
            keywords = setOf(Keyword.MOUNTAINWALK),
            count = 3
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "178"
        artist = "Geofrey Darrow"
        flavorText = "\"Pathetic—like I wouldn't know a goblin painted up to look like a dwarf!\"\n—Pashad ibn Asim, Suq'Ata trader"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4b87068-aaa6-41de-9b9a-76ca4210a485.jpg?1783947077"
        ruling("2008-08-01", "The tokens have ‘Mountainwalk’ in their text, and will be affected by text-changing effects accordingly.")
        ruling("2004-10-04", "The tokens are of creature type Goblin and Scout. They are affected by things that affect Goblins.")
    }
}
