package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Painsmith — Scars of Mirrodin #74
 * {1}{B} · Creature — Human Artificer · 2 / 1
 *
 * Whenever you cast an artifact spell, you may have target creature get +2/+0 and gain
 * deathtouch until end of turn.
 *
 * The target is chosen as the trigger goes on the stack; the "may" is decided on resolution
 * (the Death Pulse cycling-trigger shape). The trigger resolves before the artifact spell, and
 * even if that spell is countered (ruling).
 */
val Painsmith = card("Painsmith") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Artificer"
    power = 2
    toughness = 1
    oracleText = "Whenever you cast an artifact spell, you may have target creature get +2/+0 and " +
        "gain deathtouch until end of turn."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Artifact)
        val t = target(TargetFilter.Creature)
        effect = Effects.May(
            Effects.ModifyStats(2, 0, t) then Effects.GrantKeyword(Keyword.DEATHTOUCH, t)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "74"
        artist = "Eric Deschamps"
        flavorText = "The Moriok see the artificer as a taskmaster, forcing lazy metal into more potent shapes."
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8e531ab-29ed-4e54-ae9c-681a220666ad.jpg?1783941729"
        ruling(
            "2020-08-07",
            "An ability that triggers when a player casts a spell resolves before the spell that caused " +
                "it to trigger. It resolves even if that spell is countered."
        )
    }
}
