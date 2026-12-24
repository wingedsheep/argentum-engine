package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DanceWithCalamity = card("Dance with Calamity") {
    manaCost = "{7}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Shuffle your library. As many times as you choose, you may exile the top card of your library. If " +
        "the total mana value of the cards exiled this way is 13 or less, you may cast any number of " +
        "spells from among those cards without paying their mana costs."

    spell {
        effect = Effects.ShuffleLibrary() then Effects.May(
            Effects.Pipeline {
                val (cards) = repeatCollecting(
                    RepeatCondition.PlayerChooses(
                        decider = EffectTarget.Controller,
                        prompt = "Exile another card from the top of your library?",
                        yesText = "Exile another", noText = "Stop",
                        onlyIf = Conditions.CompareAmounts(DynamicAmounts.count(Player.You, Zone.LIBRARY), ComparisonOperator.GT, 0)
                    )
                ) {
                    val top = gather(CardSource.TopOfLibrary(1), revealed = true)
                    exile(top)
                    listOf(top)
                }
                ifThen(Conditions.CompareAmounts(DynamicAmounts.manaValueSumOf(cards), ComparisonOperator.LTE, 13)) {
                    castSpellsForFree(cards)
                }
            },
            prompt = "Exile the top card of your library?"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Fajareka Setiawan"
        flavorText = "It was just another day on Innistrad."
        imageUri = "https://cards.scryfall.io/normal/front/9/6/9638d43d-6864-49ac-af99-6de02bc64259.jpg?1783917284"
        ruling("2023-04-14", "You can look at each card you exile before deciding whether to push your luck or stop.")
        ruling("2023-04-14", "If you cast a card \"without paying its mana cost,\" you can't pay any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, those must be paid to cast the card.")
        ruling("2023-04-14", "If an exiled card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2023-04-14", "If you cast any of the exiled cards, you do so as part of the resolution of the spell. You can't wait to cast them later in the turn. Timing restrictions based on a card's type are ignored.")
        ruling("2023-04-14", "Any cards not cast, including land cards, remain in exile. They can't be cast on later turns.")
        ruling("2023-04-14", "If you cast more than one of the exiled cards, you choose the order in which to cast them. A spell you cast this way can be the target of a later spell you cast this way. However, permanent spells cast this way won't resolve until you're done casting spells, so the permanents they become can't be the target of spells cast this way. For example, if you exile Twincast and Lightning Strike, you can cast Lightning Strike and then cast Twincast targeting it; but if you exile a creature card and an Aura card, you can't cast that Aura targeting that creature.")
        ruling("2023-04-14", "If you danced with calamity a little too closely, and the total mana value of the exiled cards is greater than 13, the cards you exiled will remain there and you won't get to cast any of them.")
    }
}
