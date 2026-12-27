package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val DragonArch = card("Dragon Arch") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: You may put a multicolored creature card from your hand onto the battlefield."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Patterns.Hand.putFromHand(filter = GameObjectFilter.Creature and GameObjectFilter.Multicolored)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "135"
        artist = "Dana Knutson"
        flavorText = "In their hunger for the arch's power, mages often forget that it only makes dragons easier to summon. It doesn't make them easier to control."
        imageUri = "https://cards.scryfall.io/normal/front/e/e/eec581b8-e509-420c-b142-afaa6dd06cc8.jpg?1783945326"
        ruling("2007-05-01", "Putting the card onto the battlefield is optional. When the ability resolves, you can choose not to.")
        ruling("2004-10-04", "A multicolored card has more than one color in its mana cost.")
    }
}
