package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.haunt
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SeizeTheSoul = card("Seize the Soul") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy target nonwhite, nonblack creature. Create a 1/1 white Spirit creature token with flying.\n" +
        "Haunt (When this spell card is put into a graveyard after resolving, exile it haunting target creature.)\n" +
        "When the creature this card haunts dies, destroy target nonwhite, nonblack creature. Create a 1/1 white Spirit creature token with flying."

    haunt {
        val creature = target(TargetFilter.Creature.notColor(Color.WHITE).notColor(Color.BLACK))
        effect = Effects.Destroy(creature) then Effects.CreateToken(
            power = 1, toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Spirit"),
            keywords = setOf(Keyword.FLYING),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/29bf245f-e8e0-4d32-8cd7-06d832609910.jpg"
        ruling("2006-02-01", "A \"nonwhite nonblack\" creature is a creature that's neither white nor black. It can be any other color or combination of colors, or it can be colorless.")
        ruling("2006-02-01", "If you can't choose a nonwhite nonblack creature to target when the haunted creature is put into a graveyard, or if the target becomes illegal, you don't get a token.")
    }
}
