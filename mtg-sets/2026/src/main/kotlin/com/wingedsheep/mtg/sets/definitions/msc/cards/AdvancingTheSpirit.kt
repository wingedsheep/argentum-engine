package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.OnceOnlyAbilityKind
import com.wingedsheep.sdk.scripting.ReduceActivatedAbilityCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AdvancingTheSpirit = card("Advancing the Spirit") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, draw a card.\n" +
        "You may pay {0} rather than pay the power-up cost of the first power-up ability you activate " +
        "during each of your turns."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
    }

    staticAbility {
        ability = ReduceActivatedAbilityCost(
            filter = GroupFilter(GameObjectFilter.Permanent.youControl()), amount = DynamicAmounts.fixed(0),
            onceOnlyKind = OnceOnlyAbilityKind.POWER_UP, firstEachTurn = true,
            freeFirstPowerUp = true
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "712"
        artist = "Julie Bell"
        flavorText = "\"I am the old ways from which we came. I am here because the universe demanded it.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85d0495c-cca0-4aeb-a03e-2bc102b3c556.jpg?1783903042"
    }
}
