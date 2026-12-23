package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Durkwood Tracker
 * {4}{G}
 * Creature — Giant
 * 4/3
 * {1}{G}, {T}: If this creature is on the battlefield, it deals damage equal to its power to target
 * attacking creature. That creature deals damage equal to its power to this creature.
 *
 * The battlefield check gates both halves: per the ruling, a departed Tracker's ability does nothing.
 */
val DurkwoodTracker = card("Durkwood Tracker") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Giant"
    power = 4
    toughness = 3
    oracleText = "{1}{G}, {T}: If this creature is on the battlefield, it deals damage equal to its power to " +
        "target attacking creature. That creature deals damage equal to its power to this creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{G}"), Costs.Tap)
        val attacker = target(TargetFilter.AttackingCreature)
        effect = Effects.If(
            Conditions.SourceInZone(Zone.BATTLEFIELD),
            then = Effects.DealDamage(
                DynamicAmounts.sourcePower(),
                attacker,
                damageSource = EffectTarget.Self,
            ) then
                Effects.DealDamage(
                    DynamicAmounts.powerOf(attacker),
                    EffectTarget.Self,
                    damageSource = attacker,
                ),
        )
        description = "{1}{G}, {T}: If this creature is on the battlefield, it deals damage equal to its power " +
            "to target attacking creature. That creature deals damage equal to its power to this creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "194"
        artist = "Michael Phillippi"
        flavorText = "These days, trackers must follow their quarry over years as well as miles."
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b49f5835-c933-4ba7-a3c9-34f4eb01f00d.jpg?1783943213"
        ruling(
            "2006-09-25",
            "If Durkwood Tracker has left the battlefield before the ability resolves, the ability doesn't do " +
                "anything. If the targeted creature has left the battlefield before the ability resolves, the " +
                "ability doesn't resolve."
        )
    }
}
