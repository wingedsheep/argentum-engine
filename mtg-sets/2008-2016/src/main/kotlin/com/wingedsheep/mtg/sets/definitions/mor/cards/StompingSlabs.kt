package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Stomping Slabs — Morningtide #107
 * {2}{R} · Sorcery
 *
 * Reveal the top seven cards of your library, then put those cards on the bottom of your library
 * in any order. If a card named Stomping Slabs was revealed this way, Stomping Slabs deals 7
 * damage to any target.
 *
 * Gather the top seven revealed → bottom of the library in the caster's order → gated on the
 * revealed collection holding a card named Stomping Slabs (the Loafing Giant "if a … was milled
 * this way" shape). The target is chosen on cast; with no Slabs revealed it takes no damage.
 */
val StompingSlabs = card("Stomping Slabs") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Reveal the top seven cards of your library, then put those cards on the bottom of " +
        "your library in any order. If a card named Stomping Slabs was revealed this way, Stomping " +
        "Slabs deals 7 damage to any target."

    spell {
        val anyTarget = target(Targets.Any)
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(7), revealed = true)
            toLibraryBottom(revealed)
            run(Effects.If(
                condition = whenMatches(revealed, GameObjectFilter.Any.named("Stomping Slabs")),
                then = Effects.DealDamage(7, anyTarget)
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "107"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/820f1acf-7f0c-4ee5-9f18-b5627aac7c81.jpg?1783942782"
        ruling(
            "2008-04-01",
            "If a card named Stomping Slabs wasn't revealed this way, Stomping Slabs deals no damage to its target."
        )
    }
}
