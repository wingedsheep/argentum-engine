package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Snake Cult Initiation
 * {3}{B}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature has poisonous 3. (Whenever it deals combat damage to a player, that player
 * gets three poison counters. A player with ten or more poison counters loses the game.)
 *
 * Poisonous has no keyword of its own here; it is its reminder text, granted to the
 * enchanted creature as a triggered ability through [GrantTriggeredAbility]'s default
 * attached-creature filter. The trigger lives on the creature, so `Triggers.self` is the host and
 * `Player.TriggeringPlayer` is the player it damaged. Each instance of poisonous triggers
 * separately, so a second Initiation on the same creature gives six counters per hit.
 */
val SnakeCultInitiation = card("Snake Cult Initiation") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has poisonous 3. (Whenever it deals combat damage to a player, that " +
        "player gets three poison counters. A player with ten or more poison counters loses the game.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                effect = Effects.AddCounters(
                    counterType = CounterType.POISON,
                    count = 3,
                    target = EffectTarget.PlayerRef(Player.TriggeringPlayer),
                )
            }
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "89"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/93b47606-82d1-402c-b1c6-591457b10d86.jpg?1783943108"
    }
}
