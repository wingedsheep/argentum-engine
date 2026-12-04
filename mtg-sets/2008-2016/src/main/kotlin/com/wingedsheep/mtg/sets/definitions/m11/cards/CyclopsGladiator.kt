package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cyclops Gladiator
 * {1}{R}{R}{R}
 * Creature — Cyclops Warrior
 * 4/4
 *
 * Whenever this creature attacks, you may have it deal damage equal to its power to target
 * creature defending player controls. If you do, that creature deals damage equal to its power to
 * this creature.
 *
 * Not a fight (CR 701.14b's all-or-nothing rule doesn't apply): it is Tracker's two-sentence
 * damage exchange under an `Effects.May`, so declining skips both halves. If the Gladiator has left
 * the battlefield the ability still resolves and `sourcePower()` reads its last-known power (ruling);
 * if the target is gone the single-target trigger fizzles and the Gladiator takes nothing.
 * "Defending player" is read off the Gladiator's own combat, as in Ancient Hellkite.
 */
val CyclopsGladiator = card("Cyclops Gladiator") {
    manaCost = "{1}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Cyclops Warrior"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature attacks, you may have it deal damage equal to its power to target " +
        "creature defending player controls. If you do, that creature deals damage equal to its power to " +
        "this creature."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val opponent = target(
            TargetFilter.Creature.targetPlayerControls(EffectTarget.PlayerRef(Player.DefendingPlayer))
        )
        effect = Effects.May(
            Effects.DealDamage(
                DynamicAmounts.sourcePower(),
                opponent,
                damageSource = EffectTarget.Self,
            ) then
                Effects.DealDamage(
                    DynamicAmounts.powerOf(opponent),
                    EffectTarget.Self,
                    damageSource = opponent,
                ),
            prompt = "Have Cyclops Gladiator and the target creature deal damage to each other?",
        )
        description = "Whenever this creature attacks, you may have it deal damage equal to its power to " +
            "target creature defending player controls. If you do, that creature deals damage equal to its " +
            "power to this creature."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6f2eddc-b296-40d0-bf59-44899f1570e8.jpg?1783941808"
        ruling(
            "2010-08-15",
            "Cyclops Gladiator's ability triggers and resolves during the declare attackers step, before " +
                "blockers are declared. If it survives, it continues to attack (presumably with some damage " +
                "marked on it) and may be blocked."
        )
        ruling(
            "2010-08-15",
            "If the targeted creature leaves the battlefield (or otherwise becomes an illegal target) before " +
                "the ability resolves, the ability doesn't resolve. Cyclops Gladiator isn't dealt damage."
        )
        ruling(
            "2010-08-15",
            "On the other hand, if Cyclops Gladiator leaves the battlefield before the ability resolves, the " +
                "ability continues to resolve. Cyclops Gladiator deals damage to the targeted creature equal " +
                "to the power it had as it last existed on the battlefield."
        )
    }
}
