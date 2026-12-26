package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Rancid Earth — Torment #78
 * {1}{B}{B} · Sorcery
 *
 * Destroy target land.
 * Threshold — If there are seven or more cards in your graveyard, instead destroy that land and Rancid
 * Earth deals 1 damage to each creature and each player.
 *
 * The graveyard is counted once, before the land is destroyed, so your own land can't be the seventh card.
 * The damage is dealt even if the land isn't destroyed, but not if the land is an illegal target, since
 * then the spell doesn't resolve (CR 608.2b).
 */
val RancidEarth = card("Rancid Earth") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target land.\n" +
        "Threshold — If there are seven or more cards in your graveyard, instead destroy that land and " +
        "Rancid Earth deals 1 damage to each creature and each player."

    spell {
        val land = target(TargetFilter.Land)
        effect = Effects.If(
            Conditions.CardsInGraveyardAtLeast(7),
            Effects.Destroy(land) then
                Effects.ForEachInGroup(
                    GroupFilter(GameObjectFilter.Creature),
                    Effects.DealDamage(1, EffectTarget.IterationEntity),
                ) then
                Effects.ForEachPlayer(Player.Each, Effects.DealDamage(1, EffectTarget.Controller)),
            Effects.Destroy(land),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Ciruelo"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/23d07a96-85ba-4714-94a5-4a8125954f58.jpg?1783945152"
    }
}
