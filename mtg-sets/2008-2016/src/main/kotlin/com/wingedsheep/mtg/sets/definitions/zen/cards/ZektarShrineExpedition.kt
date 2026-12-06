package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Zektar Shrine Expedition
 * {1}{R}
 * Enchantment
 * Landfall — Whenever a land you control enters, you may put a quest counter on this enchantment.
 * Remove three quest counters from this enchantment and sacrifice it: Create a 7/1 red Elemental
 * creature token with trample and haste. Exile it at the beginning of the next end step.
 */
val ZektarShrineExpedition = card("Zektar Shrine Expedition") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Landfall — Whenever a land you control enters, you may put a quest counter on this enchantment.\n" +
        "Remove three quest counters from this enchantment and sacrifice it: Create a 7/1 red Elemental creature token with trample and haste. Exile it at the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        optional = true
        effect = Effects.AddCounters(CounterType.QUEST, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.RemoveCounterFromSelf(CounterType.QUEST, 3),
            Costs.SacrificeSelf,
        )
        effect = Effects.CreateToken(
            power = 7,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Elemental"),
            keywords = setOf(Keyword.TRAMPLE, Keyword.HASTE),
            exileAtStep = Step.END,
            imageUri = "https://cards.scryfall.io/normal/front/f/9/f9e12780-9c25-4cb0-b1ff-a36ca50b19d8.jpg?1783942177",
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "155"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f12d2c01-0ef2-40e6-8c7d-8512e2c8c074.jpg?1783942138"
        ruling(
            "2024-11-08",
            "A landfall ability triggers whenever a land you control enters for any reason. It triggers whenever you play a land, as well as whenever a spell or ability puts a land onto the battlefield under your control.",
        )
        ruling(
            "2024-11-08",
            "A landfall ability doesn't trigger if a permanent already on the battlefield becomes a land.",
        )
    }
}
