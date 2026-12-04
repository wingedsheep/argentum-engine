package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Screeching Silcaw
 * {1}{U}
 * Creature — Bird
 * 1/2
 *
 * Flying
 * Metalcraft — Whenever this creature deals combat damage to a player, if you control three or more
 * artifacts, that player mills four cards.
 *
 * Metalcraft is an ability word: the artifact count is an intervening-"if" (CR 603.4), checked when
 * the trigger would fire and again on resolution.
 */
val ScreechingSilcaw = card("Screeching Silcaw") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird"
    power = 1
    toughness = 2
    oracleText = "Flying\nMetalcraft — Whenever this creature deals combat damage to a player, if you " +
        "control three or more artifacts, that player mills four cards."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        interveningIf = Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact)
        effect = Patterns.Library.mill(4, EffectTarget.PlayerRef(Player.TriggeringPlayer))
        description = "Metalcraft — Whenever this creature deals combat damage to a player, if you " +
            "control three or more artifacts, that player mills four cards."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "42"
        artist = "Mike Bierek"
        flavorText = "It's adaptively deaf to its own cries."
        imageUri = "https://cards.scryfall.io/normal/front/1/7/1767355d-82a2-495e-ae95-d91984a9c62a.jpg?1783941737"
    }
}
