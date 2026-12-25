package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpotFelisCatus = card("Spot, Felis catus") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Cat"
    power = 1
    toughness = 1
    oracleText = "Whenever Spot or another nontoken legendary permanent you control enters, create a Food token. " +
        "(It's an artifact with \"{2}, {T}, Sacrifice this token: You gain 3 life.\")\n" +
        "{4}, Sacrifice a Food: Destroy target artifact."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.another(GameObjectFilter.Permanent.youControl().nontoken().legendary()).enters())
        effect = Effects.CreateFood()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Sacrifice(GameObjectFilter.Any.withSubtype("Food")))
        val t = target(TargetFilter.Artifact)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Leesha Hannigan"
        flavorText = "\"Spot, you are disrupting my ability to work.\"\n—Lieutenant Commander Data"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/ccdc8c1a-68ba-4498-a336-13676d8de107.jpg?1792508380"
        ruling("2026-10-07", "If an effect refers to a Food, it means any Food artifact, not just a Food artifact token. For example, you can sacrifice Tea, Earl Grey, Hot (an \"Artifact — Food\") to activate Spot's last ability. You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Spot's last ability.")
    }
}
