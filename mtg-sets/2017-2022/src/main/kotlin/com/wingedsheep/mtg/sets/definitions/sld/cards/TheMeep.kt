package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TheMeep = card("The Meep") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Alien"
    power = 0
    toughness = 4
    oracleText = "Ward—Pay 3 life.\n" +
        "Whenever The Meep attacks, you may sacrifice another creature. If you do, creatures you control have base power and toughness X/X until end of turn, where X is the sacrificed creature's mana value."

    keywordAbility(KeywordAbility.Ward(WardCost.Life(3)))

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val others = gather(CardSource.ControlledPermanents(
                filter = GameObjectFilter.Creature.notSourceItself(), forSacrifice = true
            ))
            val offering = chooseUpTo(1, others, prompt = "You may sacrifice another creature", useTargetingUI = true)
            ifNotEmpty(offering) {
                val value = storeNumber(DynamicAmounts.manaValueOf(offering.asTarget))
                sacrifice(offering)
                ifThen(Conditions.YouSacrificedThisWay) {
                    run(Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl) {
                        Effects.SetBasePowerAndToughness(value.amount, value.amount, it)
                    })
                }
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1581"
        artist = "Billy Christian"
        flavorText = "All hail the Meep."
        imageUri = "https://cards.scryfall.io/normal/front/3/6/366c4cdb-c6f2-4ee8-b5fb-acb59a9931bf.jpg?1783913392"
    }
}
