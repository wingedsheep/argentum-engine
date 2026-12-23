package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WhirlingCatapult = card("Whirling Catapult") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, Exile the top two cards of your library: This artifact deals 1 damage to each creature with " +
        "flying and each player."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.ExileTopOfLibrary(2))
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures.withKeyword(Keyword.FLYING),
            Effects.DealDamage(1, EffectTarget.IterationEntity)
        ) then Effects.ForEachPlayer(Player.Each, listOf(Effects.DealDamage(1, EffectTarget.Controller)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "Dan Frazier"
        flavorText = "\"Direct confrontation never was to the Orcs' taste.\"\n—General Varchild"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/6206d65a-6907-4d11-acb0-8820277f2cf2.jpg?1783947158"
        ruling("2008-10-01", "If your library has fewer than two cards in it, you can't activate the ability.")
    }
}
