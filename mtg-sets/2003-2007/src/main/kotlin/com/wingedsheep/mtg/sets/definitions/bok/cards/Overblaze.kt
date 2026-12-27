package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.splice
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Overblaze = card("Overblaze") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Arcane"
    oracleText = "Each time target permanent would deal damage to a permanent or player this turn, it deals double that damage to that permanent or player instead.\n" +
        "Splice onto Arcane {2}{R}{R} (As you cast an Arcane spell, you may reveal this card from your hand and pay its splice cost. If you do, add this card's effects to that spell.)"

    spell {
        val t = target(TargetFilter.Permanent)
        effect = Effects.DoubleDamageThisTurn(EventPattern.DamageEvent(), onlyFromSource = t)
    }

    splice("{2}{R}{R}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "114"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97040b82-ad9e-4c06-a9ac-74d0688279f9.jpg?1783944187"
        ruling("2013-06-07", "If all of the spell’s targets are illegal when the spell tries to resolve, it won’t resolve and none of its effects will happen.")
        ruling("2013-06-07", "A card with a splice ability can’t be spliced onto itself because the spell is on the stack (and not in your hand) when you reveal the cards you want to splice onto it.")
        ruling("2013-06-07", "You choose all targets for the spell after revealing cards you want to splice, including any targets required by the text of any of those cards. You may choose a different target for each instance of the word “target” on the resulting spell.")
        ruling("2013-06-07", "You reveal all cards you intend to splice at the same time. Each individual card can be spliced only once onto any one spell.")
    }
}
