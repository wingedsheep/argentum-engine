package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val SplicersSkill = card("Splicer's Skill") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Create a 3/3 colorless Phyrexian Golem artifact creature token.\n" +
        "Splice onto instant or sorcery {3}{W} (As you cast an instant or sorcery spell, you may reveal this card from your hand and pay its splice cost. If you do, add this card's effects to that spell.)"

    keywordAbility(KeywordAbility.Splice(ManaCost.parse("{3}{W}"), onto = null))

    spell {
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Phyrexian", "Golem"),
            artifactToken = true
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "31"
        artist = "Jason Felix"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c59dfb0f-45c7-431f-b5a3-d9b429fc6dde.jpg?1783933154"
        ruling("2019-06-14", "If a spell is copied, choices made while casting it are copied, so the copy will have the same abilities spliced onto it as the original.")
        ruling("2019-06-14", "You reveal all cards you intend to splice at the same time. Each individual card can be spliced only once onto any one spell, although multiple cards with the same name may be spliced onto one spell.")
        ruling("2019-06-14", "If the spell is countered, any cards you spliced onto it remain in your hand.")
        ruling("2019-06-14", "The abilities spliced onto the spell happen last, after all of that spell’s other effects. Notably, the Golem won’t be on the battlefield yet if the spell has an effect that affects all creatures, all creatures you control, or similar.")
        ruling("2019-06-14", "If all of the spell’s targets are illegal when the spell tries to resolve, it won’t resolve and none of its effects will happen, including those from cards spliced onto it.")
        ruling("2019-06-14", "The legality of a spell’s targets is checked only as that spell begins to resolve. If the spell this card is spliced onto causes its targets to become illegal while it’s resolving (for example, by removing them from the battlefield) you’ll still create a Golem.")
    }
}
