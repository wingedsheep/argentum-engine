package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Soul Parry — Scars of Mirrodin #21
 * {1}{W} · Instant
 *
 * Prevent all damage one or two target creatures would deal this turn.
 *
 * Counterintelligence's "one or two target creatures" (`count = 2, minCount = 1`) with each
 * target getting Shieldmage Elder's source-keyed [Effects.PreventAllDamageDealtBy] shield — all
 * damage, not just combat damage (the ruling). A target that's illegal on resolution is skipped.
 */
val SoulParry = card("Soul Parry") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent all damage one or two target creatures would deal this turn."

    spell {
        targets(TargetFilter.Creature, count = 2, minCount = 1)
        effect = Effects.ForEachTarget(Effects.PreventAllDamageDealtBy(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "21"
        artist = "Igor Kieryluk"
        flavorText = "\"I was called to this world of steel, and it will be my steel that answers.\"\n—Elspeth Tirel"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e241ea47-cbbe-4241-94f9-315cc7cfd79b.jpg?1783941742"
        ruling(
            "2011-01-01",
            "Soul Parry prevents all damage the targeted creatures would deal this turn, not just combat damage."
        )
    }
}
