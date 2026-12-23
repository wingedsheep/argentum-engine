package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TornadoElemental = card("Tornado Elemental") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    power = 6
    toughness = 6
    oracleText = "When this creature enters, it deals 6 damage to each creature with flying.\n" +
        "You may have this creature assign its combat damage as though it weren't blocked."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withKeyword(Keyword.FLYING)),
            Effects.DealDamage(6, EffectTarget.IterationEntity)
        )
    }

    staticAbility {
        ability = AssignCombatDamageAsUnblocked()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "97"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a09751cf-6aa9-4d64-a1db-4f1826774f00.jpg?1783944388"
        ruling("2018-04-27", "If blocked by a creature with banding, the defending player decides whether or not the damage is assigned “as though it weren’t blocked”.")
        ruling("2018-04-27", "You can decide to assign damage to the defending player or planeswalker even if the blocking creature has protection from green or damage preventing effects on it.")
        ruling("2018-04-27", "When assigning combat damage, you choose whether you want to assign all damage to blocking creatures, or if you want to assign all of it to the player or planeswalker this creature is attacking. You can’t split the damage assignment between them.")
    }
}
