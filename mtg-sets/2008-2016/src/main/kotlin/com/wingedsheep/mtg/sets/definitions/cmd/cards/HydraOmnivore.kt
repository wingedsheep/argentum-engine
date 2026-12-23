package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HydraOmnivore = card("Hydra Omnivore") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Hydra"
    power = 8
    toughness = 8
    oracleText = "Whenever this creature deals combat damage to an opponent, it deals that much damage to each " +
        "other opponent."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.Opponent)
        effect = Effects.Pipeline {
            val others = filter(Player.EachOpponent, Conditions.Not(Conditions.TriggeringPlayerIs(Player.You)))
            forEachPlayer(others.asPlayers) {
                run(Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "161"
        artist = "Svetlin Velinov"
        flavorText = "\"We should learn from the hydra. It never plays favorites; it devours everyone equally.\"\n—Thrass, elder druid"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c669fb72-1dfe-498d-9f4e-f17e060b0b93.jpg?1783941193"
        ruling("2011-09-22", "The damage dealt by Hydra Omnivore as a result of its triggered ability is not combat damage (and doesn't cause the ability to trigger again).")
    }
}
