package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val NightScythe = card("Night Scythe") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 3
    toughness = 1
    oracleText = "Flying\n" +
        "Invasion Beams — When this Vehicle enters, create a 2/2 black Necron Warrior artifact creature " +
        "token.\n" +
        "Crew 2 (Tap any number of creatures you control with total power 2 or more: This Vehicle becomes " +
        "an artifact creature until end of turn.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Necron", "Warrior"),
            colors = setOf(Color.BLACK),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/0/b/0b7f1064-04aa-4b32-adc5-f7733e056287.jpg?1783920661"
        )
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "162"
        artist = "Calder Moore"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a71531f-d4b6-4cc7-8193-b2f5bce33b21.jpg?1783920816"
    }
}
