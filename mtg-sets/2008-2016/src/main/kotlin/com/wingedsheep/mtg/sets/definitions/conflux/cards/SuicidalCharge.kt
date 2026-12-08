package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Suicidal Charge — Conflux #128 (canonical printing)
 * {3}{B}{R} · Enchantment
 *
 * Sacrifice this enchantment: Creatures your opponents control get -1/-1 until end of turn.
 * Those creatures attack this turn if able.
 *
 * Chemister's Trick's overload shape: the group is walked once at resolution
 * ([Effects.ForEachInGroup]), so — per the ruling — only the creatures opponents control then are
 * shrunk and marked; a creature that changes control later in the turn doesn't have to attack.
 */
val SuicidalCharge = card("Suicidal Charge") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Enchantment"
    oracleText = "Sacrifice this enchantment: Creatures your opponents control get -1/-1 until end of turn. " +
        "Those creatures attack this turn if able."

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesOpponentsControl,
            Effects.ModifyStats(-1, -1, EffectTarget.IterationEntity) then
                Effects.MarkMustAttackThisTurn(EffectTarget.IterationEntity),
        )
        description = "Sacrifice this enchantment: Creatures your opponents control get -1/-1 until end of turn. " +
            "Those creatures attack this turn if able."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "128"
        artist = "Daarken"
        flavorText = "\"They think they're winning. But they're just lining up to be dinner.\"\n—Rakka Mar"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9375d8c-b429-4349-bc4d-cb08799bdb58.jpg?1783942464"
        ruling(
            "2009-02-01",
            "Suicidal Charge's ability affects only the creatures your opponents control at the time it " +
                "resolves. If another creature comes under the control of one of those players by the time " +
                "that turn's combat step begins, it won't have to attack."
        )
    }
}
