package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Brine Elemental — Time Spiral #50
 * {4}{U}{U}
 * Creature — Elemental
 * 5/4
 * Morph {5}{U}{U}
 * When this creature is turned face up, each opponent skips their next untap step.
 *
 * `ForEachPlayer(EachOpponent, …)` rebinds the controller to each opponent in turn, so the skip
 * marker (`SkipNextStepOrPhase(UNTAP_STEP)`, defaulting to `Controller`) lands on every opponent.
 * The marker is counted, so two Brine Elementals turned face up skip the next two untap steps.
 */
val BrineElemental = card("Brine Elemental") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental"
    power = 5
    toughness = 4
    oracleText = "Morph {5}{U}{U} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)\n" +
        "When this creature is turned face up, each opponent skips their next untap step."

    triggeredAbility {
        trigger = Triggers.self.turnedFaceUp()
        effect = Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.SkipNextStepOrPhase(TurnPart.UNTAP_STEP)
        )
        description = "When this creature is turned face up, each opponent skips their next untap step."
    }

    morph = "{5}{U}{U}"

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "50"
        artist = "Stephen Tappin"
        flavorText = "Water calls to water, and the world is left exhausted and withered in its wake."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8dab2c73-501b-46c9-bc76-134b50d35bb8.jpg?1783943247"
        ruling(
            "2021-03-19",
            "Skipping your \"next\" untap step is cumulative. If a player turns two Brine Elementals face up on the same turn, that player's opponents will each skip their next two untap steps."
        )
        ruling(
            "2021-03-19",
            "If an effect says that something doesn't untap during its controller's next untap step, that effect applies to the next untap step that isn't skipped."
        )
    }
}
