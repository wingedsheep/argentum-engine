package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Devastating Dreams — Torment #95
 * {R}{R} · Sorcery
 *
 * As an additional cost to cast this spell, discard X cards at random.
 * Each player sacrifices X lands of their choice. Devastating Dreams deals X damage to each creature.
 *
 * The caster announces X (CR 601.2b); the cards are drawn at random once the mana is paid
 * (CR 601.2h). Players choose their lands in turn order and sacrifice them together (CR 101.4), and
 * a player with fewer than X sacrifices all of them (CR 609.3). The damage comes afterwards, so a
 * land creature sacrificed this way is already gone.
 */
val DevastatingDreams = card("Devastating Dreams") {
    manaCost = "{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, discard X cards at random.\n" +
        "Each player sacrifices X lands of their choice. Devastating Dreams deals X damage to each creature."

    additionalCost(Costs.additional.DiscardVariableCards(random = true))

    spell {
        effect = Effects.Sacrifice(
            GameObjectFilter.Land,
            DynamicAmounts.xValue(),
            EffectTarget.PlayerRef(Player.Each),
        ) then
            Effects.ForEachInGroup(
                GroupFilter.AllCreatures,
                Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.IterationEntity),
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "95"
        artist = "Tony Szczudlo"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9fffeed0-a5ea-47ac-a7a4-0cc3bb1d408a.jpg?1783945149"
    }
}
