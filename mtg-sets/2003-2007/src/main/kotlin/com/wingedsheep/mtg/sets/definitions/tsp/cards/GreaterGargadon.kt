package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Greater Gargadon — Time Spiral #161
 * {9}{R} · Creature — Beast · 9/7 · Rare
 *
 * Suspend 10—{R}
 * Sacrifice an artifact, creature, or land: Remove a time counter from this card. Activate only if
 * this card is suspended.
 *
 * The sacrifice ability functions only from exile. "Suspended" also needs a time counter
 * (`suspended()`), so it shuts off once the last one is gone, while suspend's own cast trigger is
 * still on the stack.
 */
val GreaterGargadon = card("Greater Gargadon") {
    manaCost = "{9}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Beast"
    power = 9
    toughness = 7
    oracleText = "Suspend 10—{R} (Rather than cast this card from your hand, you may pay {R} and exile it with ten time counters on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost. It has haste.)\n" +
        "Sacrifice an artifact, creature, or land: Remove a time counter from this card. Activate only if this card is suspended."

    keywordAbility(KeywordAbility.suspend("{R}", 10))

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land)
        effect = Effects.RemoveCounters(CounterType.TIME, 1, EffectTarget.Self)
        activateFromZone = Zone.EXILE
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(Conditions.SourceMatches(GameObjectFilter.Any.suspended()))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "161"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/6/5/653ddfa0-2088-4503-a3ab-b0f1d55d8351.jpg?1783943220"
        ruling("2024-02-02", "If an effect refers to a \"suspended card,\" that means a card that (1) has suspend, (2) is in exile, and (3) has one or more time counters on it.")
        ruling("2024-02-02", "When the last time counter is removed, the second triggered ability of suspend (the one that lets you cast the card) triggers. It doesn't matter why the last time counter was removed or what effect removed it.")
    }
}
