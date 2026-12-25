package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KingSolomonsFrogs = card("King Solomon's Frogs") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Artifact"
    oracleText = "Flash\n" +
        "When King Solomon's Frogs enters, if you cast it, for each opponent, exile up to one target " +
        "permanent that player controls with mana value 3 or greater. For each permanent exiled this way, " +
        "its controller draws a card.\n" +
        "{3}, {T}, Exile King Solomon's Frogs: You become the monarch."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouCastIt()
        targets(
            TargetFilter(GameObjectFilter.Permanent.opponentControls().manaValueAtLeast(3)),
            optional = true,
            dynamicMaxCount = DynamicAmounts.playerCount(Player.EachOpponent),
            differentControllers = true
        )
        effect = Effects.ForEachTarget(
            Effects.Pipeline {
                val controller = storePlayer(Player.ControllerOf("target permanent"))
                val chosen = gather(CardSource.Entity(EffectTarget.ContextTarget(0)))
                val exiled = moveTracked(chosen, CardDestination.ToZone(Zone.EXILE))
                ifNotEmpty(exiled) {
                    run(Effects.DrawCards(1, controller.asTarget(0)))
                }
            }
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap, Costs.ExileSelf)
        effect = Effects.BecomeMonarch()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Michele Giorgi"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/6908808f-e47e-4acb-a405-41b8018a5729.jpg?1796744845"
    }
}
