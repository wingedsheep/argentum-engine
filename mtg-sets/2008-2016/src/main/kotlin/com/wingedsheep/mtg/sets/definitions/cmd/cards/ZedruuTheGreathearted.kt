package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val ZedruuTheGreathearted = card("Zedruu the Greathearted") {
    manaCost = "{1}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Minotaur Monk"
    power = 2
    toughness = 4
    oracleText = "At the beginning of your upkeep, you gain X life and draw X cards, where X is the number of " +
        "permanents you own that your opponents control.\n" +
        "{U}{R}{W}: Target opponent gains control of target permanent you control."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val gifts = storeNumber(DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Permanent.ownedByYou()).count())
            run(Effects.GainLife(gifts.amount))
            run(Effects.DrawCards(gifts.amount))
        }
    }
    activatedAbility {
        cost = Costs.Mana("{U}{R}{W}")
        val opponent = target(Targets.Opponent)
        val gift = target(TargetFilter.PermanentYouControl)
        effect = Effects.GiveControl(gift, opponent)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "240"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f851b861-4e9c-4422-8156-37d7bf2928cd.jpg?1783941161"
        ruling("2020-11-10", "If either the opponent or the permanent you control becomes an illegal target by the time Zedruu's last ability tries to resolve, the ability does nothing.")
        ruling("2020-11-10", "If you leave the game, all permanents you own leave the game with you.")
        ruling("2020-11-10", "If an opponent leaves the game, all permanents you gave to them courtesy of Zedruu will return to your control.")
    }
}
