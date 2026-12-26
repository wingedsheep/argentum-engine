package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BolaWarrior = card("Bola Warrior") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Spellshaper Warrior"
    power = 1
    toughness = 1
    oracleText = "{R}, {T}, Discard a card: Target creature can't block this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap, Costs.Discard())
        val t = target(TargetFilter.Creature)
        effect = Effects.CantBlock(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Adam Rex"
        flavorText = "The ingredients for panic include equal parts danger, uncertainty, and helplessness."
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc6e1de6-e7e0-4037-896a-f80c54b8ef5c.jpg?1783945822"
    }
}
