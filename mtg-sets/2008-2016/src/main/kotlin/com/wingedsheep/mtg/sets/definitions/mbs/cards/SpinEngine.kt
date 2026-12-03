package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Spin Engine
 * {3}
 * Artifact Creature — Construct
 * 3/1
 * {R}: Target creature can't block this creature this turn.
 *
 * Pairwise restriction (same shape as Screeching Griffin): [Effects.CantBlock] with
 * `attacker = EffectTarget.Self`, so the target may still block other attackers.
 */
val SpinEngine = card("Spin Engine") {
    manaCost = "{3}"
    colorIdentity = "R"
    typeLine = "Artifact Creature — Construct"
    oracleText = "{R}: Target creature can't block this creature this turn."
    power = 3
    toughness = 1

    activatedAbility {
        cost = Costs.Mana("{R}")
        val t = target(TargetFilter.Creature)
        effect = Effects.CantBlock(target = t, attacker = EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "135"
        artist = "Pete Venters"
        flavorText = "\"It will be battle-ready before our strike at Oxid Ridge, and it will guarantee our victory.\"\n—Ketuc of the Helm"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc820134-ae9a-4c99-a869-cee7f1f6d79b.jpg?1783941363"
    }
}
