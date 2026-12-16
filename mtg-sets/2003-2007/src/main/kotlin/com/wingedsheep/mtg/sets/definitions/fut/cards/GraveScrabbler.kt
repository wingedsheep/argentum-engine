package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Grave Scrabbler
 * {3}{B}
 * Creature — Zombie
 * 2/2
 * Madness {1}{B}
 * When this creature enters, if its madness cost was paid, you may return target creature card
 * from a graveyard to its owner's hand.
 *
 * The intervening "if" reads [Conditions.MadnessCostWasPaid] (CR 702.35), which the engine stamps
 * on the spell when it is cast from exile for its madness cost and carries onto the permanent it
 * becomes. Cast from hand for {3}{B}, the trigger never goes on the stack. "From a graveyard" is
 * any graveyard; [Effects.Move] to [Zone.HAND] puts the card in its owner's hand.
 */
val GraveScrabbler = card("Grave Scrabbler") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 2
    toughness = 2
    oracleText = "Madness {1}{B} (If you discard this card, discard it into exile. When you do, cast it " +
        "for its madness cost or put it into your graveyard.)\n" +
        "When this creature enters, if its madness cost was paid, you may return target creature card " +
        "from a graveyard to its owner's hand."

    madness("{1}{B}")

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.MadnessCostWasPaid
        optional = true
        val t = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.Move(t, Zone.HAND)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "86"
        artist = "Dave Allsop"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f0a08a8-bbb9-4816-b03c-af4d729fce45.jpg?1783943110"
        ruling(
            "2021-03-19",
            "Grave Scrabbler's madness cost was paid if you cast it using its madness ability, " +
                "even if an effect changed the amount of mana you paid for that cost.",
        )
    }
}
