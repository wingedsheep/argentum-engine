package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient

val NYamiClassMotherShip = card("N'Yami-Class Mother Ship") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 5
    toughness = 7
    oracleText = "Flying, vigilance, haste\n" +
        "Whenever this Vehicle deals combat damage to a player, look at the top card of your library. If " +
        "it's a permanent card, you may put it onto the battlefield. If you don't put it onto the " +
        "battlefield, put it into your hand.\n" +
        "Crew 3"

    keywords(Keyword.FLYING, Keyword.VIGILANCE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1))
            val (permanent, rest) = chooseUpToSplit(
                1, from = top, filter = GameObjectFilter.Permanent, showAllCards = true,
                prompt = "You may put a permanent card onto the battlefield",
                selectedLabel = "To battlefield", remainderLabel = "To hand"
            )
            move(permanent, CardDestination.ToZone(Zone.BATTLEFIELD))
            toHand(rest)
        }
    }

    keywordAbility(KeywordAbility.crew(3))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "110"
        artist = "Kevin Sidharta"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3ae767c5-fc28-4d9f-9e5a-ee28735f4054.jpg?1783903258"
    }
}
