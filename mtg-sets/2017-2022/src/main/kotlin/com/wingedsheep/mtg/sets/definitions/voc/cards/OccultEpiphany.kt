package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val OccultEpiphany = card("Occult Epiphany") {
    manaCost = "{X}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Draw X cards, then discard X cards. Create a 1/1 white Spirit creature token with flying for each " +
        "card type among cards discarded this way."

    spell {
        effect = Effects.Pipeline {
            run(Effects.DrawCards(DynamicAmounts.xValue()))
            val discarded = discardTogether(Player.You, DynamicAmounts.xValue())
            run(Effects.CreateToken(
                count = DynamicAmounts.distinctCardTypesIn(discarded),
                power = 1, toughness = 1, creatureTypes = setOf("Spirit"),
                colors = setOf(Color.WHITE), keywords = setOf(Keyword.FLYING),
                imageUri = "https://cards.scryfall.io/normal/front/6/b/6bee4081-5d74-4cc2-ba2f-887bc8799513.jpg?1783924700"
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Jason Rainville"
        flavorText = "In a single unending moment, a hundred lifetimes of knowledge coursed through his unraveling mind."
        imageUri = "https://cards.scryfall.io/normal/front/6/9/6920c895-bc98-4871-a53f-219fa27a74e5.jpg?1797747372"
        ruling("2021-11-19", "The card types that you can discard include artifact, creature, enchantment, land, planeswalker, instant, and sorcery. Legendary, basic, and snow are supertypes, not card types. Human, Equipment, and Aura are subtypes, not card types.")
    }
}
