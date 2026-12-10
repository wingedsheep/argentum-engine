package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Cragganwick Cremator
 * {2}{R}{R}
 * Creature — Giant Shaman
 * 5/4
 *
 * When this creature enters, discard a card at random. If you discard a creature card this way,
 * this creature deals damage equal to that card's power to target player or planeswalker.
 *
 * The target is chosen when the trigger goes on the stack; the random discard happens on
 * resolution (the Reckless Handling shape). The discarded card stays named in its pipeline
 * collection after it moves, so the creature check and the power read both look at the card
 * discarded this way — its power as it exists in the graveyard (ruling). An empty hand discards
 * nothing and deals no damage.
 */
val CragganwickCremator = card("Cragganwick Cremator") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Giant Shaman"
    power = 5
    toughness = 4
    oracleText = "When this creature enters, discard a card at random. If you discard a creature card " +
        "this way, this creature deals damage equal to that card's power to target player or planeswalker."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
            val discarded = chooseRandom(1, from = hand)
            discard(discarded)
            run(
                Effects.If(
                    condition = whenMatches(discarded, GameObjectFilter.Creature),
                    then = Effects.DealDamage(DynamicAmounts.powerOf(discarded.asTarget), victim),
                )
            )
        }
        description = "When this creature enters, discard a card at random. If you discard a creature " +
            "card this way, this creature deals damage equal to that card's power to target player or " +
            "planeswalker."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "87"
        artist = "Jeremy Enecio"
        flavorText = "Each night that his bowl fills, a village mourns."
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9297506-8656-483d-892e-217ecd8bab0c.jpg?1783942750"
        ruling(
            "2020-08-07",
            "You choose the target player or planeswalker when the ability is put onto the stack. You " +
                "won't know how much damage will be dealt until the ability resolves."
        )
        ruling(
            "2020-08-07",
            "If the target player or planeswalker is an illegal target by the time the ability tries to " +
                "resolve, the ability won't resolve. You won't discard a card."
        )
        ruling(
            "2020-08-07",
            "If you have no cards in hand when Cragganwick Cremator's ability resolves, you don't discard anything."
        )
        ruling(
            "2020-08-07",
            "Cragganwick Cremator deals damage equal to the discarded creature card's power as it exists " +
                "in your graveyard."
        )
    }
}
