package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TheGoldenCityOfOrazca = card("The Golden City of Orazca") {
    colorIdentity = ""
    typeLine = "Plane — Ixalan"
    oracleText = "Ascend (If you control ten or more permanents, you get the city's blessing for the rest of the game.)\nWhenever one or more creatures you control deal combat damage to a player, create a Treasure token. Then draw a card if you have the city's blessing.\nWhenever chaos ensues, you may put a permanent card from your hand onto the battlefield tapped."

    keywords(Keyword.ASCEND)

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.youControl()).dealCombatDamageToAPlayer()
        effect = Effects.CreateTreasure(imageUri = "https://cards.scryfall.io/normal/front/1/7/1728ad2d-c8a6-49e4-85bb-29934fa26208.jpg?1783916665") then Effects.If(Conditions.YouHaveCitysBlessing, Effects.DrawCards(1))
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.May(Patterns.Hand.putFromHand(GameObjectFilter.Permanent, entersTapped = true))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Alayna Danner"
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03a2c40d-6adb-4ad7-ba8e-3954d33f0e09.jpg?1783917282"
        ruling("2023-04-14", "Ascend on a plane or permanent isn’t a triggered ability and doesn’t use the stack. Players can respond to a spell that will give you your tenth permanent, but they can’t respond to getting the city’s blessing once you control that tenth permanent. This means that if your tenth permanent is a land you play, players can’t respond before you get the city’s blessing.")
        ruling("2023-04-14", "A permanent is any object on the battlefield, including tokens and lands. Spells, planes, and emblems aren’t permanents.")
        ruling("2023-04-14", "If your tenth permanent enters the battlefield and then a permanent leaves the battlefield immediately afterwards (most likely due to the “legend rule” or due to being a creature with 0 toughness), you get the city’s blessing before it leaves the battlefield.")
        ruling("2023-04-14", "If you control ten permanents but have not yet found The Golden City of Orazca (and you don’t control a permanent or resolving spell with ascend), you don’t get the city’s blessing. For example, if you control ten permanents, lose control of one, then planeswalk to The Golden City of Orazca, you won’t have the city’s blessing.")
        ruling("2023-04-14", "Once you have the city’s blessing, you have it for the rest of the game, even if you lose control of some or all of your permanents. The city’s blessing isn’t a permanent itself and can’t be removed by any effect.")
    }
}
