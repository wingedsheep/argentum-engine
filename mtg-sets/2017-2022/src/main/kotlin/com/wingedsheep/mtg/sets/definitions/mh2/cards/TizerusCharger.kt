package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModeOption
import com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs

val TizerusCharger = card("Tizerus Charger") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Pegasus"
    power = 3
    toughness = 2
    oracleText = "Escape—{4}{B}, Exile five other cards from your graveyard. (You may cast this card from your graveyard for its escape cost.)\n" +
        "This creature escapes with your choice of a +1/+1 counter or a flying counter on it."

    keywordAbility(KeywordAbility.escape("{4}{B}", Costs.additional.ExileOtherCards(5)))

    replacementEffect(
        EntersWithChoice(
            choiceType = ChoiceType.MODE,
            modeOptions = listOf(
                ModeOption("grow", "A +1/+1 counter"),
                ModeOption("fly", "A flying counter")
            ),
            castCondition = Conditions.Escaped
        )
    )
    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE, count = 1, selfOnly = true,
            condition = SourceChosenModeIs("grow")
        )
    )
    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.FLYING, count = 1, selfOnly = true,
            condition = SourceChosenModeIs("fly")
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "101"
        artist = "Jason A. Engle"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2ed4901c-9b1e-4e0e-ae71-81cb10779f07.jpg?1783926855"
        ruling("2021-06-18", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an escape cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was and no matter whether an alternative cost was paid.")
        ruling("2021-06-18", "When Tizerus Charger escapes, it enters the battlefield and will return to its owner's graveyard if it dies later. From there, it can escape again.")
        ruling("2021-06-18", "If a card has multiple abilities giving you permission to cast it, such as two escape abilities or an escape ability and a flashback ability, you choose which one to apply. The others have no effect.")
        ruling("2021-06-18", "You make the choice between a +1/+1 counter and a flying counter as Tizerus Charger enters the battlefield, not as you cast it with escape.")
        ruling("2021-06-18", "Once you begin casting a spell with escape, it immediately moves to the stack. Players can't take any other actions until you're done casting the spell.")
        ruling("2021-06-18", "If a card with escape is put into your graveyard during your turn, you'll be able to cast it right away if it's legal to do so, before an opponent can take any actions.")
        ruling("2021-06-18", "If you cast a spell with its escape permission, you can't choose to apply any other alternative costs or to cast it without paying its mana cost. If it has any additional costs, you must pay those.")
        ruling("2021-06-18", "Escape's permission doesn't change when you may cast the spell from your graveyard.")
    }
}
