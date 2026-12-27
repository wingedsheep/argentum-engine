package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val Everdream = card("Everdream") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Draw a card.\n" +
        "Splice onto instant or sorcery {2}{U} (As you cast an instant or sorcery spell, you may reveal this card from your hand and pay its splice cost. If you do, add this card's effects to that spell.)"

    keywordAbility(KeywordAbility.Splice(ManaCost.parse("{2}{U}"), onto = null))

    spell {
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "47"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e744c42c-6bcc-42c0-9346-102b8368c377.jpg?1783933145"
        ruling("2019-06-14", "If the spell is countered, any cards you spliced onto it remain in your hand.")
        ruling("2019-06-14", "The abilities spliced onto the spell happen last, after all of that spell’s other effects.")
        ruling("2019-06-14", "If all of the spell’s targets are illegal when the spell tries to resolve, it won’t resolve and none of its effects will happen, including those from cards spliced onto it.")
        ruling("2019-06-14", "The legality of a spell’s targets is checked only as that spell begins to resolve. If the spell this card is spliced onto causes its targets to become illegal while it’s resolving (for example, by removing them from the battlefield), you’ll still draw a card.")
        ruling("2019-06-14", "If a spell is copied, choices made while casting it are copied, so the copy will have the same abilities spliced onto it as the original.")
        ruling("2019-06-14", "You reveal all cards you intend to splice at the same time. Each individual card can be spliced only once onto any one spell, although multiple cards with the same name may be spliced onto one spell.")
    }
}
