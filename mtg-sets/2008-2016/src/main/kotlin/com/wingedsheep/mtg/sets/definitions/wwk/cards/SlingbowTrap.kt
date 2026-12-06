package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Slingbow Trap (Worldwake #111)
 * {3}{G}
 * Instant — Trap
 *
 * If a black creature with flying is attacking, you may pay {G} rather than pay this spell's mana cost.
 * Destroy target attacking creature with flying.
 *
 * The trap condition is any black flying attacker on the battlefield (either side); the cheap cast
 * may still target any attacking flier, not just the black one (ruling). Same shape as Nemesis Trap.
 */
val SlingbowTrap = card("Slingbow Trap") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Instant — Trap"
    oracleText = "If a black creature with flying is attacking, you may pay {G} rather than pay this spell's mana cost.\n" +
        "Destroy target attacking creature with flying."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{G}"),
        condition = Conditions.AnyPlayerControls(
            GameObjectFilter.Creature.withColor(Color.BLACK).withKeyword(Keyword.FLYING).attacking()
        )
    )

    spell {
        val creature = target(TargetFilter.Creature.withKeyword(Keyword.FLYING).attacking())
        effect = Effects.Destroy(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "111"
        artist = "Daniel Ljunggren"
        flavorText = "The Tajuru elves devised ways to let the forest defend itself."
        imageUri = "https://cards.scryfall.io/normal/front/d/e/def592b9-9d8b-4e2d-9b52-e1bc9f4bd019.jpg?1783942043"
        ruling("2010-03-01", "If you cast Slingbow Trap for {G}, you may target any attacking creature with flying, not just a black one.")
        ruling("2010-03-01", "An \"attacking creature\" is one that has been declared as an attacker this combat, or one that was put onto the battlefield attacking this combat. Unless that creature leaves combat, it continues to be an attacking creature through the end of combat step, even if the player it was attacking has left the game, or the planeswalker it was attacking has left combat.")
    }
}
