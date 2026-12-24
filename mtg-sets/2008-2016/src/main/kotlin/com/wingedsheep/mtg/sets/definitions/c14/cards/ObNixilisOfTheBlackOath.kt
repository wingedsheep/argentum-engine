package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ObNixilisOfTheBlackOath = card("Ob Nixilis of the Black Oath") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Planeswalker — Nixilis"
    oracleText = "+2: Each opponent loses 1 life. You gain life equal to the life lost this way.\n" +
        "−2: Create a 5/5 black Demon creature token with flying. You lose 2 life.\n" +
        "−8: You get an emblem with \"{1}{B}, Sacrifice a creature: You gain X life and draw X cards, where " +
        "X is the sacrificed creature's power.\"\n" +
        "Ob Nixilis of the Black Oath can be your commander."

    startingLoyalty = 3

    loyaltyAbility(+2) {
        effect = Effects.DrainLife(1)
        description = "Each opponent loses 1 life. You gain life equal to the life lost this way."
    }

    loyaltyAbility(-2) {
        effect = Effects.CreateToken(
            power = 5,
            toughness = 5,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Demon"),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/c/6/c655cd86-ed24-46e4-95d8-7eb1cf251de4.jpg?1783938798",
        ) then Effects.LoseLife(2, EffectTarget.Controller)
        description = "Create a 5/5 black Demon creature token with flying. You lose 2 life."
    }

    loyaltyAbility(-8) {
        val emblem = "{1}{B}, Sacrifice a creature: You gain X life and draw X cards, where X is the sacrificed creature's power."
        val ability = grantedActivatedAbility {
            cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.Sacrifice(GameObjectFilter.Creature))
            val power = DynamicAmounts.sacrificedPower()
            effect = Effects.GainLife(power) then Effects.DrawCards(power)
            description = emblem
        }
        effect = Effects.CreatePermanentEmblem(ownedActivatedAbilities = listOf(ability), emblemDescription = emblem)
        description = "You get an emblem with \"$emblem\""
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "27"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf472be9-f375-455e-a800-7af5258f4e59.jpg?1783938869"
    }
}
