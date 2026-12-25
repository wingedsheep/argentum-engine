package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val GreensleevesMaroSorcerer = card("Greensleeves, Maro-Sorcerer") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Elemental Sorcerer"
    oracleText = "Protection from planeswalkers and from Wizards\n" +
        "Greensleeves's power and toughness are each equal to the number of lands you control.\n" +
        "Landfall — Whenever a land you control enters, create a 3/3 green Badger creature token."

    keywordAbility(KeywordAbility.Protection(ProtectionScope.CardType("Planeswalker")))
    keywordAbility(KeywordAbility.Protection(ProtectionScope.Subtype("Wizard")))

    dynamicStats(DynamicAmounts.landsYouControl())

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Badger"),
            colors = setOf(Color.GREEN),
            imageUri = "https://cards.scryfall.io/normal/front/4/e/4e42cb2e-578f-4fec-a9a4-33b95b78229c.jpg?1783921127"
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "27"
        artist = "Tuan Duong Chu"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/0969d7f3-cec5-4118-adb1-ff957eedf6ab.jpg?1783921467"
        ruling("2022-09-09", "The ability that defines Greensleeves, Maro-Sorcerer's power and toughness works in all zones, not just on the battlefield.")
        ruling("2024-11-08", "A landfall ability doesn't trigger if a permanent already on the battlefield becomes a land.")
        ruling("2024-11-08", "A landfall ability triggers whenever a land you control enters for any reason. It triggers whenever you play a land, as well as whenever a spell or ability puts a land onto the battlefield under your control.")
        ruling("2024-11-08", "Whenever a land you control enters, each landfall ability of the permanents you control will trigger. You can put them   on the stack in any order. The last ability you put on the stack will be the first one to resolve (As a result, you can have those abilities resolve in the order of your choosing.).")
    }
}
