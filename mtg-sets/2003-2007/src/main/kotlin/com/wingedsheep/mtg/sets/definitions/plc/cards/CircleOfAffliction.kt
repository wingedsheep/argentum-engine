package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Circle of Affliction
 * {1}{B}
 * Enchantment
 * As this enchantment enters, choose a color.
 * Whenever a source of the chosen color deals damage to you, you may pay {1}. If you do, target
 * player loses 1 life and you gain 1 life.
 *
 * The player is targeted as the ability triggers; the payment is offered as it resolves.
 */
val CircleOfAffliction = card("Circle of Affliction") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose a color.\n" +
        "Whenever a source of the chosen color deals damage to you, you may pay {1}. If you do, target " +
        "player loses 1 life and you gain 1 life."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    triggeredAbility {
        trigger = Triggers.you.isDealtDamage(GameObjectFilter.Any.sharingChosenColorWithSource())
        val player = target(Targets.Player)
        effect = Effects.MayPay(
            cost = Effects.PayMana("{1}"),
            then = Effects.LoseLife(1, player) then Effects.GainLife(1)
        )
        description = "Whenever a source of the chosen color deals damage to you, you may pay {1}. If you " +
            "do, target player loses 1 life and you gain 1 life."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "66"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f059cd0-7924-495e-bac4-021f0e46bb87.jpg?1783943156"
        ruling(
            "2007-02-01",
            "Each time a source deals damage to you, you may pay {1}. You can't pay more than {1}, even if " +
                "more than 1 damage was dealt."
        )
        ruling(
            "2007-02-01",
            "If several sources deal damage to you simultaneously (for example, several attacking " +
                "creatures), this ability triggers once for each source."
        )
        ruling(
            "2007-02-01",
            "The player you target doesn't have to be the controller of the source that dealt damage to you."
        )
        ruling(
            "2007-02-01",
            "If the damage reduces you to 0 or less life, you lose the game before Circle of Affliction's " +
                "ability has a chance to give you life."
        )
    }
}
