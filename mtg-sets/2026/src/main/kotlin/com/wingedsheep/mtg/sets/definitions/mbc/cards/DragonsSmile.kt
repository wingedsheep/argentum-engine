package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.MayCastWithoutPayingManaCost
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val DragonsSmile = card("Dragon's Smile") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Artifact — Vehicle"
    power = 4
    toughness = 5
    oracleText = "Flying\n" +
        "Once during each of your turns, you may pay {0} rather than pay the mana cost for a spell you " +
        "cast from exile.\n" +
        "Whenever Dragon's Smile deals combat damage to a player, that player exiles that many cards from " +
        "the top of their library. You may play those cards this turn.\n" +
        "Crew 3"

    keywords(Keyword.FLYING)

    staticAbility {
        ability = MayCastWithoutPayingManaCost(
            controllerOnly = true, oncePerTurn = true,
            duringYourTurnOnly = true, fromZones = setOf(Zone.EXILE)
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(DynamicAmounts.triggerDamageAmount(), Player.TriggeringPlayer))
            exile(cards)
            run(Effects.GrantMayPlayFromExile(cards))
        }
    }

    keywordAbility(KeywordAbility.crew(3))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c771c10-0b1c-4a03-9d91-83dab069410f.jpg?1792739893"
    }
}
