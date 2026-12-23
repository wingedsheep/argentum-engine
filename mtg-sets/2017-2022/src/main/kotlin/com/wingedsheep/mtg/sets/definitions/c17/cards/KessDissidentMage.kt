package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CastThisWayExile
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard

val KessDissidentMage = card("Kess, Dissident Mage") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Wizard"
    power = 3
    toughness = 4
    oracleText = "Flying\n" +
        "Once during each of your turns, you may cast an instant or sorcery spell from your graveyard. If " +
        "a spell cast this way would be put into your graveyard, exile it instead."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = MayCastFromGraveyard(
            filter = GameObjectFilter.InstantOrSorcery,
            duringYourTurnOnly = true,
            oncePerTurn = true,
            exileCastThisWay = CastThisWayExile.INSTEAD_OF_GRAVEYARD,
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "39"
        artist = "Izzy"
        flavorText = "\"Loss has no meaning here. You cannot take from those who have nothing.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01711ff6-475c-48c4-91f4-438433f88a95.jpg?1783935936"
        ruling("2019-06-14", "If a spell cast this way is put into another zone after it resolves (perhaps because it had buyback), it's considered a new object. If that card later moves to your graveyard, it won't be exiled.")
        ruling("2019-06-14", "If a sorcery card is put into your graveyard during your main phase and the stack is empty, you have a chance to cast it before any player may attempt to remove that card from your graveyard.")
        ruling("2019-06-14", "If you cast one instant or sorcery card from your graveyard and then have a new Kess come under your control in the same turn, you may cast another instant or sorcery card from your graveyard that turn.")
        ruling("2019-06-14", "You must pay the costs to cast that card. If it has an alternative cost, you may cast it for that cost instead.")
        ruling("2019-06-14", "Once you begin to cast the card, losing control of Kess won't affect the spell. You can finish casting it as normal and it will be exiled if it would be put into your graveyard.")
        ruling("2019-06-14", "You must follow the normal timing permissions and restrictions of the card you cast from your graveyard.")
        ruling("2019-06-14", "If you cast a card from your graveyard using another permission (such as that of flashback), Kess's effect doesn't apply. You can cast another instant or sorcery card from your graveyard.")
    }
}
