package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Trigon of Infestation — Scars of Mirrodin #214
 * {4} · Artifact
 *
 * This artifact enters with three charge counters on it.
 * {G}{G}, {T}: Put a charge counter on this artifact.
 * {2}, {T}, Remove a charge counter from this artifact: Create a 1/1 green Phyrexian Insect
 * creature token with infect.
 *
 * Same battery shape as the other Trigons: [EntersWithCounters] loads three charge counters,
 * the first ability recharges one, the second spends one via [Costs.RemoveCounterFromSelf].
 */
val TrigonOfInfestation = card("Trigon of Infestation") {
    manaCost = "{4}"
    colorIdentity = "G"
    typeLine = "Artifact"
    oracleText = "This artifact enters with three charge counters on it.\n" +
        "{G}{G}, {T}: Put a charge counter on this artifact.\n" +
        "{2}, {T}, Remove a charge counter from this artifact: " +
        "Create a 1/1 green Phyrexian Insect creature token with infect."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.CHARGE,
            count = 3,
            selfOnly = true
        )
    )

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}{G}"), Costs.Tap)
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}"),
            Costs.Tap,
            Costs.RemoveCounterFromSelf(CounterType.CHARGE)
        )
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Phyrexian", "Insect"),
            keywords = setOf(Keyword.INFECT),
            imageUri = "https://cards.scryfall.io/normal/front/8/5/85f9e977-f718-41b2-b30b-77a9a17e9733.jpg?1783941681"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "214"
        artist = "Dave Allsop"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be409a80-846c-4883-8aee-c2e3f973fc0f.jpg?1783941693"
    }
}
