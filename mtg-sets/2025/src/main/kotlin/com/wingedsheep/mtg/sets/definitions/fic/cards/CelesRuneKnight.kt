package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CelesRuneKnight = card("Celes, Rune Knight") {
    manaCost = "{1}{R}{W}{B}"
    colorIdentity = "WBR"
    typeLine = "Legendary Creature — Human Wizard Knight"
    power = 4
    toughness = 4
    oracleText = "When Celes enters, discard any number of cards, then draw that many cards plus one.\n" +
        "Whenever one or more other creatures you control enter, if one or more of them entered from a " +
        "graveyard or was cast from a graveyard, put a +1/+1 counter on each creature you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val cards = chooseAnyNumber(gather(Zone.HAND), prompt = "Discard any number of cards")
            discard(cards)
            run(Effects.DrawCards(cards.count + 1))
        }
    }

    triggeredAbility {
        trigger = Triggers.oneOrMoreOther(GameObjectFilter.Creature.youControl()).enter()
        interveningIf = Conditions.AnyEnteredOrWasCastFromGraveyard
        effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Néstor Ossandón Leal"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30584c53-533b-4dc7-b07c-8600164a99b3.jpg?1783906375"
        ruling("2025-06-06", "You choose how many cards to discard as Celes's first ability resolves. You may choose to discard no cards and just draw a card.")
    }
}
