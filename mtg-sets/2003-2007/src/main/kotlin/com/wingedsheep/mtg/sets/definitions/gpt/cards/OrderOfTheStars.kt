package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GrantProtectionFromChosenColorToGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val OrderOfTheStars = card("Order of the Stars") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 0
    toughness = 1
    oracleText = "Defender (This creature can't attack.)\n" +
        "As this creature enters, choose a color.\n" +
        "This creature has protection from the chosen color."

    keywords(Keyword.DEFENDER)
    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    staticAbility {
        ability = GrantProtectionFromChosenColorToGroup(filter = GroupFilter.source())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "13"
        artist = "Heather Hudson"
        flavorText = "As stoic as the marble halls, as unblinking as the stars upon their shields."
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41981edd-df29-4ded-85d6-0d1a2a3a7a59.jpg"
    }
}
