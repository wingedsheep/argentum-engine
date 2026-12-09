package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Marshdrinker Giant
 * {3}{G}{G}
 * Creature — Giant Warrior
 * 4/3
 * When this creature enters, destroy target Island or Swamp an opponent controls.
 */
val MarshdrinkerGiant = card("Marshdrinker Giant") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Giant Warrior"
    power = 4
    toughness = 3
    oracleText = "When this creature enters, destroy target Island or Swamp an opponent controls."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val land = target(TargetFilter.Land.withAnySubtype("Island", "Swamp").opponentControls())
        effect = Effects.Destroy(land)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "69"
        artist = "Daarken"
        flavorText = "When giants rise from their long slumbers, they rarely remember how fragile the waking world can be."
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04d1fbb7-aa02-4f56-8be7-88a3ba55f7d2.jpg?1783942679"
    }
}
