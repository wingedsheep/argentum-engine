package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LatticeLibrary = card("Lattice Library") {
    manaCost = "{X}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "This enchantment enters with X study counters on it.\n" +
        "When this enchantment enters and whenever you cast your first spell with {X} in its mana cost " +
        "each turn, create a 0/0 green and blue Fractal creature token. Put a number of +1/+1 counters on " +
        "it equal to the number of study counters on this enchantment."

    replacementEffect(EntersWithDynamicCounters(counterType = CounterType.STUDY, count = DynamicAmounts.castX()))

    val fractal = Effects.CreateToken(
        power = 0, toughness = 0, count = 1,
        creatureTypes = setOf("Fractal"),
        colors = setOf(Color.GREEN, Color.BLUE),
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b5f1fdb-04df-4224-acb4-7819c37565f5.jpg?1783903564"
    ) then Effects.AddDynamicCounters(
        CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.countersOnSelf(CounterType.STUDY),
        EffectTarget.PipelineTarget(CREATED_TOKENS, 0)
    )

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = fractal
    }

    triggeredAbility {
        trigger = Triggers.you.castsNth(1, GameObjectFilter.Any.hasXInManaCost())
        effect = fractal
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Constantin Marin"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51aa3511-e588-4b40-b98c-c5dc3a05bb2d.jpg?1783903852"
        ruling("2026-03-20", "If you cast your first spell with {X} in its mana cost during a turn before Lattice Library is on the battlefield (including Lattice Library itself), casting another spell with {X} in its mana cost later in the turn won't cause its last ability to trigger.")
        ruling("2026-03-20", "Lattice Library's last ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack.")
    }
}
