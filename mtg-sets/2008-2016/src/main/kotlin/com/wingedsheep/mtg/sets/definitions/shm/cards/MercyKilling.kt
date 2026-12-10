package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Mercy Killing — Shadowmoor #231
 * {2}{G/W} · Instant
 *
 * Target creature's controller sacrifices it, then creates X 1/1 green and white Elf Warrior
 * creature tokens, where X is that creature's power.
 *
 * Sarkhan the Mad's −2 shape (sacrifice by its controller, tokens to [EffectTarget.TargetController])
 * with a counted token. Both halves read last-known information (CR 608.2h):
 * - X is the power the creature had as it last existed on the battlefield, pumps and counters
 *   included — [DynamicAmounts.totalPowerSacrificedThisWay] sums the snapshot the sacrifice took.
 * - "Its controller" is the controller at the moment of the sacrifice, not the card's owner, via
 *   the battlefield-exit snapshot [EffectTarget.TargetController] falls back to.
 *
 * "Then" doesn't make the tokens contingent on the sacrifice: a creature that can't be sacrificed
 * stays, and its controller still gets X tokens for its current power — hence the conditional
 * falling back to the live target's power when nothing was sacrificed this way.
 */
val MercyKilling = card("Mercy Killing") {
    manaCost = "{2}{G/W}"
    colorIdentity = "GW"
    typeLine = "Instant"
    oracleText = "Target creature's controller sacrifices it, then creates X 1/1 green and white Elf " +
        "Warrior creature tokens, where X is that creature's power."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.SacrificeTarget(creature, sacrificedByItsController = true) then
            Effects.CreateToken(
                count = DynamicAmounts.conditional(
                    Conditions.CompareAmounts(
                        DynamicAmounts.permanentsSacrificedThisWay(),
                        ComparisonOperator.GT,
                        0
                    ),
                    ifTrue = DynamicAmounts.totalPowerSacrificedThisWay(),
                    ifFalse = DynamicAmounts.targetPower()
                ),
                power = 1,
                toughness = 1,
                colors = setOf(Color.GREEN, Color.WHITE),
                creatureTypes = setOf("Elf", "Warrior"),
                controller = EffectTarget.TargetController,
                imageUri = "https://cards.scryfall.io/normal/front/4/9/49180301-f72f-48ca-8be1-df295e89cdd7.jpg?1783942697"
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "231"
        artist = "Dave Kendall"
        flavorText = "\"We will give you the peace you seek, though you may not yet know you seek it.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f55536d-8573-42c2-9e8a-5a2ce24d1878.jpg?1783942716"
        ruling("2013-07-01", "You target the creature that will be sacrificed when you cast Mercy Killing, then its controller (who may or may not be you) sacrifices it when Mercy Killing resolves. Because this is a sacrifice, neither regeneration nor indestructible will save the creature.")
    }
}
