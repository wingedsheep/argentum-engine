package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Dire Undercurrents
 * {3}{U/B}{U/B}
 * Enchantment
 * Whenever a blue creature you control enters, you may have target player draw a card.
 * Whenever a black creature you control enters, you may have target player discard a card.
 *
 * Two independent triggers, so a blue-black creature fires both (per the 2008 ruling). The
 * "you may" is `optional = true`; the targeted player picks the card they discard.
 */
val DireUndercurrents = card("Dire Undercurrents") {
    manaCost = "{3}{U/B}{U/B}"
    typeLine = "Enchantment"
    oracleText = "Whenever a blue creature you control enters, you may have target player draw a card.\n" +
        "Whenever a black creature you control enters, you may have target player discard a card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withColor(Color.BLUE).youControl()).enters()
        optional = true
        val p = target(Targets.Player)
        effect = Effects.DrawCards(1, p)
        description = "Whenever a blue creature you control enters, you may have target player draw a card."
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withColor(Color.BLACK).youControl()).enters()
        optional = true
        val p = target(Targets.Player)
        effect = Effects.Discard(1, p)
        description = "Whenever a black creature you control enters, you may have target player discard a card."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "159"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d6fb3b2-eef2-4699-ab5e-ff7d8de2a1de.jpg?1783942733"
        ruling(
            "2008-05-01",
            "An object that's both of the listed colors will cause both abilities to trigger. " +
                "You can put them on the stack in either order.",
        )
    }
}
