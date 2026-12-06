package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Memoricide — Scars of Mirrodin #69
 * {3}{B} · Sorcery
 *
 * Choose a nonland card name. Search target player's graveyard, hand, and library for any number
 * of cards with that name and exile them. Then that player shuffles.
 *
 * Stain the Mind's shape without convoke: a nonland name pool, every match gathered across the
 * three zones, then the caster picks any number of them to exile.
 */
val Memoricide = card("Memoricide") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose a nonland card name. Search target player's graveyard, hand, and library for " +
        "any number of cards with that name and exile them. Then that player shuffles."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val chosenName = chooseCardName(pool = CardNamePool.NONLAND)
            val matches = gather(
                CardSource.FromMultipleZones(
                    zones = listOf(Zone.GRAVEYARD, Zone.HAND, Zone.LIBRARY),
                    player = player.asPlayer,
                    filter = GameObjectFilter.Any.namedFromVariable(chosenName)
                ),
                search = true
            )
            val toExile = chooseAnyNumber(
                from = matches,
                prompt = "Choose any number of cards with that name to exile",
                selectedLabel = "Exile"
            )
            exile(toExile, owner = player.asPlayer)
            run(Effects.ShuffleLibrary(target = player))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "James Ryman"
        flavorText = "\"You claim wisdom, yet I see nothing in here but tawdry wishes.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/c/acc5b944-a9fe-4a64-bf11-51817a26f22b.jpg?1783941730"
        ruling(
            "2011-01-01",
            "Because you're searching for \"any number\" of cards with the chosen name, you can opt to find " +
                "all of them, none of them, or any number in between. That means you may leave any cards " +
                "with that name in that target's graveyard, hand, and/or library."
        )
    }
}
