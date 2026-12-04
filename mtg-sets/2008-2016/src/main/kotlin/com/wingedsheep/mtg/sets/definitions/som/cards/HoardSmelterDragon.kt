package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hoard-Smelter Dragon — Scars of Mirrodin #93
 * {4}{R}{R} · Creature — Dragon · 5/5
 *
 * Flying
 * {3}{R}: Destroy target artifact. This creature gets +X/+0 until end of turn, where X is that
 * artifact's mana value.
 *
 * X reads the target's mana value after the destroy ([DynamicAmounts.manaValueOf] falls back to
 * last-known information), so the bonus applies whether the artifact went to the graveyard or
 * survived as indestructible/regenerated (2013-07-01 ruling). An illegal target fizzles the whole
 * ability, so no bonus then.
 */
val HoardSmelterDragon = card("Hoard-Smelter Dragon") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "{3}{R}: Destroy target artifact. This creature gets +X/+0 until end of turn, where X is " +
        "that artifact's mana value."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{3}{R}")
        val t = target(TargetFilter.Artifact)
        effect = Effects.Destroy(t) then
            Effects.ModifyStats(DynamicAmounts.manaValueOf(t), DynamicAmounts.fixed(0), EffectTarget.Self)
        description = "Destroy target artifact. This creature gets +X/+0 until end of turn, where X is " +
            "that artifact's mana value."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "93"
        artist = "Eric Deschamps"
        flavorText = "He collects the precious metals, and then converts the rest to propellant."
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fcdd1d89-719d-4552-aeae-499c09b2ec6e.jpg?1783941725"
        ruling("2013-07-01", "If the activated ability resolves but the targeted artifact isn't destroyed (perhaps because it has indestructible or it regenerates), Hoard-Smelter Dragon will still get the bonus.")
        ruling("2011-01-01", "If the targeted artifact is an illegal target by the time the activated ability resolves, the ability doesn't resolve. Hoard-Smelter Dragon won't get the bonus.")
        ruling("2011-01-01", "If the mana cost of a permanent includes {X}, that X is considered to be 0.")
    }
}
