package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.divRoundedUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Blood Tribute
 * {4}{B}{B}
 * Sorcery
 * Kicker—Tap an untapped Vampire you control.
 * Target opponent loses half their life, rounded up. If this spell was kicked, you gain life
 * equal to the life lost this way.
 *
 * Kicked, the loss is an [Effects.DrainLife] from the target opponent, so the gain is keyed to the
 * life *actually* lost (a life-loss replacement shrinks the gain with it). Half the life total is
 * read as the spell resolves.
 */
val BloodTribute = card("Blood Tribute") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Kicker—Tap an untapped Vampire you control. (You may tap a Vampire you control in " +
        "addition to any other costs as you cast this spell.)\n" +
        "Target opponent loses half their life, rounded up. If this spell was kicked, you gain life " +
        "equal to the life lost this way."

    keywordAbility(
        KeywordAbility.kicker(
            Costs.additional.TapPermanents(count = 1, filter = GameObjectFilter.Creature.withSubtype(Subtype.VAMPIRE))
        )
    )

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.If(
            condition = WasKicked,
            then = Effects.DrainLife(
                amount = DynamicAmounts.lifeTotal(opponent.asPlayer) divRoundedUp 2,
                from = opponent,
                to = EffectTarget.Controller
            ),
            otherwise = Effects.LoseHalfLife(roundUp = true, target = opponent, lifePlayer = opponent.asPlayer)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c76487d3-1d52-4c31-917e-eb929907218d.jpg?1783942156"
        ruling("2009-10-01", "You can tap a creature that hasn't been under your control since your most recent turn began to pay the kicker cost.")
    }
}
