package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.splice
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShiftingBorders = card("Shifting Borders") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Instant — Arcane"
    oracleText = "Exchange control of two target lands.\n" +
        "Splice onto Arcane {3}{U} (As you cast an Arcane spell, you may reveal this card from your hand and pay its splice cost. If you do, add this card's effects to that spell.)"

    splice("{3}{U}")

    spell {
        val first = target(TargetFilter.Land)
        val second = target(TargetFilter.Land.otherThan(first))
        effect = Effects.ExchangeControl(first, second)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "56"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0cbe44b0-e770-41f2-b91c-c574976e6b53.jpg?1783944159"
        ruling("2005-06-01", "If one of the targeted lands isn’t a legal target as Shifting Borders resolves (say, because it has left the battlefield or become untargetable), the exchange doesn’t occur.")
        ruling("2013-06-07", "You choose all targets for the spell after revealing cards you want to splice, including any targets required by the text of any of those cards. You may choose a different target for each instance of the word “target” on the resulting spell.")
        ruling("2013-06-07", "You reveal all cards you intend to splice at the same time. Each individual card can be spliced only once onto any one spell.")
        ruling("2013-06-07", "A card with a splice ability can’t be spliced onto itself because the spell is on the stack (and not in your hand) when you reveal the cards you want to splice onto it.")
        ruling("2013-06-07", "If all of the spell’s targets are illegal when the spell tries to resolve, it won’t resolve and none of its effects will happen.")
    }
}
