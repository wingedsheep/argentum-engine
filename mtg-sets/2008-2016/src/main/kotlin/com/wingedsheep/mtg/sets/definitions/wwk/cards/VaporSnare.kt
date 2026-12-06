package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Vapor Snare — Worldwake #44
 * {4}{U} · Enchantment — Aura
 *
 * Enchant creature
 * You control enchanted creature.
 * At the beginning of your upkeep, sacrifice this Aura unless you return a land you control to
 * its owner's hand.
 *
 * Control Magic's static plus Endless Wurm's upkeep pay-or-sacrifice, with Tragic Lesson's
 * return-a-land cost. The land is chosen as the trigger resolves.
 */
val VaporSnare = card("Vapor Snare") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "You control enchanted creature.\n" +
        "At the beginning of your upkeep, sacrifice this Aura unless you return a land you control to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ControlEnchantedPermanent
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.ReturnToHand(filter = GameObjectFilter.Land),
            suffer = SacrificeSelfEffect
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "44"
        artist = "Trevor Claxton"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf09358e-099a-4115-807e-48ceb024d186.jpg"
    }
}
