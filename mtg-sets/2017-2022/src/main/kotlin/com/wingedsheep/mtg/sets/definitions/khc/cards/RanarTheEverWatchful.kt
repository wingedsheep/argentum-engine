package com.wingedsheep.mtg.sets.definitions.khc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpecialActionCost
import com.wingedsheep.sdk.scripting.SpecialActionKind

val RanarTheEverWatchful = card("Ranar the Ever-Watchful") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Spirit Warrior"
    power = 2
    toughness = 3
    oracleText = "Flying, vigilance\n" +
        "The first card you foretell each turn costs {0} to foretell.\n" +
        "Whenever one or more cards are put into exile from your hand or a spell or ability you control " +
        "exiles one or more permanents from the battlefield, create a 1/1 white Spirit creature token with " +
        "flying."

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    staticAbility {
        ability = ModifySpecialActionCost(
            SpecialActionKind.FORETELL, CostModification.ReduceGeneric(2), firstEachTurn = true,
        )
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Any).putIntoExile(
            from = setOf(Zone.HAND, Zone.BATTLEFIELD),
            includeTokens = true,
            fromYourZones = setOf(Zone.HAND),
            exiledByYourEffectFrom = setOf(Zone.BATTLEFIELD),
        )
        effect = Effects.CreateToken(
            power = 1, toughness = 1, colors = setOf(Color.WHITE),
            creatureTypes = setOf("Spirit"), keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/9/5/95694c03-2b3b-455c-8361-0799c078bf04.jpg?1783928083"
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c8c41dd-8551-4ce8-a9be-9b9f65718852.jpg?1783928341"
        ruling("2021-06-18", "\"The first card you foretell\" refers to the first one you exile from your hand as part of the foretell special action. It doesn't refer to a foretold spell you cast from exile.")
        ruling("2021-06-18", "Ranar's triggered ability triggers only once for each time you exile cards from your hand or permanents from the battlefield, no matter how many objects were exiled at the same time.")
        ruling("2021-06-18", "Ranar's triggered ability will trigger when a spell or ability you control exiles any permanent, including token permanents and permanents you don't control.")
        ruling("2021-06-18", "Ranar has recieved an update to its Oracle text. Specifically, its triggered ability doesn't care which player is exiling cards and permanents. Cards put into exile from your hand for any reason, such as the foretell ability, cause the ability to trigger, and permanents exiled from the battlefield cause it to trigger if you controlled the spell or ability that exiled them.")
    }
}
