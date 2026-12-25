package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val MerryWardenOfIsengard = card("Merry, Warden of Isengard") {
    manaCost = "{1}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Halfling Advisor"
    power = 1
    toughness = 4
    oracleText = "Partner with Pippin, Warden of Isengard (When this creature enters, target player may put Pippin " +
        "into their hand from their library, then shuffle.)\n" +
        "Whenever one or more artifacts you control enter, create a 1/1 white Soldier creature token with " +
        "lifelink. This ability triggers only once each turn."

    keywordAbility(KeywordAbility.partnerWith("Pippin, Warden of Isengard"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Player)
        effect = Effects.ForEachPlayer(
            t.asPlayer, Effects.May(Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Any.named("Pippin, Warden of Isengard"),
                destination = SearchDestination.HAND,
                reveal = true
            ))
        )
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Artifact.youControl()).enter()
        oncePerTurn = true
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Soldier"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.LIFELINK),
            imageUri = "https://cards.scryfall.io/normal/front/8/9/89e87c22-c966-40bb-9465-311cc1655fe2.jpg?1783916059"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Viko Menezes"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56a66d3b-3308-4db7-8fc1-97bb85bdcbf3.jpg?1783916019"
        ruling("2023-06-16", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Frodo, Adventurous Hobbit and Sam, Loyal Attendant are your commanders, your deck may contain cards with white, black, and/or green in their color identity, but not blue or red.")
        ruling("2023-06-16", "The triggered ability of the \"partner with\" keyword still triggers in a Commander game. If your other commander has somehow ended up in your library, you can find it. You can also target another player, whether or not they have that card in their library.")
        ruling("2023-06-16", "\"Partner with [name]\" represents two abilities. The first is a triggered ability: \"When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle their library.\"")
        ruling("2023-06-16", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2023-06-16", "To have two commanders, both must have the partner ability or corresponding \"partner with\" abilities as the game begins. A creature with a \"partner with\" ability can't partner with any creature other than its designated partner. Losing a partner ability during the game doesn't cause either to cease to be your commander.")
        ruling("2023-06-16", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from one of them, not from both of them combined. Command Beacon's effect puts one into your hand from the command zone, not both.")
        ruling("2023-06-16", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren't included in the ability's reminder text.")
        ruling("2023-06-16", "The second ability represented by the \"partner with [name]\" keyword modifies the rules for deck construction in the Commander variant and has no function outside of that variant. If a legendary creature card with \"partner with [name]\" is designated as your commander, the named legendary creature card can also be designated as your commander. For more information on the Commander variant, please visit Wizards.com/Commander.")
        ruling("2023-06-16", "Both commanders start in the command zone, and the remaining 98 cards of your deck are shuffled to become your library.")
    }
}
