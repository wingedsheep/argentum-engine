package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GreaterHarvester = card("Greater Harvester") {
    manaCost = "{2}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 5
    toughness = 6
    oracleText = "At the beginning of your upkeep, sacrifice a permanent.\n" +
        "Whenever this creature deals combat damage to a player, that player sacrifices two permanents of " +
        "their choice."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.SacrificeOwn(GameObjectFilter.Permanent)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Sacrifice(GameObjectFilter.Permanent, 2, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0b9c148-5f31-405e-9215-a12bafcac99a.jpg?1783944444"
    }
}
