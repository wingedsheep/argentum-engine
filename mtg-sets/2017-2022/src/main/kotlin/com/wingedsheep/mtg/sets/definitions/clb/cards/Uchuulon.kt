package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val Uchuulon = card("Uchuulon") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Crab Ooze Horror"
    toughness = 4
    oracleText = "Uchuulon's power is equal to the number of Crabs, Oozes, and/or Horrors you control.\n" +
        "Horrific Symbiosis — At the beginning of your end step, exile up to one target creature card from " +
        "an opponent's graveyard. If you do, create a token that's a copy of this creature."

    dynamicPower(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.withAnySubtype("Crab", "Ooze", "Horror")).count())

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val t = target(TargetFilter((GameObjectFilter.Creature).ownedByOpponent(), zone = Zone.GRAVEYARD), optional = true)
        effect = Effects.IfYouDo(Effects.Exile(t), Effects.CreateTokenCopyOfSelf(), successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.EXILED))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "626"
        artist = "Sam Burley"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c893a0e6-bac4-4758-a0f9-42521e5d0777.jpg?1783922534"
    }
}
