package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StrefanMaurerProgenitor = card("Strefan, Maurer Progenitor") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Vampire Noble"
    power = 3
    toughness = 2
    oracleText = "Flying\n" +
        "At the beginning of your end step, create a Blood token for each player who lost life this turn.\n" +
        "Whenever Strefan attacks, you may sacrifice two Blood tokens. If you do, you may put a Vampire " +
        "card from your hand onto the battlefield tapped and attacking. It gains indestructible until end " +
        "of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.CreateBlood(
            DynamicAmounts.countPlayersWith(Player.Each, Conditions.PlayerLostLifeThisTurn(Player.You))
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.MayPay(
            cost = Effects.SacrificeOwn(GameObjectFilter.Artifact.token().withSubtype("Blood"), count = 2),
            then = Effects.Pipeline {
                val vampire = chooseUpTo(
                    1, gather(Zone.HAND, Player.You, GameObjectFilter.Permanent.withSubtype("Vampire")),
                    prompt = "You may put a Vampire onto the battlefield tapped and attacking"
                )
                val entered = moveTracked(
                    vampire, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.TappedAndAttacking),
                    attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES
                )
                run(Effects.ForEachInCollection(entered, Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.IterationEntity)))
            }
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Chris Rallis"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f54c6ce-fde4-47ef-a106-5c68b4397f99.jpg?1783925008"
        ruling("2021-11-19", "Strefan's first triggered ability counts the number of players that lost any amount of life, even if they also gained that much or more life this turn.")
    }
}
