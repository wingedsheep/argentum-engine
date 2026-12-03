package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Signal Pest
 * {1}
 * Artifact Creature — Pest
 * 0/1
 *
 * Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 until end
 * of turn.)
 * This creature can't be blocked except by creatures with flying or reach.
 *
 * Battle cry is modeled from its reminder text, as on Hero of Bladehold.
 */
val SignalPest = card("Signal Pest") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Pest"
    power = 0
    toughness = 1
    oracleText = "Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 " +
        "until end of turn.)\n" +
        "This creature can't be blocked except by creatures with flying or reach."

    // Battle cry
    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(
            GroupFilter(
                baseFilter = GameObjectFilter.Creature.attacking(),
                excludeSelf = true,
            ),
            Effects.ModifyStats(1, 0, EffectTarget.IterationEntity),
        )
        description = "Battle cry (Whenever this creature attacks, each other attacking creature gets " +
            "+1/+0 until end of turn.)"
    }

    staticAbility {
        ability = CantBeBlockedExceptBy(
            blockerFilter = GameObjectFilter.Creature.withCardPredicate(
                CardPredicate.Or(listOf(CardPredicate.HasKeyword(Keyword.FLYING), CardPredicate.HasKeyword(Keyword.REACH)))
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "131"
        artist = "Mark Zug"
        flavorText = "It leaps from tree to tree, revealing the enemy's positions."
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be065962-f2ed-4ab9-be6b-bfc66d63ff4e.jpg?1783941363"
    }
}
