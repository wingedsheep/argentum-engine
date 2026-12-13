package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SkipStepOrPhase
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gibbering Descent
 * {4}{B}{B}
 * Enchantment
 *
 * At the beginning of each player's upkeep, that player loses 1 life and discards a card.
 * Hellbent — Skip your upkeep step if you have no cards in hand.
 * Madness {2}{B}{B}
 *
 * The hellbent skip is asked as the upkeep step would begin, so discarding the last card to the
 * first ability doesn't cut that upkeep short.
 */
val GibberingDescent = card("Gibbering Descent") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player loses 1 life and discards a card.\n" +
        "Hellbent — Skip your upkeep step if you have no cards in hand.\n" +
        "Madness {2}{B}{B} (If you discard this card, discard it into exile. When you do, cast it for its madness cost or put it into your graveyard.)"

    madness("{2}{B}{B}")

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        val thatPlayer = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        effect = Effects.LoseLife(1, thatPlayer) then Effects.Discard(1, thatPlayer)
        description = "At the beginning of each player's upkeep, that player loses 1 life and discards a card."
    }

    staticAbility {
        condition = Conditions.EmptyHand
        ability = SkipStepOrPhase(TurnPart.UPKEEP_STEP)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Ittoku"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4839a0b-47db-4464-9e9a-0e976d468106.jpg?1783943115"
    }
}
