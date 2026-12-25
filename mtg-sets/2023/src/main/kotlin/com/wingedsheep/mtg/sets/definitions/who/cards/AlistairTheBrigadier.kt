package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val AlistairTheBrigadier = card("Alistair, the Brigadier") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Human Soldier"
    power = 3
    toughness = 3
    oracleText = "Whenever you cast a historic spell, create a 1/1 white Soldier creature token. (Artifacts, " +
        "legendaries, and Sagas are historic.)\n" +
        "Whenever Alistair attacks, you may pay {8}. If you do, creatures you control get +X/+X until end " +
        "of turn, where X is the number of historic permanents you control."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Historic)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Soldier"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/2/9/29c10957-0b04-4a7b-879f-76d70f023818.jpg?1783914707"
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.MayPay(ManaCost.parse("{8}"), Patterns.Group.modifyStatsForAll(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Historic).count(), DynamicAmounts.battlefield(Player.You, GameObjectFilter.Historic).count(), GroupFilter.AllCreaturesYouControl))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "112"
        artist = "Thanh Tuấn"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf952d23-291d-42fa-8f2a-e4002a04b95f.jpg?1783914643"
        ruling("2023-10-13", "You choose whether to pay {8} as Alistair's second ability resolves. Notably, once it begins to resolve, none of your opponents may take actions that might change the result before it happens, such as casting a spell that destroys one of your historic permanents.")
    }
}
