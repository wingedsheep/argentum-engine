package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Trygon Predator
 * {1}{G}{U}
 * Creature — Beast
 * 2/3
 *
 * Flying
 * Whenever this creature deals combat damage to a player, you may destroy target artifact or
 * enchantment that player controls.
 *
 * If the damaged player controls no artifact or enchantment, the ability never goes on the
 * stack (CR 603.3d).
 */
val TrygonPredator = card("Trygon Predator") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "GU"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, you may destroy target " +
        "artifact or enchantment that player controls."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter.ArtifactOrEnchantment.controlledByTriggeringPlayer())
        effect = Effects.May(Effects.Destroy(t))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "133"
        artist = "Carl Critchlow"
        flavorText = "Held aloft by metabolized magic, trygons are ravenous for sources of mystic fuel."
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f31f54bf-7bf0-48f0-853d-1468713784eb.jpg?1782717143"
    }
}
