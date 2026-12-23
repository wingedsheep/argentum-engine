package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.DoubleDamage
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EventPattern

val BitterFeud = card("Bitter Feud") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose two players.\n" +
        "If a source controlled by one of the chosen players would deal damage to the other chosen player " +
        "or a permanent that player controls, that source deals double that damage to that player or " +
        "permanent instead."

    replacementEffect(EntersWithChoice(ChoiceType.PLAYER, playerPair = true))

    replacementEffect(
        DoubleDamage(
            appliesTo = EventPattern.DamageEvent(),
            betweenChosenPlayers = true
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Aaron Miller"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07d0ebe9-0b58-491e-ab49-ea3934ee389f.jpg?1783938867"
        ruling("2014-11-07", "If multiple effects modify how damage is dealt, the player being dealt damage, or the controller of the permanent being dealt damage, chooses the order in which to apply the effects. For example, the ability of Decorated Griffin says “{1}{W}: Prevent the next 1 combat damage that would be dealt to you this turn.” Suppose you control a Decorated Griffin, and you and an opponent are the chosen players for a Bitter Feud. If a creature that player controls would deal 3 combat damage to you, and Decorated Griffin’s ability has resolved once, you can choose to either (a) apply the effect from Decorated Griffin first and prevent 1 damage, and then let Bitter Feud’s effect double the remaining 2 damage, for a result 4 damage being dealt to you, or (b) let Bitter Feud’s effect apply first and double the damage to 6, and then apply the effect from Decorated Griffin to prevent 1 damage, for a result of 5 damage being dealt to you.")
        ruling("2014-11-07", "If there are two Bitter Feuds on the battlefield, and the same two players were chosen for each, damage dealt will be doubled for each. So, two Bitter Feuds will end up multiplying the damage by four, three will multiply the damage by eight, and four by sixteen.")
        ruling("2014-11-07", "The source of the damage doesn’t change. A spell that deals damage will specify the source of the damage. This is usually the spell itself. An ability that deals damage will specify the source of the damage, although it will never be the ability itself. Usually the source of the ability is also the source of the damage.")
        ruling("2014-11-07", "Bitter Feud applies to damage dealt by any source controlled by one of the chosen players, not just combat damage.")
    }
}
