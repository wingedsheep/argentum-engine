package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Irresistible Prey — Rise of the Eldrazi #188
 * {G} · Sorcery
 *
 * Target creature must be blocked this turn if able.
 * Draw a card.
 */
val IrresistiblePrey = card("Irresistible Prey") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Target creature must be blocked this turn if able.\nDraw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.MustBeBlocked(t, allCreatures = false) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "188"
        artist = "Jesper Ejsing"
        flavorText = "The baloth's instincts boiled, its muscles pulled taut, and its razor-spines bristled, as it turned to face—a runt meepling."
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1511d4d-3e70-4688-ab88-37e26cb1a46f.jpg?1783941964"
        ruling("2010-06-15", "You can target a creature you don't control or that otherwise couldn't attack that turn.")
        ruling("2010-06-15", "If the targeted creature is an illegal target by the time Irresistible Prey resolves, the spell doesn't resolve. You won't draw a card.")
        ruling("2010-06-15", "The creature affected by Irresistible Prey doesn't have to attack that turn.")
        ruling("2010-06-15", "If the affected creature attacks, the defending player must assign at least one blocker to it during the declare blockers step, unless that player controls no creatures that could block it.")
    }
}
