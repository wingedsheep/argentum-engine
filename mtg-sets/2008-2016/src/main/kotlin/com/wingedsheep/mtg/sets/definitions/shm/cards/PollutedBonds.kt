package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Polluted Bonds
 * {3}{B}{B}
 * Enchantment
 *
 * Whenever a land an opponent controls enters, that player loses 2 life and you gain 2 life.
 *
 * - "That player" is the entering land's controller ([EffectTarget.ControllerOfTriggeringEntity]),
 *   not its owner: a land an opponent controls but you own still costs them the life.
 */
val PollutedBonds = card("Polluted Bonds") {
    manaCost = "{3}{B}{B}"
    typeLine = "Enchantment"
    oracleText = "Whenever a land an opponent controls enters, that player loses 2 life and you gain 2 life."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.opponentControls()).enters()
        effect = Effects.LoseLife(2, EffectTarget.ControllerOfTriggeringEntity) then
            Effects.GainLife(2)
        description = "Whenever a land an opponent controls enters, that player loses 2 life and you gain 2 life."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "Michael Sutfin"
        flavorText = "The mystic bond between spellcasters and the land is just as vulnerable to attack as the casters themselves."
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c6439222-de30-44cd-a53f-a7de0cb00b8f.jpg"
    }
}
