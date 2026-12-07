package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Chandra Ablaze
 * {4}{R}{R}
 * Legendary Planeswalker — Chandra
 * Loyalty 5
 * +1: Discard a card. If a red card is discarded this way, Chandra deals 4 damage to any target.
 * −2: Each player discards their hand, then draws three cards.
 * −7: Cast any number of red instant and/or sorcery cards from your graveyard without paying their
 * mana costs.
 *
 * +1 is Civilized Scholar's choose-from-hand → discard → `whenMatches` pipeline; the target is chosen
 * on activation, and the color check reads exactly the card discarded this way (an empty hand
 * discards nothing and deals no damage). −2 is Wheel of Fortune's two `ForEachPlayer` passes, so
 * every hand is gone before anyone draws. −7 gathers the red instants and sorceries in your
 * graveyard and casts any number of them during resolution, ignoring sorcery timing (ruling).
 */
val ChandraAblaze = card("Chandra Ablaze") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Planeswalker — Chandra"
    startingLoyalty = 5
    oracleText = "+1: Discard a card. If a red card is discarded this way, Chandra deals 4 damage to any target.\n" +
        "−2: Each player discards their hand, then draws three cards.\n" +
        "−7: Cast any number of red instant and/or sorcery cards from your graveyard without paying their mana costs."

    loyaltyAbility(+1) {
        val anyTarget = target(Targets.Any)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
            val discarded = chooseExactly(1, from = hand, prompt = "Choose a card to discard")
            discard(discarded)
            run(
                Effects.If(
                    condition = whenMatches(discarded, GameObjectFilter.Any.withColor(Color.RED)),
                    then = Effects.DealDamage(4, anyTarget),
                )
            )
        }
        description = "Discard a card. If a red card is discarded this way, Chandra deals 4 damage to any target."
    }

    loyaltyAbility(-2) {
        effect = Effects.ForEachPlayer(Player.Each, Patterns.Hand.discardHand()) then
            Effects.ForEachPlayer(Player.Each, Effects.DrawCards(3))
        description = "Each player discards their hand, then draws three cards."
    }

    loyaltyAbility(-7) {
        effect = Effects.Pipeline {
            val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You))
            val castable = filter(graveyard, GameObjectFilter.InstantOrSorcery.withColor(Color.RED))
            run(Effects.CastAnyNumberFromCollectionWithoutPayingCost(castable))
        }
        description = "Cast any number of red instant and/or sorcery cards from your graveyard without paying their mana costs."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "120"
        artist = "Steve Argyle"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43da8995-77da-4ec4-94a5-5e7932a3c969.jpg?1783942147"
        ruling(
            "2009-10-01",
            "If you activate Chandra Ablaze's first ability, you don't discard a card until the ability resolves. " +
                "You may activate the ability even if your hand is empty. You choose a target as you activate the " +
                "ability even if you have no red cards in hand at that time."
        )
        ruling(
            "2009-10-01",
            "As the first ability resolves, nothing happens if your hand is empty. But if you have any cards in " +
                "hand, you must discard one. If you discard a nonred card, Chandra doesn't deal any damage."
        )
        ruling(
            "2009-10-01",
            "If the creature targeted by the first ability is an illegal target by the time it resolves, the " +
                "entire ability doesn't resolve. You won't discard a card."
        )
        ruling(
            "2009-10-01",
            "You may activate Chandra's second ability even if your hand is empty. As it resolves, a player whose " +
                "hand is empty simply draws three cards."
        )
        ruling(
            "2009-10-01",
            "You cast red instant cards and red sorcery cards from your graveyard as part of the resolution of " +
                "Chandra Ablaze's third ability. You don't choose which ones to cast until you're actually doing so " +
                "as the ability resolves. You cast only the ones you want to, and you may cast them in any order. " +
                "Timing restrictions based on the card's type (if it's a sorcery) are ignored. Other restrictions " +
                "are not (such as \"Cast [this card] only during combat\"). Each card you cast this way is put on " +
                "the stack, then the ability finishes resolving. Those spells will then resolve as normal, one at a " +
                "time, in the opposite order that they were put on the stack. They'll go back to the graveyard as " +
                "they resolve."
        )
        ruling(
            "2009-10-01",
            "If you cast a card \"without paying its mana cost,\" you can't pay any alternative costs. You can pay " +
                "additional costs, such as kicker costs."
        )
    }
}
