package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Sudden Death — Time Spiral #134
 * {1}{B}{B}
 * Instant
 * Split second
 * Target creature gets -4/-4 until end of turn.
 */
val SuddenDeath = card("Sudden Death") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Split second (As long as this spell is on the stack, players can't cast spells or " +
        "activate abilities that aren't mana abilities.)\n" +
        "Target creature gets -4/-4 until end of turn."

    keywords(Keyword.SPLIT_SECOND)

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-4, -4, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "Dave Allsop"
        flavorText = "Some mages tapped into the time rifts, forcing upon others alternate timelines in which unimaginable horrors befall them."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16e889c4-105b-4f4e-8a3d-ace753a24a4e.jpg?1783943227"
        ruling("2021-03-19", "Players still get priority while a card with split second is on the stack; their options are just limited to mana abilities and certain special actions.")
        ruling("2021-03-19", "Split second doesn't stop triggered abilities from triggering, such as that of Chalice of the Void. If one does, its controller puts it on the stack and chooses targets for it, if any. Those abilities will resolve as normal.")
        ruling("2021-03-19", "After a spell with split second resolves (or otherwise leaves the stack), players may again cast spells and activate abilities before the next object on the stack resolves.")
    }
}
