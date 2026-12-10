package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Lurebound Scarecrow
 * {3}
 * Artifact Creature — Scarecrow
 * 4/4
 * As this creature enters, choose a color.
 * When you control no permanents of the chosen color, sacrifice this creature.
 *
 * The color is recorded by [EntersWithChoice] (ChoiceType.COLOR → CastChoicesComponent). The
 * sacrifice is a state-triggered ability (CR 603.8) over every permanent you control —
 * `sharingChosenColorWithSource` reads projected colors, and the colorless Scarecrow itself
 * only counts if something has made it that color.
 *
 * The `CastChoiceMade(COLOR)` guard implements the 2008-05-01 ruling: with no color chosen
 * (it became a Lurebound Scarecrow without entering as one) the condition is undefined and
 * never triggers.
 */
val LureboundScarecrow = card("Lurebound Scarecrow") {
    manaCost = "{3}"
    typeLine = "Artifact Creature — Scarecrow"
    power = 4
    toughness = 4
    oracleText = "As this creature enters, choose a color.\n" +
        "When you control no permanents of the chosen color, sacrifice this creature."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    stateTriggeredAbility {
        condition = Conditions.All(
            Conditions.CastChoiceMade(ChoiceSlot.COLOR),
            Conditions.YouControl(
                GameObjectFilter.Permanent.sharingChosenColorWithSource(),
                negate = true
            )
        )
        effect = Effects.SacrificeTarget(EffectTarget.Self)
        description = "When you control no permanents of the chosen color, sacrifice this creature"
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "256"
        artist = "Nils Hamm"
        flavorText = "It's a fool's race to run if all is lost if it be won."
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89503bf6-d720-4fd5-b2cf-fc1197bf0f16.jpg?1783942711"
        ruling(
            "2008-05-01",
            "If you control a Lurebound Scarecrow but no color was chosen for it (perhaps because your " +
                "Cemetery Puca turned into a Lurebound Scarecrow), the trigger condition will have an " +
                "undefined value in it. It'll never trigger, so you won't have to sacrifice the Scarecrow."
        )
    }
}
