package com.wingedsheep.mtg.sets.definitions.lgn.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Synapse Sliver
 * {4}{U}
 * Creature — Sliver
 * 3/3
 * Whenever a Sliver deals combat damage to a player, its controller may draw a card.
 */
val SynapseSliver = card("Synapse Sliver") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sliver"
    power = 3
    toughness = 3
    oracleText = "Whenever a Sliver deals combat damage to a player, its controller may draw a card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Sliver")).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(Effects.DrawCards(1, EffectTarget.ControllerOfTriggeringEntity), decisionMaker = EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Thomas M. Baxa"
        flavorText = "\"Species XR17 feeds upon the mental energies of its victims. This explains why the goblins remain unaffected.\" —Riptide Project researcher"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8bf966ff-0fd0-404d-be91-5b0c21035d73.jpg?1562923281"
    }
}
