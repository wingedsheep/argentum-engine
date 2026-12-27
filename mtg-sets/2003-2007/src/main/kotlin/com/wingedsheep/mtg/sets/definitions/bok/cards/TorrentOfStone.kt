package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.splice
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TorrentOfStone = card("Torrent of Stone") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Arcane"
    oracleText = "Torrent of Stone deals 4 damage to target creature.\n" +
        "Splice onto Arcane—Sacrifice two Mountains. (As you cast an Arcane spell, you may reveal this card from your hand and pay its splice cost. If you do, add this card's effects to that spell.)"

    splice(Costs.additional.SacrificePermanent(GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN), count = 2))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(4, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "119"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/716ae2ca-800a-4cc0-8cb1-fe8d6495306f.jpg?1783944187"
        ruling("2005-02-01", "You can sacrifice any two lands that have the subtype Mountain to splice Torrent of Stone onto an Arcane spell, not just lands named Mountain.")
        ruling("2013-06-07", "If all of the spell’s targets are illegal when the spell tries to resolve, it won’t resolve and none of its effects will happen.")
        ruling("2013-06-07", "You choose all targets for the spell after revealing cards you want to splice, including any targets required by the text of any of those cards. You may choose a different target for each instance of the word “target” on the resulting spell.")
        ruling("2013-06-07", "You reveal all cards you intend to splice at the same time. Each individual card can be spliced only once onto any one spell.")
        ruling("2013-06-07", "A card with a splice ability can’t be spliced onto itself because the spell is on the stack (and not in your hand) when you reveal the cards you want to splice onto it.")
    }
}
