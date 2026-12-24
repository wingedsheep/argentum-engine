package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AgentsToolkit = card("Agent's Toolkit") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Artifact — Clue"
    oracleText = "This artifact enters with a +1/+1 counter, a flying counter, a deathtouch counter, and a shield " +
        "counter on it. (If it would be dealt damage or destroyed, remove a shield counter from it instead.)\n" +
        "Whenever a creature you control enters, you may move a counter from this artifact onto that " +
        "creature.\n" +
        "{2}, Sacrifice this artifact: Draw a card."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, selfOnly = true))

    replacementEffect(EntersWithCounters(CounterType.FLYING, 1, selfOnly = true))

    replacementEffect(EntersWithCounters(CounterType.DEATHTOUCH, 1, selfOnly = true))

    replacementEffect(EntersWithCounters(CounterType.SHIELD, 1, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
        effect = Effects.May(Effects.MoveCounterOfAnyKind(EffectTarget.Self, EffectTarget.TriggeringEntity))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.SacrificeSelf)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Olena Richards"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64cbb81d-3444-4491-963f-8ce9a9430788.jpg?1786423257"
        ruling("2022-04-29", "If a permanent that would be dealt damage has more than one shield counter on it, that damage is prevented and only one shield counter is removed.")
        ruling("2022-04-29", "If a permanent with a shield counter is dealt unpreventable damage, that damage will be dealt and a shield counter will still be removed.")
        ruling("2022-04-29", "Shield counters don't prevent players from sacrificing creatures.")
        ruling("2022-04-29", "The shield counter on Agent's Toolkit won't prevent its controller from sacrificing it.")
        ruling("2022-04-29", "If Agent's Toolkit somehow ends up with counters on it other than the ones it entered with, those may also be moved from it by its triggered ability.")
        ruling("2022-04-29", "“Shield” is not an ability that creatures have and shield counters are not keyword counters. If a creature with a shield counter loses its abilities, the shield counter will still protect it as normal.")
        ruling("2022-04-29", "Removing a shield counter in this way isn't the same as regenerating a creature.")
        ruling("2022-04-29", "A creature with a shield counter on it may still be destroyed by state-based actions if it has damage marked on it equal to its toughness or has been dealt unpreventable damage by a source with deathtouch.")
    }
}
