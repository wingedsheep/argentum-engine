package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sporoloth Ancient
 * {3}{G}{G}
 * Creature — Fungus
 * 4/4
 *
 * At the beginning of your upkeep, put a spore counter on this creature.
 * Creatures you control have "Remove two spore counters from this creature: Create a 1/1 green Saproling creature token."
 *
 * The token ability is granted to the creatures themselves: each spends its own spore counters, and
 * the Ancient is one of them.
 */
val SporolothAncient = card("Sporoloth Ancient") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Fungus"
    power = 4
    toughness = 4
    oracleText = "At the beginning of your upkeep, put a spore counter on this creature.\n" +
        "Creatures you control have \"Remove two spore counters from this creature: Create a 1/1 green Saproling creature token.\""

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.SPORE, 1, EffectTarget.Self)
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                id = AbilityId.next(),
                cost = Costs.RemoveCounterFromSelf(CounterType.SPORE, 2),
                effect = Effects.CreateToken(
                    power = 1,
                    toughness = 1,
                    colors = setOf(Color.GREEN),
                    creatureTypes = setOf("Saproling")
                )
            ),
            filter = GroupFilter(GameObjectFilter.Creature.youControl())
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "152"
        artist = "James Kei"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cdc8f3f3-4ff4-4943-8ae0-c1af78a5ae16.jpg"
    }
}
