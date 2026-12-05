package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Grotag Thrasher
 * {4}{R}
 * Creature — Lizard
 * 3/3
 * Whenever this creature attacks, target creature can't block this turn.
 *
 * Canonical printing lives in Worldwake (the earliest real printing).
 */
val GrotagThrasher = card("Grotag Thrasher") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature attacks, target creature can't block this turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature)
        effect = Effects.CantBlock(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "83"
        artist = "Jesper Ejsing"
        flavorText = "The goblin fancied himself a rider. The lizard was happy with its new flail."
        imageUri = "https://cards.scryfall.io/normal/front/9/2/9275cb0a-e777-40f8-934a-a3f6e6071ec6.jpg"
    }
}
