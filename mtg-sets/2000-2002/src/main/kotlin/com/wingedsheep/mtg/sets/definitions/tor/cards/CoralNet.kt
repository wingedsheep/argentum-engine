package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Coral Net — Torment #35
 * {U} · Enchantment — Aura
 *
 * Enchant green or white creature
 * Enchanted creature has "At the beginning of your upkeep, sacrifice this creature unless you
 * discard a card."
 *
 * The creature has the ability, so its controller is the one whose upkeep it is and who discards.
 * The Aura falls off a creature that is no longer green or white (CR 303.4c).
 */
val CoralNet = card("Coral Net") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant green or white creature\n" +
        "Enchanted creature has \"At the beginning of your upkeep, sacrifice this creature unless " +
        "you discard a card.\""

    auraTarget = TargetObject(
        filter = TargetFilter(GameObjectFilter.Creature.withAnyColor(Color.GREEN, Color.WHITE))
    )

    staticAbility {
        ability = GrantTriggeredAbility(
            grantedTriggeredAbility {
                trigger = Triggers.you.beginningOf(Step.UPKEEP)
                effect = Effects.PayOrSuffer(cost = Costs.pay.Discard(), suffer = SacrificeSelfEffect)
                description = "At the beginning of your upkeep, sacrifice this creature unless you discard a card."
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "35"
        artist = "Roger Raupp"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abe9cf1e-d398-41e0-8b11-afe1015e4fd9.jpg?1783945162"
    }
}
