package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TranquilGrove = card("Tranquil Grove") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "{1}{G}{G}: Destroy all other enchantments."

    activatedAbility {
        cost = Costs.Mana("{1}{G}{G}")
        effect = Effects.DestroyAll(GameObjectFilter.Enchantment.otherThan(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "142"
        artist = "Dylan Martens"
        flavorText = "\"Even the fiercest storm has a peaceful eye.\"\n—Hanna, *Weatherlight* navigator"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4a145f2-b59d-4728-922c-9bc228451432.jpg?1783946717"
    }
}
