package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Slavering Nulls — Worldwake #92 (canonical printing)
 * {1}{R} · Creature — Goblin Zombie · 2/1
 *
 * Whenever this creature deals combat damage to a player, if you control a Swamp, you may have
 * that player discard a card.
 *
 * "If you control a Swamp" is an intervening-if (checked when the trigger would fire and again on
 * resolution); "you may" is the controller's choice, and the damaged player picks the discard.
 */
val SlaveringNulls = card("Slavering Nulls") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Zombie"
    oracleText = "Whenever this creature deals combat damage to a player, if you control a Swamp, " +
        "you may have that player discard a card."
    power = 2
    toughness = 1

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        interveningIf = Conditions.YouControl(GameObjectFilter.Land.withSubtype("Swamp"))
        optional = true
        effect = Patterns.Hand.discardCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "92"
        artist = "Dave Kendall"
        flavorText = "Having lost their minds, they now want yours."
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71790058-3362-421f-b248-a3b2095100eb.jpg?1783942047"
    }
}
