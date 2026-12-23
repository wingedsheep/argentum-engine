package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LordWindgrace = card("Lord Windgrace") {
    manaCost = "{2}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Planeswalker — Windgrace"
    oracleText = "+2: Discard a card, then draw a card. If a land card is discarded this way, draw an additional " +
        "card.\n" +
        "−3: Return up to two target land cards from your graveyard to the battlefield.\n" +
        "−11: Destroy up to six target nonland permanents, then create six 2/2 green Cat Warrior creature " +
        "tokens with forestwalk.\n" +
        "Lord Windgrace can be your commander."

    startingLoyalty = 5

    loyaltyAbility(+2) {
        effect = Effects.Pipeline {
            val card = chooseExactly(1, gather(Zone.HAND), prompt = "Choose a card to discard")
            discard(card)
            run(Effects.DrawCards(1))
            ifNotEmpty(card, filter = GameObjectFilter.Land) { run(Effects.DrawCards(1)) }
        }
    }

    loyaltyAbility(-3) {
        targets(TargetFilter(GameObjectFilter.Land.ownedByYou(), zone = Zone.GRAVEYARD), count = 2, minCount = 0)
        effect = Effects.Pipeline {
            move(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    loyaltyAbility(-11) {
        targets(TargetFilter.NonlandPermanent, count = 6, minCount = 0)
        effect = Effects.Pipeline {
            destroy(gather(CardSource.ChosenTargets))
        } then Effects.CreateToken(
            power = 2, toughness = 2,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Cat", "Warrior"),
            keywords = setOf(Keyword.FORESTWALK),
            count = 6,
            imageUri = "https://cards.scryfall.io/normal/front/0/7/0742ca95-9455-4f56-b26c-2994d12af602.jpg?1783934355",
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "43"
        artist = "Bram Sels"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/213d6fb8-5624-4804-b263-51f339482754.jpg?1783934329"
        ruling("2018-07-13", "While resolving Lord Windgrace's last ability, you create six Cat Warrior tokens even if fewer than six nonland permanents are destroyed. However, if you choose any targets for the ability and each of them becomes an illegal target, the ability doesn't resolve and you don't create any tokens.")
        ruling("2018-07-13", "If you have no cards in hand as Lord Windgrace's first ability resolves, you'll discard nothing then you'll draw one card.")
    }
}
