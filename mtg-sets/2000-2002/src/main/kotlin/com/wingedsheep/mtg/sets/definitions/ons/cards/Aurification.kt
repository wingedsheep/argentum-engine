package com.wingedsheep.mtg.sets.definitions.ons.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Aurification
 * {2}{W}{W}
 * Enchantment
 * Whenever a creature deals damage to you, put a gold counter on it.
 * Each creature with a gold counter on it is a Wall in addition to its
 * other creature types and has defender. (Those creatures can't attack.)
 * When this enchantment leaves the battlefield, remove all gold counters
 * from all creatures.
 */
val Aurification = card("Aurification") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature deals damage to you, put a gold counter on it.\nEach creature with a gold counter on it is a Wall in addition to its other creature types and has defender. (Those creatures can't attack.)\nWhen this enchantment leaves the battlefield, remove all gold counters from all creatures."

    triggeredAbility {
        // "a creature deals damage to you" — the creature restriction is the trigger's own
        // sourceFilter, not an assumption the detector makes on its behalf.
        trigger = Triggers.you.isDealtDamage(GameObjectFilter.Creature)
        effect = Effects.AddCounters(CounterType.GOLD, 1, EffectTarget.TriggeringEntity)
    }

    // One printed ability over two layers, so both halves apply to the same creatures (CR 613.6).
    val gilded = GroupFilter(GameObjectFilter.Creature.withCounter(CounterType.GOLD))
    staticAbility {
        ability = CompositeStaticAbility(
            listOf(
                GrantSubtype(Subtype.WALL.value, gilded),
                GrantKeyword(Keyword.DEFENDER, gilded),
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.RemoveCounters(CounterType.GOLD, Int.MAX_VALUE, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Gary Ruddell"
        flavorText = "Trespassers will be decorated."
        imageUri = "https://cards.scryfall.io/normal/front/9/3/93d9e9ea-9f88-4206-8960-b5ebe839ee16.jpg?1562929867"
        ruling(
            "2007-02-01",
            "The Oracle text of this card has been updated to give affected creatures defender instead of the old \"Walls can't attack\" rule. The Wall creature type is now added in addition to other types, and defender prevents those creatures from attacking."
        )
    }
}
