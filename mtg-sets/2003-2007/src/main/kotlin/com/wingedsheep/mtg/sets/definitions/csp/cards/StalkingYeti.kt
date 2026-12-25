package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Not a fight, so nothing that cares about fighting sees it. The intervening "if" is what stops both
 * halves when the Yeti has left the battlefield; without it, the Yeti would still deal damage using
 * its last-known power.
 */
val StalkingYeti = card("Stalking Yeti") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Snow Creature — Yeti"
    oracleText = "When this creature enters, if it's on the battlefield, it deals damage equal to its power to " +
        "target creature an opponent controls and that creature deals damage equal to its power to this creature.\n" +
        "{2}{S}: Return this creature to its owner's hand. Activate only as a sorcery. ({S} can be paid with one " +
        "mana from a snow source.)"
    power = 3
    toughness = 3

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.SourceInZone(Zone.BATTLEFIELD)
        val creature = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), creature, damageSource = EffectTarget.Self) then
            Effects.DealDamage(DynamicAmounts.powerOf(creature), EffectTarget.Self, damageSource = creature)
    }

    activatedAbility {
        cost = Costs.Mana("{2}{S}")
        effect = Effects.ReturnToHand(EffectTarget.Self)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "98"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4af53d0b-ac60-4519-a6f4-c67899bcfdd6.jpg?1783943335"
        ruling(
            "2006-07-15",
            "If either Stalking Yeti or the targeted creature is no longer on the battlefield when the \"enters\" " +
                "triggered ability resolves, the ability does nothing."
        )
    }
}
