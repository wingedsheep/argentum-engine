package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OrzhovAdvokist = card("Orzhov Advokist") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Advisor"
    power = 1
    toughness = 4
    oracleText = "At the beginning of your upkeep, each player may put two +1/+1 counters on a creature they " +
        "control. If a player does, creatures that player controls can't attack you or planeswalkers you " +
        "control until your next turn."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.EachStartingWithYou) {
                val picked = chooseUpTo(
                    1, gather(GameObjectFilter.Creature.youControl()),
                    prompt = "Choose a creature to receive two +1/+1 counters, or decline",
                )
                // Placed here so each player puts their own counters.
                run(Effects.AddCountersToCollection(picked, CounterType.PLUS_ONE_PLUS_ONE, 2))
                picked
            }
            // Pin each accepting player's identity.
            run(Effects.ForEachInCollection(chosen, Effects.GrantStaticAbility(
                ability = CantAttackYou(
                    GroupFilter(GameObjectFilter.Creature.targetPlayerControls(EffectTarget.PlayerRef(Player.ControllerOfIterationEntity))),
                    coversPlaneswalkers = true,
                ),
                target = EffectTarget.Controller,
                duration = Duration.UntilYourNextTurn,
            )))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "3"
        artist = "Jason A. Engle"
        flavorText = "The Orzhov care not for repentance, only repayment."
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00464232-2594-405a-95bb-f9b2a3287871.jpg?1783937091"
        ruling("2020-11-10", "Orzhov Advokist's ability doesn't target the creatures that receive +1/+1 counters. Their controllers choose them as the ability resolves. Players can't take actions between making their choices and the +1/+1 counters being placed.")
        ruling("2020-11-10", "If a player chooses to accept Orzhov Advokist's gift, that player can't attack you or a planeswalker you control with any creatures during their next turn, even creatures that weren't on the battlefield as Orzhov Advokist's ability resolved.")
        ruling("2020-11-10", "Orzhov Advokist's effect keeps creatures from attacking you even if Orzhov Advokist leaves the battlefield, if the creature that received counters is no longer on the battlefield, or if an effect has moved those counters off of the creature that received them and put them onto another creature.")
        ruling("2020-11-10", "While resolving Orzhov Advokist's ability, you choose a creature you control or choose not to put any counters on a creature, then each other player in turn order does the same. Each player will know the choices made by players who chose before them. Then simultaneously each player who chose a creature puts two +1/+1 counters on the creature they chose.")
    }
}
