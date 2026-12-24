package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GrantChosenSubtype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Conspiracy — Mercadian Masques #127
 * {3}{B}{B} · Enchantment
 *
 * As this enchantment enters, choose a creature type.
 * Creatures you control are the chosen type. The same is true for creature spells you control and
 * creature cards you own that aren't on the battlefield.
 *
 * Arcane Adaptation's shape without "in addition": the affected creatures, spells and cards lose their
 * other creature types (`replacesCreatureTypes`).
 */
val Conspiracy = card("Conspiracy") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose a creature type.\n" +
        "Creatures you control are the chosen type. The same is true for creature spells you control and " +
        "creature cards you own that aren't on the battlefield."

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    staticAbility {
        ability = GrantChosenSubtype(
            filter = GroupFilter.AllCreaturesYouControl,
            includeControlledSpells = true,
            includeOwnedCardsOutsideBattlefield = true,
            replacesCreatureTypes = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "127"
        artist = "Jeff Easley"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/411c9f22-2df0-4a63-b2be-fa02612a6ef8.jpg?1783945954"
        ruling(
            "2017-09-29",
            "Replacement effects that modify creatures of a certain type as they enter the battlefield will " +
                "apply (or not apply) after you apply this effect. For example, if Warrior is the chosen " +
                "creature type and you control Bramblewood Paragon, a Runeclaw Bear would enter the battlefield " +
                "with an additional +1/+1 counter."
        )
        ruling(
            "2013-09-20",
            "Affected spells, cards, and creatures lose all of their other creature types."
        )
        ruling(
            "2005-08-01",
            "\"Legend\" is no longer a creature type, and may not be chosen."
        )
        ruling(
            "2005-08-01",
            "If you choose Wall, then your creatures can still attack because creature types don't confer " +
                "abilities such as defender (any more than, say, choosing creature type Bird would confer " +
                "flying)."
        )
        ruling(
            "2004-10-04",
            "It does not replace any use of creature types in card text."
        )
        ruling(
            "2004-10-04",
            "This can grant a creature type to animated lands and artifacts that would otherwise have no " +
                "creature type."
        )
    }
}
