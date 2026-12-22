package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Meddle = card("Meddle") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "If target spell has only one target and that target is a creature, change that spell's target to " +
        "another creature."

    spell {
        val spell = target(TargetFilter.SpellOnStack)
        effect = Effects.ChangeTarget(spell = spell, requireCreatureTargets = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "73"
        artist = "Brian Snõddy"
        flavorText = "\"Shadimir was as surprised as he was relieved when the blow turned aside.\"\n—Afari, *Tales*"
        imageUri = "https://cards.scryfall.io/normal/front/0/2/0245553c-b483-47df-940b-5d7deb108642.jpg?1783947108"
        ruling("2004-10-04", "Only works on spells with a single target, where that target is a creature. Will not work on spells that target a single creature and a player, for example.")
    }
}
