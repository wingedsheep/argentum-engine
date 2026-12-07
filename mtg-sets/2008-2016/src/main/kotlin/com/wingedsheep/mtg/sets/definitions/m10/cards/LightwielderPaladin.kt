package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Lightwielder Paladin
 * {3}{W}{W}
 * Creature — Human Knight
 * 4/4
 * First strike
 * Whenever this creature deals combat damage to a player, you may exile target black or red
 * permanent that player controls.
 *
 * "That player" is the player just dealt combat damage — `controlledByTriggeringPlayer()`.
 */
val LightwielderPaladin = card("Lightwielder Paladin") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 4
    toughness = 4
    oracleText = "First strike (This creature deals combat damage before creatures without first strike.)\n" +
        "Whenever this creature deals combat damage to a player, you may exile target black or red permanent that player controls."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(
            TargetFilter(
                GameObjectFilter.Permanent.withAnyColor(Color.BLACK, Color.RED).controlledByTriggeringPlayer()
            )
        )
        effect = Effects.May(Effects.Exile(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e4146a2-08a2-4a9c-b208-a2d02c68e713.jpg?1783942401"
        ruling(
            "2009-10-01",
            "Lands are colorless (even if their frames have some colored elements to them). You can't target a " +
                "Swamp, a Mountain, or any other land with Lightwielder Paladin's ability (unless some other effect " +
                "has turned that land black or red)."
        )
    }
}
