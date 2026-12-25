package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.CommanderDeckRule
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheUnluckiestPlaneswalker = card("The Unluckiest Planeswalker") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Planeswalker"
    oracleText = "Rulebreaker — A deck with this commander can have Aura cards of any color identity and any basic " +
        "land cards.\n" +
        "+1: Add one mana of any color. When you spend this mana to cast an Aura spell this turn, create a " +
        "1/1 red Gremlin creature token.\n" +
        "−3: Discard your hand, then draw cards equal to twice the number of Auras you control. For each " +
        "Aura attached to you, attach it to an opponent of your choice.\n" +
        "The Unluckiest Planeswalker can be your commander."

    startingLoyalty = 4

    commanderDeckRule = CommanderDeckRule(offIdentity = GameObjectFilter.BasicLand or GameObjectFilter.Any.withSubtype("Aura"))

    loyaltyAbility(1) {
        effect = Effects.AddManaOfChoice(
            riders = setOf(ManaSpellRider.TriggersWhenSpent(
                GameObjectFilter.Any.withSubtype("Aura"),
                Effects.CreateToken(1, 1, colors = setOf(Color.RED), creatureTypes = setOf("Gremlin"))
            ))
        )
    }

    loyaltyAbility(-3) {
        effect = Patterns.Hand.discardHand() then
            Effects.DrawCards(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Aura")).count() * 2) then
            Effects.Pipeline {
                val auras = gather(CardSource.AttachedTo(EffectTarget.Controller, GameObjectFilter.Permanent.withSubtype("Aura")))
                run(Effects.ForEachInCollection(auras,
                    Effects.AttachToChosenHost(EffectTarget.IterationEntity, playerHosts = Player.EachOpponent)
                ))
            }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abaa08a6-62aa-4f2f-8be9-5950c2b32dc4.jpg?1792739927"
    }
}
