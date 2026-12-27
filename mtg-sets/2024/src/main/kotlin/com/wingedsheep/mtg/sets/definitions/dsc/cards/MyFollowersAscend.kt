package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val MyFollowersAscend = card("My Followers Ascend") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, put five +1/+1 counters on a creature you control and it gains flying and vigilance until end of turn. If you control no creatures, instead create a 4/4 colorless Scarecrow artifact creature token with vigilance."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.If(
            condition = Conditions.YouControl(GameObjectFilter.Creature),
            then = Effects.Pipeline {
                val creature = chooseExactly(
                    1, gather(GameObjectFilter.Creature.youControl()),
                    prompt = "Choose a creature to receive five +1/+1 counters"
                ).asTarget
                run(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 5, creature))
                run(Effects.GrantKeyword(Keyword.FLYING, creature))
                run(Effects.GrantKeyword(Keyword.VIGILANCE, creature))
            },
            otherwise = Effects.CreateToken(
                power = 4,
                toughness = 4,
                creatureTypes = setOf("Scarecrow"),
                artifactToken = true,
                keywords = setOf(Keyword.VIGILANCE)
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "343"
        artist = "Steven Russell Black"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5cdd3912-cba1-406f-9d50-5e656456ef11.jpg?1783909547"
    }
}
