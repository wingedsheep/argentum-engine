package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dream Fracture
 * {1}{U}{U}
 * Instant
 * Counter target spell. Its controller draws a card.
 * Draw a card.
 *
 * Same shape as Countermand: "its controller" reads through `Player.ControllerOf`, which still
 * answers once the spell has been countered (and when it can't be countered and stays on the stack).
 */
val DreamFracture = card("Dream Fracture") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell. Its controller draws a card.\nDraw a card."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterSpell() then
            Effects.DrawCards(1, EffectTarget.PlayerRef(Player.ControllerOf("target spell"))) then
            Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "19"
        artist = "Howard Lyon"
        flavorText = "\"Creation is a paradox. It hatches from its opposite.\"\n—Olka, Mistmeadow witch"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4cfd71ff-d899-4f5b-b7df-ec47e2840be9.jpg?1783942692"
    }
}
