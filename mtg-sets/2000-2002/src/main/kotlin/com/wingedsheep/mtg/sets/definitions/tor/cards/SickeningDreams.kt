package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sickening Dreams — Torment #83
 * {1}{B} · Sorcery
 *
 * As an additional cost to cast this spell, discard X cards.
 * Sickening Dreams deals X damage to each creature and each player.
 *
 * X is announced as the spell is cast (CR 601.2b) and may be 0. The two damage steps stay adjacent
 * so the engine deals them as one simultaneous instruction.
 */
val SickeningDreams = card("Sickening Dreams") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, discard X cards.\n" +
        "Sickening Dreams deals X damage to each creature and each player."

    additionalCost(Costs.additional.DiscardVariableCards())

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures,
            Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.IterationEntity),
        ) then
            Effects.ForEachPlayer(Player.Each, Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "83"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/9396ac77-9f53-46bd-b126-02441a0f5594.jpg?1783945152"
    }
}
