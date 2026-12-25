package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantPlayLands
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val LimitedResources = card("Limited Resources") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, each player chooses five lands they control and sacrifices the rest.\n" +
        "Players can't play lands as long as ten or more lands are on the battlefield."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            eachPlayerKeepsAndSacrificesRest(5, GameObjectFilter.Land)
        }
    }

    staticAbility {
        ability = PlayersCantPlayLands(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.count(Player.Each, Zone.BATTLEFIELD, GameObjectFilter.Land),
                ComparisonOperator.GTE, DynamicAmounts.fixed(10)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Keith Parkinson"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20ae3609-a3cc-486c-94f6-b8f647adfb47.jpg?1783946531"
        ruling("2004-10-04", "The sacrificed lands are chosen during resolution. The current player chooses first.")
        ruling("2004-10-04", "If a player has less than 5 lands, they get to pick and keep all of their lands.")
        ruling("2004-10-04", "You can put lands onto the battlefield using effects, you just can’t play lands from your hand as an action.")
    }
}
