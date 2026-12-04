package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Halt Order — Scars of Mirrodin #34
 * {2}{U} · Instant
 *
 * Counter target artifact spell.
 * Draw a card.
 */
val HaltOrder = card("Halt Order") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target artifact spell.\nDraw a card."

    spell {
        target(TargetFilter(GameObjectFilter.Artifact, zone = Zone.STACK))
        effect = Effects.CounterSpell() then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Izzy"
        flavorText = "An artificer's least favorite mind-missive may be \"I regret to inform you that the funding for your project has been cut.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7fed18af-7301-4d03-ba7c-e94f07f078b3.jpg"
    }
}
