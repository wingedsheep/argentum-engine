package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Chain Reaction — Worldwake #74 (canonical printing)
 * {2}{R}{R} · Sorcery
 *
 * Chain Reaction deals X damage to each creature, where X is the number of creatures on the
 * battlefield.
 *
 * Same shape as Thunder of Hooves: X counts every creature on the battlefield as the spell
 * resolves, and each creature is dealt that much. No state-based actions run mid-resolution, so
 * the count is the same for every creature.
 */
val ChainReaction = card("Chain Reaction") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Chain Reaction deals X damage to each creature, where X is the number of creatures " +
        "on the battlefield."

    val creatureCount = DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature).count()

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures,
            Effects.DealDamage(creatureCount, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "Trevor Claxton"
        flavorText = "\"We train for the improbable, like lightning striking the same place twice, or " +
            "striking everywhere at once.\"\n—Nundari, Sea Gate militia captain"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/614b9df9-c959-4bdb-91c0-75ae60b724e4.jpg?1783942051"
        ruling("2010-03-01", "The value of X is determined as Chain Reaction resolves.")
    }
}
