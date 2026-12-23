package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PrimevalProtector = card("Primeval Protector") {
    manaCost = "{10}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Avatar"
    power = 10
    toughness = 10
    oracleText = "This spell costs {1} less to cast for each creature your opponents control.\n" +
        "When this creature enters, put a +1/+1 counter on each other creature you control."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.Dynamic(DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Creature).count()),
            ),
        )
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter.OtherCreaturesYouControl,
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Jaime Jones"
        flavorText = "The earth shook in support of their cause, offering a champion of its own."
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a492479-07d7-4b17-8f72-b8d2ef6bd1a4.jpg?1783937087"
        ruling("2016-11-08", "Primeval Protector's ability can't reduce its cost below {G}.")
        ruling("2016-11-08", "Once a player has announced that they are casting Primeval Protector, no player may take actions to try to change the number of creatures your opponents control in order to increase its cost.")
    }
}
