package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val EnemyOfTheGuildpact = card("Enemy of the Guildpact") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 4
    toughness = 2
    oracleText = "Protection from multicolored"

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Multicolored))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "44"
        artist = "Fred Hooper"
        flavorText = "Guilds often exterminate those who saw or knew too much. Some vindictive souls retain their knowledge, using it in the afterlife to crush the guilded and the vile bargain that gives them power."
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3dcc7d53-2510-4322-969c-1e138287562c.jpg?1783943430"
    }
}
