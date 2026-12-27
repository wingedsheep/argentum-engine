package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.splice
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val IntoTheFray = card("Into the Fray") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant — Arcane"
    oracleText = "Target creature attacks this turn if able.\n" +
        "Splice onto Arcane {R} (As you cast an Arcane spell, you may reveal this card from your hand and pay its splice cost. If you do, add this card's effects to that spell.)"

    splice("{R}")

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.MarkMustAttackThisTurn(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "106"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c99d116c-41c0-41af-9a68-9ac995f3000b.jpg?1783944145"
        ruling("2013-06-07", "You choose all targets for the spell after revealing cards you want to splice, including any targets required by the text of any of those cards. You may choose a different target for each instance of the word “target” on the resulting spell.")
        ruling("2013-06-07", "A card with a splice ability can’t be spliced onto itself because the spell is on the stack (and not in your hand) when you reveal the cards you want to splice onto it.")
        ruling("2013-06-07", "You reveal all cards you intend to splice at the same time. Each individual card can be spliced only once onto any one spell.")
        ruling("2013-06-07", "If all of the spell’s targets are illegal when the spell tries to resolve, it won’t resolve and none of its effects will happen.")
    }
}
