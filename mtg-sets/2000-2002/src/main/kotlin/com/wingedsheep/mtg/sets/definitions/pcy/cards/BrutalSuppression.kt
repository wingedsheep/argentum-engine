package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.IncreaseActivatedAbilityCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BrutalSuppression = card("Brutal Suppression") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Activated abilities of nontoken Rebels cost an additional \"Sacrifice a land\" to activate."

    staticAbility {
        ability = IncreaseActivatedAbilityCost(
            filter = GroupFilter(GameObjectFilter.Permanent.nontoken().withSubtype("Rebel")),
            amount = DynamicAmounts.fixed(0),
            additionalSacrifice = GameObjectFilter.Land
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "85"
        artist = "Val Mayerik"
        flavorText = "\"They no longer care about their own suffering. Show them something worse.\"\n—Latulla, Keldon overseer"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17b3725b-924d-4137-9078-1a28f06c84fa.jpg?1783945780"
        ruling("2016-06-08", "Activated abilities contain a colon. They’re generally written “[Cost]: [Effect].” Some keywords are activated abilities and will have colons in their reminder text.")
    }
}
