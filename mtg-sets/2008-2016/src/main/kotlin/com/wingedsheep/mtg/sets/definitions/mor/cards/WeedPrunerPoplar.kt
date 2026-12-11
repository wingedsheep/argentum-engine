package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Weed-Pruner Poplar — Morningtide #83
 * {4}{B} · Creature — Treefolk Assassin · 3/3
 *
 * At the beginning of your upkeep, target creature other than this creature gets -1/-1 until
 * end of turn.
 */
val WeedPrunerPoplar = card("Weed-Pruner Poplar") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Treefolk Assassin"
    power = 3
    toughness = 3
    oracleText = "At the beginning of your upkeep, target creature other than this creature gets " +
        "-1/-1 until end of turn."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val t = target(TargetFilter.Creature.other())
        effect = Effects.ModifyStats(-1, -1, t)
        description = "At the beginning of your upkeep, target creature other than this creature " +
            "gets -1/-1 until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "83"
        artist = "Jeff Miracola"
        flavorText = "\"When Byoog reached down to pull up a bit of root for the stew, he didn't " +
            "expect the root to pull back.\"\n—A tale of Auntie Wort"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d44d2eb4-e5a3-4401-86cb-311374a2de04.jpg?1783942789"
        ruling(
            "2008-04-01",
            "The ability is mandatory. If you're the only player who controls any other creatures, " +
                "you must target one of your own creatures with the ability."
        )
    }
}
