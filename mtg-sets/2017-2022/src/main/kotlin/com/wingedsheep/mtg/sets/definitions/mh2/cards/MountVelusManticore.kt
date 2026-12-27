package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MountVelusManticore = card("Mount Velus Manticore") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment Creature — Manticore"
    power = 3
    toughness = 4
    oracleText = "At the beginning of combat on your turn, you may discard a card. When you do, this creature deals X damage to any target, where X is the number of card types the discarded card has."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND)
            val chosen = chooseUpTo(1, hand, prompt = "You may discard a card")
            ifNotEmpty(chosen) {
                discard(chosen)
                run(Effects.ReflexiveTrigger(action = Effects.Nothing, optional = false) {
                    val recipient = target(Targets.Any)
                    effect = Effects.DealDamage(DynamicAmounts.distinctCardTypesIn(chosen), recipient)
                })
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "136"
        artist = "Olena Richards"
        flavorText = "Born from a stray spark that flew from Purphoros's forge."
        imageUri = "https://cards.scryfall.io/normal/front/6/6/667a356c-b10d-42f2-bb2f-c3fd9affa4bd.jpg?1783926841"
        ruling("2021-06-18", "If you do not discard a card, Mount Velus Manticore's reflexive triggered ability won't trigger.")
        ruling("2021-06-18", "The card types that can appear on a discarded card are artifact, battle, creature, enchantment, instant, kindred, land, planeswalker, and sorcery. Legendary, basic, and snow are supertypes, not card types; Manticore and Saga are subtypes, not card types.")
    }
}
