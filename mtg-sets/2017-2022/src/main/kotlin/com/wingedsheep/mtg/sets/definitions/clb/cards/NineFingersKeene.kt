package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val NineFingersKeene = card("Nine-Fingers Keene") {
    manaCost = "{1}{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Legendary Creature — Human Rogue"
    power = 4
    toughness = 4
    oracleText = "Menace\n" +
        "Ward—Pay 9 life.\n" +
        "Whenever Nine-Fingers Keene deals combat damage to a player, look at the top nine cards of your " +
        "library. You may put a Gate card from among them onto the battlefield. Then if you control nine " +
        "or more Gates, put the rest into your hand. Otherwise, put the rest on the bottom of your library " +
        "in a random order."

    keywords(Keyword.MENACE)

    keywordAbility(KeywordAbility.Ward(WardCost.Life(9)))

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val (gate, rest) = chooseUpToSplit(1, gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(9), Player.You)), filter = GameObjectFilter.Land.withSubtype("Gate"))
            move(gate, CardDestination.ToZone(Zone.BATTLEFIELD))
            ifThen(Conditions.CompareAmounts(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Gate")).count(), ComparisonOperator.GTE, DynamicAmounts.fixed(9))) { toHand(rest) }
            ifThen(Conditions.CompareAmounts(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Gate")).count(), ComparisonOperator.LT, DynamicAmounts.fixed(9))) { toLibraryBottom(rest, order = CardOrder.Random) }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "289"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/5480ac0a-883a-4f73-8e7c-56d64be410a3.jpg?1783922686"
        ruling("2022-06-10", "If you do not put a Gate card onto the battlefield this way but already control nine or more Gates, you will put all the cards into your hand.")
    }
}
