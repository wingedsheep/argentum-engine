package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantChosenSubtype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AshesOfTheFallen = card("Ashes of the Fallen") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As this artifact enters, choose a creature type.\n" +
        "Each creature card in your graveyard has the chosen creature type in addition to its other types."

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    staticAbility {
        ability = GrantChosenSubtype(
            filter = GroupFilter(GameObjectFilter.Creature.currentlyIn(Zone.GRAVEYARD)),
            includeOwnedCardsOutsideBattlefield = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "152"
        artist = "Dan Frazier"
        flavorText = "The ashes of the dead mingle with the soil, and both become as one."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d59df09f-d8b9-4398-a705-329b768d5004.jpg?1783944131"
        ruling("2005-06-01", "If Spirit is the chosen creature type, the soulshift ability will be able to target any creature card in your graveyard of the appropriate mana value. Suppose two creatures, including one with soulshift, are put into your graveyard from the battlefield at the same time. The Spirit creature type is added as the cards enter the graveyard, just before you choose the target for the soulshift ability.")
    }
}
