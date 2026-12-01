package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Rage Extractor {4}{R/P} — Artifact
 *
 * Whenever you cast a spell with {H} in its mana cost, this artifact deals damage equal to that
 * spell's mana value to any target.
 *
 * `hasPhyrexianManaSymbol()` reads the printed symbols — Phyrexian and hybrid Phyrexian alike —
 * so the trigger fires however the pips were paid (ruling).
 */
val RageExtractor = card("Rage Extractor") {
    manaCost = "{4}{R/P}"
    colorIdentity = "R"
    typeLine = "Artifact"
    oracleText = "({R/P} can be paid with either {R} or 2 life.)\n" +
        "Whenever you cast a spell with {H} in its mana cost, this artifact deals damage equal to " +
        "that spell's mana value to any target."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.hasPhyrexianManaSymbol())
        val any = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.triggeringSpellManaValue(), any)
        description = "Whenever you cast a spell with {H} in its mana cost, Rage Extractor deals " +
            "damage equal to that spell's mana value to any target."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "91"
        artist = "Raymond Swanland"
        flavorText = "New Phyrexia is an engine that both consumes and creates malice."
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8cebc2c-a46b-4459-b62b-7fce1a744b11.jpg?1783941307"
        ruling("2011-06-01", "Rage Extractor's ability checks for any spell you cast with any Phyrexian mana symbol in its mana cost, regardless of that symbol's color or how the cost was paid.")
        ruling("2011-06-01", "To calculate the mana value of a card with Phyrexian mana symbols in its cost, count each Phyrexian mana symbol as 1.")
    }
}
