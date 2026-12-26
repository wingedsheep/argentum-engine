package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val EndbringersRevel = card("Endbringer's Revel") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "{4}: Return target creature card from a graveyard to its owner's hand. Any player may activate " +
        "this ability but only as a sorcery."

    activatedAbility {
        cost = Costs.Mana("{4}")
        val t = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.ReturnToHandFromGraveyard(t)
        timing = TimingRule.SorcerySpeed
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "63"
        artist = "Pete Venters"
        flavorText = "First death. Then Shauku."
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b76843b0-0e71-473b-8c9b-6a8bc30255da.jpg?1783945784"
    }
}
