package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val TheSeaDevils = card("The Sea Devils") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I, II — Create a 2/2 green Alien Salamander creature token with islandwalk. (It can't be blocked " +
        "as long as defending player controls an Island.)\n" +
        "III — Until end of turn, whenever a Salamander deals combat damage to a player, it deals that " +
        "much damage to target creature that player controls."

    sagaChapter(1) {
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Alien", "Salamander"),
            colors = setOf(Color.GREEN),
            keywords = setOf(Keyword.ISLANDWALK),
        )
    }

    sagaChapter(2) {
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Alien", "Salamander"),
            colors = setOf(Color.GREEN),
            keywords = setOf(Keyword.ISLANDWALK),
        )
    }

    sagaChapter(3) {
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.a(GameObjectFilter.Creature.withSubtype("Salamander")).dealsCombatDamage(Recipient.AnyPlayer),
            effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), EffectTarget.ContextTarget(0), damageSource = EffectTarget.TriggeringEntity),
            targetRequirement = TargetObject(filter = TargetFilter(GameObjectFilter.Creature.controlledByTriggeringPlayer())),
            fireOnce = false
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "108"
        artist = "Miklós Ligeti"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/96fcb0cb-0df9-4a45-beab-08dc39cf6b3b.jpg?1783914642"
    }
}
