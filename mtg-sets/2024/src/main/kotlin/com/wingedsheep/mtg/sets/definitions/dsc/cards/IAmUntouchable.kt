package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantHexproofToController
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val IAmUntouchable = card("I Am Untouchable") {
    colorIdentity = ""
    typeLine = "Ongoing Scheme"
    oracleText = "(An ongoing scheme remains face up until it's abandoned.)\nYou and permanents you control have hexproof.\nWhen combat damage is dealt to you, create a 4/4 colorless Scarecrow artifact creature token with vigilance, then abandon this scheme."

    staticAbility {
        ability = GrantHexproofToController
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HEXPROOF, GroupFilter.AllPermanentsYouControl)
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Any).dealCombatDamageToYou()
        effect = Effects.CreateToken(
            power = 4,
            toughness = 4,
            creatureTypes = setOf("Scarecrow"),
            artifactToken = true,
            keywords = setOf(Keyword.VIGILANCE)
        ) then VariantEffects.abandonScheme()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "336"
        artist = "Bartek Fedyczak"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30c176fd-af4d-41f3-bc55-6961bba7bc38.jpg?1783909551"
        ruling("2024-09-20", "The last ability triggers only once whenever you're dealt combat damage, no matter how many creatures deal combat damage to you at the same time.")
    }
}
