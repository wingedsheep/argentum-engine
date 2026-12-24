package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val InciteRebellion = card("Incite Rebellion") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "For each player, Incite Rebellion deals damage to that player and each creature that player " +
        "controls equal to the number of creatures they control."

    spell {
        // Two single-damage loops, so all of it is dealt at the same time.
        effect = Effects.ForEachPlayer(
            Player.Each,
            Effects.DealDamage(DynamicAmounts.creaturesYouControl(), EffectTarget.Controller, damageSource = EffectTarget.Self),
        ) then Patterns.Group.dealDamageToAll(
            DynamicAmounts.battlefield(Player.ControllerOfIterationEntity, GameObjectFilter.Creature).count(),
            GroupFilter.AllCreatures,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Alex Horley-Orlandelli"
        flavorText = "Nothing breaks the monotony like a good old-fashioned riot."
        imageUri = "https://cards.scryfall.io/normal/front/6/2/628c4a6f-6970-407d-a774-e67bfcdf7ee2.jpg?1783938867"
        ruling("2014-11-07", "The damage is dealt simultaneously. If this causes all players to have 0 or less life, the game is a draw.")
    }
}
