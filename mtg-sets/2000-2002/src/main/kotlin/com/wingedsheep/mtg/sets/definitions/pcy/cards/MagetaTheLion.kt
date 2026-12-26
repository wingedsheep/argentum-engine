package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val MagetaTheLion = card("Mageta the Lion") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Spellshaper"
    power = 3
    toughness = 3
    oracleText = "{2}{W}{W}, {T}, Discard two cards: Destroy all creatures except for Mageta. Those creatures can't " +
        "be regenerated."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{W}{W}"), Costs.Tap, Costs.Discard(count = 2))
        effect = Effects.DestroyAll(GameObjectFilter.Creature.notSourceItself(), noRegenerate = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Brom"
        flavorText = "In the jungle of war there is always a Lion."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/5861dffc-5afa-44a3-a3fa-9fd440093377.jpg?1783945797"
    }
}
