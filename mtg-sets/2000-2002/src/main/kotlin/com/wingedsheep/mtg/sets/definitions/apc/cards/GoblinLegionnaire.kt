package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GoblinLegionnaire = card("Goblin Legionnaire") {
    manaCost = "{R}{W}"
    colorIdentity = "WR"
    typeLine = "Creature — Goblin Soldier"
    power = 2
    toughness = 2
    oracleText = "{R}, Sacrifice this creature: It deals 2 damage to any target.\n" +
        "{W}, Sacrifice this creature: Prevent the next 2 damage that would be dealt to any target this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.SacrificeSelf)
        val t = target(Targets.Any)
        effect = Effects.DealDamage(2, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.SacrificeSelf)
        val t = target(Targets.Any)
        effect = Effects.PreventNextDamage(2, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103"
        artist = "Mark Romanoski"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c684407e-277a-4e32-a978-cdac9548acce.jpg?1783945334"
    }
}
