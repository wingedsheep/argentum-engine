package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SanguinePraetor = card("Sanguine Praetor") {
    manaCost = "{6}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Avatar Praetor"
    power = 7
    toughness = 5
    oracleText = "{B}, Sacrifice a creature: Destroy each creature with the same mana value as the sacrificed creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.DestroyAll(GameObjectFilter.Creature.manaValueEqualsDynamic(DynamicAmounts.sacrificedManaValue()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "rk post"
        flavorText = "\"Our fealty to guilds dooms us. The old gods shall resurface. Our skins will wave upon the guild-masts over emptied streets, and our bones will clatter in the wind.\"\n—Ilromov, traveling storyteller"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/8291b1a9-2d04-4dd7-b8c5-3b1018aa0d2f.jpg"
    }
}
