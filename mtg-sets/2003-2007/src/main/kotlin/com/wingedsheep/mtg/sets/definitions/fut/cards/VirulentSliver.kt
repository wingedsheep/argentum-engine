package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Virulent Sliver
 * {G}
 * Creature — Sliver
 * 1/1
 *
 * All Sliver creatures have poisonous 1. (Whenever a Sliver deals combat damage to a player, that
 * player gets a poison counter. A player with ten or more poison counters loses the game.)
 *
 * Poisonous has no keyword of its own here; it is its reminder text, granted to every Sliver
 * creature (any controller's) as a triggered ability — Frenzy Sliver's shape. Each Virulent Sliver
 * grants a separate instance, and each instance triggers separately (2021-03-19 ruling), so a
 * Sliver under two Virulent Slivers gives two poison counters per hit. The count is fixed at one
 * per instance no matter how much damage was dealt.
 */
val VirulentSliver = card("Virulent Sliver") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Sliver"
    power = 1
    toughness = 1
    oracleText = "All Sliver creatures have poisonous 1. (Whenever a Sliver deals combat damage to a " +
        "player, that player gets a poison counter. A player with ten or more poison counters loses the game.)"

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                effect = Effects.AddCounters(
                    counterType = CounterType.POISON,
                    count = 1,
                    target = EffectTarget.PlayerRef(Player.TriggeringPlayer),
                )
            },
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "155"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/66de9c95-e590-4b0d-a2d7-886d7a488a10.jpg?1783943094"
        ruling("2021-03-19", "Poisonous 1 causes the player to get just one poison counter when a Sliver deals combat damage to them, no matter how much damage that Sliver dealt.")
        ruling("2021-03-19", "A player with ten or more poison counters loses the game as a state-based action, even if no permanents with poisonous are on the battlefield.")
        ruling("2021-03-19", "If a creature has multiple instances of poisonous, each triggers separately.")
        ruling("2013-07-01", "If the creature type of a Sliver changes so it's no longer a Sliver, it will no longer be affected by its own ability. Its ability will continue to affect other Sliver creatures.")
    }
}
