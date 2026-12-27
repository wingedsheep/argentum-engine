package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats

val Shuko = card("Shuko") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+0.\n" +
        "Equip {0} ({0}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = ModifyStats(1, 0)
    }

    equipAbility("{0}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "159"
        artist = "Greg Hildebrandt"
        flavorText = "\"One scratch on a wall meant safe passage, two that the target had already been raided, and three warned of a trap.\"\n—*Weaponry of Kamigawa*"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a47456b8-cef8-4085-90b1-92788e16fd27.jpg?1783944176"
        ruling("2013-04-15", "You may activate this card’s equip ability targeting the creature that it is currently attached to, even if it’s the only creature you control. Since the equip ability costs zero, you can do this as many times as you like during your main phases, though it generally won’t do anything.")
    }
}
