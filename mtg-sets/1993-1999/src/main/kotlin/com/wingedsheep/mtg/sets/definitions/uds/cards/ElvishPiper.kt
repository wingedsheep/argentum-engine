package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Elvish Piper
 * {3}{G}
 * Creature — Elf Shaman
 * 1/1
 * {G}, {T}: You may put a creature card from your hand onto the battlefield.
 */
val ElvishPiper = card("Elvish Piper") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Shaman"
    oracleText = "{G}, {T}: You may put a creature card from your hand onto the battlefield."
    power = 1
    toughness = 1

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.Tap)
        effect = Patterns.Hand.putFromHand(filter = GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "104"
        artist = "Scott M. Fischer"
        flavorText = "From Gaea grew the world, and the world was silent. From Gaea grew the world's elves, and the world was silent no more.\n—Elvish teaching"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55e76333-0959-4572-a1ca-d77f76da1279.jpg?1783946063"
        ruling("2007-05-01", "Putting the card onto the battlefield is optional. When the ability resolves, you can choose not to.")
    }
}
