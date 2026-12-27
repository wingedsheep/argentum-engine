package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val FearMyAuthority = card("Fear My Authority") {
    colorIdentity = ""
    typeLine = "Ongoing Scheme"
    oracleText = "(An ongoing scheme remains face up until it's abandoned.)\nCreatures you control get +2/+2 and have fear. (They can't be blocked except by artifact creatures and/or black creatures.)\nAt the beginning of your upkeep, abandon this scheme unless you discard a card or pay 3 life."

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter.AllCreaturesYouControl)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FEAR, GroupFilter.AllCreaturesYouControl)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val offered = chooseUpTo(
                1, gather(Zone.HAND),
                prompt = "Discard a card, or skip to pay 3 life or abandon this scheme",
                selectedLabel = "Discard"
            )
            ifNotEmpty(offered) {
                discard(offered)
            } orElse {
                run(Effects.MayPay(
                    cost = Effects.PayLife(3),
                    then = Effects.Nothing,
                    otherwise = VariantEffects.abandonScheme()
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "333"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d946f827-22d4-4681-b6dd-4e05b0101aa9.jpg?1783909559"
    }
}
