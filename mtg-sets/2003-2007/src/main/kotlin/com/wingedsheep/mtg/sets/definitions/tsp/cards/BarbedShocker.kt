package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Barbed Shocker
 * {3}{R}
 * Creature — Insect
 * 2/2
 * Trample, haste
 * Whenever this creature deals damage to a player, that player discards all the cards in their
 * hand, then draws that many cards.
 *
 * Any damage, not just combat damage. "That many" is the number of cards actually discarded
 * ([Patterns.Hand.discardedHand]'s count), not the damage dealt — Collective Defiance's shape,
 * aimed at the damaged player.
 */
val BarbedShocker = card("Barbed Shocker") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Insect"
    oracleText = "Trample, haste\nWhenever this creature deals damage to a player, that player discards " +
        "all the cards in their hand, then draws that many cards."
    power = 2
    toughness = 2

    keywords(Keyword.TRAMPLE, Keyword.HASTE)

    triggeredAbility {
        val damagedPlayer = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        trigger = Triggers.self.dealsDamage(Recipient.AnyPlayer)
        effect = Patterns.Hand.discardHand(damagedPlayer) then
            Effects.DrawCards(Patterns.Hand.discardedHand.count, damagedPlayer)
        description = "Whenever this creature deals damage to a player, that player discards all the " +
            "cards in their hand, then draws that many cards."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "144"
        artist = "Tony Szczudlo"
        flavorText = "Fervid shamans willingly submit to shockers in hopes of glimpsing the fortunes of the future."
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41b6f45a-7219-4b59-bf0a-9e374599ae5e.jpg?1783943224"
        ruling(
            "2006-09-25",
            "The number of cards the player draws is equal to the number of cards they discarded, not " +
                "the amount of damage dealt by Barbed Shocker."
        )
    }
}
