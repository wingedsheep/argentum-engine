package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Progenitor's Icon — The Lost Caverns of Ixalan Commander #100 (earliest printing)
 * {3} · Artifact
 *
 * As this artifact enters, choose a creature type.
 * {T}: Add one mana of any color.
 * {T}: The next spell of the chosen type you cast this turn can be cast as though it had flash.
 *
 * The flash grant is the one-shot `GrantFlashToNextSpell` (Quicken's), filtered to spells of the
 * chosen type. The grant is read at cast time, so its executor binds "the chosen type" to the
 * type chosen on the Icon as the ability resolves — the grant keeps working after the Icon
 * leaves, and an Icon with no chosen type grants nothing (2023-11-10 ruling).
 */
val ProgenitorsIcon = card("Progenitor's Icon") {
    manaCost = "{3}"
    typeLine = "Artifact"
    oracleText = "As this artifact enters, choose a creature type.\n" +
        "{T}: Add one mana of any color.\n" +
        "{T}: The next spell of the chosen type you cast this turn can be cast as though it had flash."

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.GrantFlashToNextSpell(GameObjectFilter.Any.withChosenSubtype())
        description = "The next spell of the chosen type you cast this turn can be cast as though it had flash."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Stella Spente"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48104961-2090-435a-8d0e-6115e051b05c.jpg?1783913904"
        ruling(
            "2023-11-10",
            "If Progenitor's Icon is somehow on the battlefield without a chosen type, its last ability won't do anything."
        )
    }
}
