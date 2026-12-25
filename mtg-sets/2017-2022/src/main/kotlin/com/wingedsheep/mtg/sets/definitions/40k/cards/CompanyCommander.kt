package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val CompanyCommander = card("Company Commander") {
    manaCost = "{2}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 4
    oracleText = "Command Section — When this creature enters, create a number of 1/1 white Soldier creature tokens " +
        "equal to the number of opponents you have.\n" +
        "Bring it Down! — Whenever this creature attacks, creatures you control gain deathtouch until end " +
        "of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.playerCount(Player.EachOpponent),
            creatureTypes = setOf("Soldier"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/f/6/f633b8c5-2cd1-4599-bfce-543ca5439b41.jpg?1783920664"
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Group.grantKeywordToAll(Keyword.DEATHTOUCH, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "113★"
        artist = "Ørjan Ruttenborg Svendsen"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/5572531d-155e-4833-a42c-565beb018705.jpg?1783920858"
    }
}
