package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val HauntingApparition = card("Haunting Apparition") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Spirit"
    toughness = 2
    oracleText = "Flying\n" +
        "As this creature enters, choose an opponent.\n" +
        "Haunting Apparition's power is equal to 1 plus the number of green creature cards in the chosen " +
        "player's graveyard."

    keywords(Keyword.FLYING)
    replacementEffect(EntersWithChoice(ChoiceType.OPPONENT))

    dynamicPower(
        DynamicAmounts.zone(Player.ChosenOpponent, Zone.GRAVEYARD, GameObjectFilter.Creature.withColor(Color.GREEN)).count(),
        offset = 1
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "267"
        artist = "Chippy"
        flavorText = "Like some foul herdbeast, it grazes on the dead."
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8ce9c58f-6470-4e0f-8f6b-457fbaac7451.jpg?1783947053"
        ruling("2004-10-04", "You choose one opposing player when it enters and it only affects that one player. This choice is not changed even if this card changes controllers. This card becomes useless but stays on the battlefield if the chosen player leaves the game.")
    }
}
