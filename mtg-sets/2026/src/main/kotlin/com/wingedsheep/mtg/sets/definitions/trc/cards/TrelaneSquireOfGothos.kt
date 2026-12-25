package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost

val TrelaneSquireOfGothos = card("Trelane, Squire of Gothos") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Q"
    power = 4
    toughness = 5
    oracleText = "Vigilance (Attacking doesn't cause this creature to tap.)\n" +
        "Ward {2} (Whenever this creature becomes the target of a spell or ability an opponent controls, " +
        "counter it unless that player pays {2}.)\n" +
        "Trelane can't be blocked."

    keywords(Keyword.VIGILANCE)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    flags(AbilityFlag.CANT_BE_BLOCKED)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "195"
        artist = "Joel Chaim Holtzman"
        flavorText = "\"I've been looking in on the doings on your lively little Earth.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3ff8a24f-2771-454b-abb3-619b1c56f7e9.jpg?1784065404"
    }
}
