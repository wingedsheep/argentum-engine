package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Kederekt Leviathan
 * {6}{U}{U}
 * Creature — Leviathan
 * 5/5
 * When this creature enters, return all other nonland permanents to their owners' hands.
 * Unearth {6}{U}
 */
val KederektLeviathan = card("Kederekt Leviathan") {
    manaCost = "{6}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Leviathan"
    power = 5
    toughness = 5
    oracleText = "When this creature enters, return all other nonland permanents to their owners' hands.\n" +
        "Unearth {6}{U} ({6}{U}: Return this card from your graveyard to the battlefield. It gains haste. " +
        "Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Group.returnAllToHand(
            GroupFilter(GameObjectFilter.NonlandPermanent, excludeSelf = true)
        )
    }

    unearth("{6}{U}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Mark Hyzer"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97e04b01-ba98-4b69-976e-9ab8be3b5f7a.jpg?1783942573"
    }
}
