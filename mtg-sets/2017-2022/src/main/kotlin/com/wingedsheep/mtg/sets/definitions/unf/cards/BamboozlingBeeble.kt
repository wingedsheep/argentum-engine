package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.RollAdditionalDice

val BamboozlingBeeble = card("Bamboozling Beeble") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Beeble"
    power = 1
    toughness = 1
    oracleText = "Protection from Robots\n" +
        "{1}, {T}: The next time target player would roll one or more dice this turn, instead they roll that many dice plus one and you choose one of those rolls to ignore."

    keywordAbility(KeywordAbility.protectionFromSubtype("Robot"))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val roller = target(Targets.Player)
        effect = Effects.GrantStaticAbility(
            RollAdditionalDice(nextRollChosenByGrantor = true), roller, gainsAbility = false
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "37"
        artist = "Jeff Miracola"
        flavorText = "Myra bought beebles because they were cheaper than rubber ducks. Now the infestation is her largest expense."
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03511d64-3c8d-40a1-8ce2-afb46922df1d.jpg?1783920600"
        ruling("2022-10-07", "You choose which roll to ignore after seeing all the results. The ignored roll is considered never to have happened. It can’t cause any abilities to trigger, and no effect will see its result.")
    }
}
