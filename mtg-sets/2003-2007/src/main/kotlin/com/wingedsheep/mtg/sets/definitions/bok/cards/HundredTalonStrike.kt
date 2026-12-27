package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.splice
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HundredTalonStrike = card("Hundred-Talon Strike") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant — Arcane"
    oracleText = "Target creature gets +1/+0 and gains first strike until end of turn.\n" +
        "Splice onto Arcane—Tap an untapped white creature you control. (As you cast an Arcane spell, you may reveal this card from your hand and pay its splice cost. If you do, add this card's effects to that spell.)"

    splice(Costs.additional.TapPermanents(filter = GameObjectFilter.Creature.withColor(Color.WHITE)))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 0, t) then Effects.GrantKeyword(Keyword.FIRST_STRIKE, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "8"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3ed548e0-9196-4bfc-9cfd-149abb945574.jpg?1783944215"
        ruling("2013-06-07", "You reveal all cards you intend to splice at the same time. Each individual card can be spliced only once onto any one spell.")
        ruling("2013-06-07", "If all of the spell’s targets are illegal when the spell tries to resolve, it won’t resolve and none of its effects will happen.")
        ruling("2013-06-07", "You choose all targets for the spell after revealing cards you want to splice, including any targets required by the text of any of those cards. You may choose a different target for each instance of the word “target” on the resulting spell.")
        ruling("2013-06-07", "A card with a splice ability can’t be spliced onto itself because the spell is on the stack (and not in your hand) when you reveal the cards you want to splice onto it.")
    }
}
