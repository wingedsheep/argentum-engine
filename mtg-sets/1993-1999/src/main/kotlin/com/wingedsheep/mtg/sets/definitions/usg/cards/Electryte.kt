package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Electryte = card("Electryte") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Trilobite Beast"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature deals combat damage to defending player, it deals damage equal to its " +
        "power to each blocking creature."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.Player(Player.DefendingPlayer))
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.blocking()),
            Effects.DealDamage(DynamicAmounts.sourcePower(), EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "183"
        artist = "Thomas M. Baxa"
        flavorText = "Shivan inhabitants are hardened to fire, so their predators have developed alternative weaponry."
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85c3d04f-4010-4db3-9e4e-afa8116b263d.jpg?1783946331"
    }
}
