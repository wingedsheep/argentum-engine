package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource

val PriorityBoarding = card("Priority Boarding") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever you roll a die, you may reveal the top card of your library. Do this only once each turn. Whenever you reveal a card with mana value less than the result this way, you may exile it. If you do, you may play it this turn."

    val instructions = oracleText
    triggeredAbility {
        description = instructions
        trigger = Triggers.you.rollsDie()
        effectOncePerTurn = true
        effect = Effects.May(Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1))
            val show = Effects.Pipeline { reveal(top, fromZone = Zone.LIBRARY) }
            run(Effects.If(
                Conditions.All(
                    Conditions.CompareAmounts(top.count, ComparisonOperator.GTE, 1),
                    Conditions.CompareAmounts(DynamicAmounts.manaValueOf(top), ComparisonOperator.LT, DynamicAmounts.triggerDieResult())
                ),
                Effects.ReflexiveTrigger(action = show, optional = false) {
                    effect = Effects.If(
                        Conditions.CollectionContainsMatch(top, GameObjectFilter.Any.currentlyIn(Zone.LIBRARY)),
                        Effects.May(Effects.Pipeline {
                            exile(top)
                            run(Effects.GrantMayPlayFromExile(from = top))
                        }, prompt = "Exile the revealed card to play it this turn?")
                    )
                },
                otherwise = show
            ))
        }, prompt = "Reveal the top card of your library?")
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "119"
        artist = "Greg Bobrowski"
        flavorText = "The Astrotorium's express lane is practically its own ride."
        imageUri = "https://cards.scryfall.io/normal/front/2/6/26243a5b-c489-4691-b1aa-347f7e0d2080.jpg?1783920563"
        ruling("2022-10-07", "Priority Boarding doesn’t change when you can play the exiled card. For example, if you exile a sorcery card, you can cast it only during your main phase when the stack is empty. If you exile a land card, you can play it only during your main phase and only if you have an available land play remaining.")
        ruling("2022-10-07", "Once you choose to reveal the top card of your library during the resolution of Priority Boarding’s ability, that ability won’t trigger again that turn, no matter how many more dice you roll. This is true even if the card you reveal has a mana value too great to be exiled or you reveal a card you could exile but choose not to.")
        ruling("2022-10-07", "If you roll several dice at the same time, that will trigger the ability once for each roll. You can choose which result you want to reveal a card for.")
    }
}
