package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantAlternativeCastingCost

val FistOfSuns = card("Fist of Suns") {
    manaCost = "{3}"
    colorIdentity = "WUBRG"
    typeLine = "Artifact"
    oracleText = "You may pay {W}{U}{B}{R}{G} rather than pay the mana cost for spells you cast."

    staticAbility {
        ability = GrantAlternativeCastingCost(cost = "{W}{U}{B}{R}{G}")
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "123"
        artist = "Arnie Swekel"
        flavorText = "\"It is all in my grasp. Every petty dream, every grand scheme, every soul, every fear. It all flows through me and from me.\"\n—Memnarch"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/9997c580-596b-43d5-b4a0-9acc8fc2ef26.jpg?1783944381"
        ruling("2004-12-01", "If you apply Fist of Suns's alternative cost to a spell with {X} in its mana cost, X is 0.")
        ruling("2004-12-01", "Fist of Suns's ability is an alternative cost to cast a spell. You can't combine this with other alternative costs, such as flashback. You can pay additional costs, such as kicker, in addition to this alternative cost.")
        ruling("2004-12-01", "If you cast a spell for which mana of any color can be spent to cast it, you may cast it for Fist of Suns's alternative cost and still spend any color of mana to cover that cost.")
        ruling("2014-02-01", "If you pay {W}{U}{B}{R}{G} rather than pay the mana cost of a spell with {X} in its mana cost, the only legal choice for X is 0.")
    }
}
