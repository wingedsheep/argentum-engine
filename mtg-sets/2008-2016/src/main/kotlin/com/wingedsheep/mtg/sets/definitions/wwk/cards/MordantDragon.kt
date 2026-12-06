package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Mordant Dragon — Worldwake #85 (canonical printing)
 * {3}{R}{R}{R} · Creature — Dragon · 5/5
 *
 * Flying
 * {1}{R}: This creature gets +1/+0 until end of turn.
 * Whenever this creature deals combat damage to a player, you may have it deal that much damage
 * to target creature that player controls.
 *
 * The damaged player is the [Player.TriggeringPlayer] of the combat-damage trigger (Balefire
 * Dragon), so the target is restricted to creatures that player controls (Satyr Firedancer);
 * "that much" is the trigger's damage amount, dealt by this creature.
 */
val MordantDragon = card("Mordant Dragon") {
    manaCost = "{3}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "{1}{R}: This creature gets +1/+0 until end of turn.\n" +
        "Whenever this creature deals combat damage to a player, you may have it deal that much " +
        "damage to target creature that player controls."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
        description = "This creature gets +1/+0 until end of turn."
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(
            TargetFilter(
                GameObjectFilter.Creature.targetPlayerControls(
                    EffectTarget.PlayerRef(Player.TriggeringPlayer),
                ),
            ),
        )
        effect = Effects.May(
            Effects.DealDamage(
                amount = DynamicAmounts.triggerDamageAmount(),
                target = t,
                damageSource = EffectTarget.Self,
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Scott Chou"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8b32069-a707-4a4b-8379-c097d829bb90.jpg?1783942049"
    }
}
