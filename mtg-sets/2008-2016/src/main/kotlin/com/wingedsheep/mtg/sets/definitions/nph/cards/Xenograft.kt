package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GrantChosenSubtype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Xenograft (NPH #51)
 * {4}{U}  Enchantment
 *
 * As this enchantment enters, choose a creature type.
 * Each creature you control is the chosen type in addition to its other types.
 */
val Xenograft = card("Xenograft") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose a creature type.\n" +
        "Each creature you control is the chosen type in addition to its other types."

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    staticAbility {
        ability = GrantChosenSubtype(filter = GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Daniel Ljunggren"
        flavorText = "\"I despise Vorinclex and his slobberings about 'evolution.' Only I know true progress.\"\n" +
            "—Jin-Gitaxias, Core Augur"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f52f08e1-b234-42e4-8f1f-485a4f6edb3b.jpg?1783941316"
        ruling("2011-06-01", "You must choose an existing _Magic_ creature type.")
        ruling("2011-06-01", "Creature cards not on the battlefield and creature spells are not affected.")
        ruling(
            "2017-09-29",
            "Replacement effects that modify creatures of a certain type as they enter the battlefield will apply " +
                "(or not apply) after you apply this effect. For example, if Warrior is the chosen creature type and " +
                "you control Bramblewood Paragon, a Runeclaw Bear would enter the battlefield with an additional " +
                "+1/+1 counter."
        )
    }
}
