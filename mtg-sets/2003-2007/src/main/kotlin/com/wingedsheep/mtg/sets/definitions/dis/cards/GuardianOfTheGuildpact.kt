package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val GuardianOfTheGuildpact = card("Guardian of the Guildpact") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 3
    oracleText = "Protection from monocolored"

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Monocolored))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10"
        artist = "Fred Hooper"
        flavorText = "The magic of the Guildpact gives aegis to the spirits pressed into its service. Upon entering the afterlife, they find new focus and are charged with defending the Guildpact against those who would see it broken."
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8dd004b-01e4-4fe1-a164-9f2ea8d7d88e.jpg?1783943445"
    }
}
