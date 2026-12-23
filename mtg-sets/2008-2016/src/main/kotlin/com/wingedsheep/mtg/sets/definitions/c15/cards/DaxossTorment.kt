package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val DaxossTorment = card("Daxos's Torment") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Constellation — Whenever this enchantment or another enchantment you control enters, this " +
        "enchantment becomes a 5/5 Demon creature with flying and haste in addition to its other types " +
        "until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Enchantment.youControl()).enters()
        effect = Effects.BecomeCreature(
            power = 5, toughness = 5,
            keywords = setOf(Keyword.FLYING, Keyword.HASTE),
            creatureTypes = setOf("Demon"),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Jakub Kasper"
        flavorText = "The terrors of the Underworld travel alongside those who return to the mortal realm."
        imageUri = "https://cards.scryfall.io/normal/front/8/8/885284bd-492e-4fc1-921a-a55a069c3fa9.jpg?1783938113"
        ruling("2015-11-04", "Although Daxos’s Torment will become a creature after it enters the battlefield, it doesn’t enter as a creature. Abilities that trigger whenever a creature enters the battlefield won’t trigger.")
        ruling("2015-11-04", "If the triggered ability resolves while Daxos’s Torment is already a creature, that ability will override any effects that set its power or toughness to a specific value. Effects that modify power or toughness without directly setting them to a specific value will continue to apply.")
    }
}
