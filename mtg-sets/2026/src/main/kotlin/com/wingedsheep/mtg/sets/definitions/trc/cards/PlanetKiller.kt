package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PlanetKiller = card("Planet Killer") {
    manaCost = "{8}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 9
    toughness = 9
    oracleText = "Flying, indestructible\n" +
        "This creature attacks each combat if able.\n" +
        "Whenever this creature deals combat damage to a player, put a +1/+1 counter on it for each land " +
        "that player controls."

    keywords(Keyword.FLYING, Keyword.INDESTRUCTIBLE)

    staticAbility {
        ability = MustAttack(GroupFilter.source())
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE,
            DynamicAmounts.count(Player.TriggeringPlayer, Zone.BATTLEFIELD, GameObjectFilter.Land),
            EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Raymond Swanland"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e488b00-6488-4342-b71e-edd9137b8a01.jpg?1793281296"
    }
}
