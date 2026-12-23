package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerStopCost
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SabertoothCobra = card("Sabertooth Cobra") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Snake"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature deals damage to a player, that player gets a poison counter. The player " +
        "gets another poison counter at the beginning of their next upkeep unless they pay {2} before that " +
        "step. (A player with ten or more poison counters loses the game.)"

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyPlayer)
        val player = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        effect = Effects.AddCounters(CounterType.POISON, 1, player) then
            Effects.CreateDelayedTrigger(
                step = Step.UPKEEP,
                fireOnPlayer = player,
                effect = Effects.AddCounters(CounterType.POISON, 1, player),
                stopCost = DelayedTriggerStopCost(ManaCost.parse("{2}"), payer = player)
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "238"
        artist = "Andrew Robinson"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48ead72b-f3f5-4065-a33c-0992cf1fdb34.jpg?1783947060"
        ruling("2004-10-04", "The ability still gives a poison counter even if Sabertooth Cobra leaves the battlefield before the next upkeep.")
    }
}
