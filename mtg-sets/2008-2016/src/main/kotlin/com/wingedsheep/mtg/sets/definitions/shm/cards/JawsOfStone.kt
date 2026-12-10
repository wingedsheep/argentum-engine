package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.AnyTarget

/**
 * Jaws of Stone — Shadowmoor #97 (canonical printing)
 * {5}{R} · Sorcery
 *
 * Jaws of Stone deals X damage divided as you choose among any number of targets, where X is the
 * number of Mountains you control as you cast this spell.
 *
 * Monstrous Onslaught's shape over any target: X is frozen as the spell is cast with
 * `captureAtCast`, the division is announced at cast against that captured amount, and each target
 * must be dealt at least 1, so the target count is capped by the same Mountain count. With no
 * Mountains, no target can be chosen.
 */
val JawsOfStone = card("Jaws of Stone") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Jaws of Stone deals X damage divided as you choose among any number of targets, " +
        "where X is the number of Mountains you control as you cast this spell."

    spell {
        val mountains = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Mountain")).count()
        captureAtCast("x", mountains)
        target = AnyTarget(
            minCount = 0,
            unlimited = true,
            dynamicMaxCount = mountains,
        )
        effect = Effects.DividedDamage(total = 0, dynamicTotal = DynamicAmounts.capturedAtCast("x"))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "97"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "When giants find their mountain homes infested, they have a whole range of solutions."
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75021156-61af-4a85-8ac5-15cf18482140.jpg?1783942747"
        ruling("2008-05-01", "The amount of damage is locked in as you cast Jaws of Stone. It won't change, even if the number of Mountains you control changes.")
        ruling("2008-05-01", "If you control no Mountains as you cast Jaws of Stone, the number of targets must be zero.")
        ruling("2008-05-01", "You divide the damage among the targets as you cast Jaws of Stone. Each target must be assigned at least 1 damage.")
    }
}
