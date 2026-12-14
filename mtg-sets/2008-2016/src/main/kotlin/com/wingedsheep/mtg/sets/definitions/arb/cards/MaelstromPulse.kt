package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

/**
 * Maelstrom Pulse
 * {1}{B}{G}
 * Sorcery
 *
 * Destroy target nonland permanent and all other permanents with the same name as
 * that permanent.
 *
 * Resolution pipeline: gather the chosen target, capture its card name, then gather
 * every battlefield permanent sharing that name (via
 * [GameObjectFilter.namedFromVariable]) and destroy the whole group at once. The target
 * is gathered as itself: it is destroyed even when it has no name (a face-down permanent, a Room
 * with both doors locked).
 */
val MaelstromPulse = card("Maelstrom Pulse") {
    manaCost = "{1}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Sorcery"
    oracleText = "Destroy target nonland permanent and all other permanents with the same name as that permanent."

    spell {
        val target = target(TargetFilter.NonlandPermanent)
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            val chosenName = storeCardName(chosen)
            val sameNamed = gather(
                GameObjectFilter.Any.namedFromVariable(chosenName) or
                    GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEntity(target))
            )
            destroy(sameNamed)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "Anthony Francisco"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb651c3a-cb27-4b73-8eb6-b87d65211097.jpg?1782715800"
    }
}
