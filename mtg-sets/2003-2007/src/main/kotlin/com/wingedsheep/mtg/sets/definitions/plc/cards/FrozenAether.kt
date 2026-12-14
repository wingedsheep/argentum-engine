package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PermanentsEnterTapped

/**
 * Frozen Aether
 * {3}{U}
 * Enchantment
 *
 * Artifacts, creatures, and lands your opponents control enter tapped.
 *
 * The blue Kismet: one [PermanentsEnterTapped] replacement per card type. A permanent matching more
 * than one (an artifact creature) simply enters tapped once.
 */
val FrozenAether = card("Frozen Aether") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Artifacts, creatures, and lands your opponents control enter tapped."

    // Artifacts your opponents control enter tapped.
    replacementEffect(
        PermanentsEnterTapped(
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Artifact.opponentControls(),
                to = Zone.BATTLEFIELD,
            )
        )
    )

    // Creatures your opponents control enter tapped.
    replacementEffect(
        PermanentsEnterTapped(
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Creature.opponentControls(),
                to = Zone.BATTLEFIELD,
            )
        )
    )

    // Lands your opponents control enter tapped.
    replacementEffect(
        PermanentsEnterTapped(
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Land.opponentControls(),
                to = Zone.BATTLEFIELD,
            )
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "54"
        artist = "Dan Dos Santos"
        flavorText = "Gjornersen entertained his followers by taking bets on which would move first—the drowsing land wurm or the frozen goblins."
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e727bb9e-3510-4c8e-ac49-6d7217667a18.jpg?1783943158"
        ruling(
            "2007-02-01",
            "The appropriate permanents enter tapped. They do not enter untapped and then " +
                "immediately tap, therefore they do not trigger any effects due to tapping."
        )
        ruling("2007-02-01", "It affects all opponents.")
        ruling("2007-02-01", "Does not affect cards that phase in.")
        ruling(
            "2007-02-01",
            "It applies to cards and tokens that are put onto the battlefield by an effect, as well " +
                "as ones that are played from the player's hand."
        )
    }
}
