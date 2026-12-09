package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Thoughtcutter Agent — Shards of Alara #201 (canonical printing)
 * {U}{B} · Artifact Creature — Human Rogue · 1/1
 *
 * {U}{B}, {T}: Target player loses 1 life and reveals their hand.
 */
val ThoughtcutterAgent = card("Thoughtcutter Agent") {
    manaCost = "{U}{B}"
    colorIdentity = "UB"
    typeLine = "Artifact Creature — Human Rogue"
    power = 1
    toughness = 1
    oracleText = "{U}{B}, {T}: Target player loses 1 life and reveals their hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}{B}"), Costs.Tap)
        val player = target(Targets.Player)
        effect = Effects.LoseLife(1, player) then Effects.RevealHand(player)
        description = "{U}{B}, {T}: Target player loses 1 life and reveals their hand."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "201"
        artist = "Cyril Van Der Haegen"
        flavorText = "Agents of the Architects of Will mark their victims as a reminder that their secrets are secret no longer."
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c9af048-43c2-44ff-9ca0-2a81609a4e91.jpg?1783942538"
    }
}
