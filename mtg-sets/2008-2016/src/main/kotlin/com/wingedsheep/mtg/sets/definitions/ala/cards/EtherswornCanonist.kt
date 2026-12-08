package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RestrictSpellsCastPerTurn
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Ethersworn Canonist
 * {1}{W}
 * Artifact Creature — Human Cleric
 * 2/2
 * Each player who has cast a nonartifact spell this turn can't cast additional nonartifact spells.
 *
 * The global, nonartifact-filtered form of [RestrictSpellsCastPerTurn]: only nonartifact spells
 * cast this turn count toward the cap (including those cast before Canonist entered), and only
 * nonartifact spells are blocked, so artifact spells stay castable without limit.
 */
val EtherswornCanonist = card("Ethersworn Canonist") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Human Cleric"
    oracleText = "Each player who has cast a nonartifact spell this turn can't cast additional nonartifact spells."
    power = 2
    toughness = 2

    staticAbility {
        ability = RestrictSpellsCastPerTurn(
            maxPerTurn = 1,
            affected = Player.Each,
            spellFilter = GameObjectFilter.Nonartifact,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Izzy"
        flavorText = "\"The noble work of our order is to infuse all life on Esper with etherium. Our goal " +
            "will be reached more rapidly if new life is . . . suppressed.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2aebe7a8-b982-4be4-83ca-3594e8f606b4.jpg?1783942583"
        ruling(
            "2020-08-07",
            "Each turn, each player can cast any number of artifact spells plus a maximum of one nonartifact spell."
        )
        ruling(
            "2020-08-07",
            "Ethersworn Canonist takes into account spells that were cast earlier in the turn before Ethersworn " +
                "Canonist entered the battlefield, including any spells that are somehow still on the stack. " +
                "However, any spells on the stack as Ethersworn Canonist enters the battlefield have already " +
                "been cast by that point, so they're not affected by it."
        )
    }
}
