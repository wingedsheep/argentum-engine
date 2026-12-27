package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantAdditionalTypesToGroup
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MephidrossVampire = card("Mephidross Vampire") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire"
    power = 3
    toughness = 4
    oracleText = "Flying\n" +
        "Each creature you control is a Vampire in addition to its other creature types and has \"Whenever " +
        "this creature deals damage to a creature, put a +1/+1 counter on this creature.\""

    keywords(Keyword.FLYING)

    staticAbility {
        ability = GrantAdditionalTypesToGroup(
            filter = GroupFilter(GameObjectFilter.Creature.youControl()),
            addSubtypes = listOf("Vampire")
        )
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.dealsDamage(to = Recipient.AnyCreature)
                effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
            },
            filter = GroupFilter(GameObjectFilter.Creature.youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Matthew D. Wilson"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/754f202f-4f08-4c39-9219-1114d8508788.jpg?1783944398"
        ruling("2004-12-01", "The triggered ability Mephidross Vampire grants to each creature you control triggers on any damage dealt to any creature, not just combat damage.")
    }
}
