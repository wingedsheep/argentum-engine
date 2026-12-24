package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AngelicSellSword = card("Angelic Sell-Sword") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel Mercenary"
    power = 4
    toughness = 4
    oracleText = "Flying, vigilance\n" +
        "Whenever this creature or another nontoken creature you control enters, create a 1/1 red " +
        "Mercenary creature token with \"{T}: Target creature you control gets +1/+0 until end of turn. " +
        "Activate only as a sorcery.\"\n" +
        "Whenever this creature attacks, if its power is 6 or greater, draw a card."

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.another(GameObjectFilter.Creature.nontoken().youControl()).enters())
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Mercenary"),
            colors = setOf(Color.RED),
            activatedAbilities = listOf(
                grantedActivatedAbility {
                    cost = Costs.Tap
                    val creature = target(TargetFilter.CreatureYouControl)
                    effect = Effects.ModifyStats(1, 0, creature)
                    timing = TimingRule.SorcerySpeed
                }
            ),
            imageUri = "https://cards.scryfall.io/normal/front/5/f/5f04607f-eed2-462e-897f-82e41e5f7049.jpg?1783911526"
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Any.powerAtLeast(6))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Ekaterina Burmak"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/7581a319-8d15-4b67-a3d5-b90f1e99079b.jpg?1783911971"
    }
}
