package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantAdditionalLandDrop

val MyTendrilsRunDeep = card("My Tendrils Run Deep") {
    colorIdentity = ""
    typeLine = "Ongoing Scheme"
    oracleText = "(An ongoing scheme remains face up until it's abandoned.)\nYou may play an additional land on each of your turns.\nAt the beginning of your end step, if you control six or more lands, draw two cards, then abandon this scheme."

    staticAbility {
        ability = GrantAdditionalLandDrop(count = 1)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.YouControlAtLeast(6, GameObjectFilter.Land)
        effect = Effects.DrawCards(2) then VariantEffects.abandonScheme()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "345"
        artist = "Marcela Bolívar"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/1829a79c-9384-4597-9003-b90568d82e13.jpg?1783909545"
        ruling("2024-09-20", "The effect of My Tendrils Run Deep that allows you to play an additional land is cumulative with similar effects. For example, if My Tendrils Run Deep is in your command zone face up and you control Exploration (an enchantment with \"You may play an additional land on each of your turns.\"), you'll be able to play three lands during each of your turns.")
    }
}
