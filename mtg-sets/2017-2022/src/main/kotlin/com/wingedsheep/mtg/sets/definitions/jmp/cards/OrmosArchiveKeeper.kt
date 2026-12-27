package com.wingedsheep.mtg.sets.definitions.jmp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OrmosArchiveKeeper = card("Ormos, Archive Keeper") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Sphinx"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "If you would draw a card while your library has no cards in it, instead put five +1/+1 counters on Ormos.\n" +
        "{1}{U}{U}, Discard three cards with different names: Draw five cards."

    keywords(Keyword.FLYING)

    replacementEffect(
        ReplaceDrawWith(
            replacementEffect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 5, EffectTarget.Self),
            restrictions = listOf(Exists(player = Player.You, zone = Zone.LIBRARY, negate = true))
        )
    )

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{U}{U}"), Costs.Discard(count = 3, distinctNames = true))
        effect = Effects.DrawCards(5)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "G-host Lee"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/711412f1-9ab3-48b6-91a4-77232b416a32.jpg?1783930506"
        ruling("2020-06-23", "If you're instructed to draw more than one card and you have fewer cards in your library, you draw each card in your library, then you begin replacing draws with counters for the remaining draws.")
        ruling("2020-06-23", "If a spell or ability causes you to put a card into your hand without specifically using the word \"draw,\" it's not a card drawn.")
        ruling("2020-06-23", "If two or more replacement effects would apply to a card-drawing event, the player drawing the card chooses the order in which to apply them.")
    }
}
