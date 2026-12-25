package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BagOfDevouring = card("Bag of Devouring") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Artifact"
    oracleText = "Whenever you sacrifice another nontoken artifact or creature, exile it.\n" +
        "{2}, {T}, Sacrifice another artifact or creature: Draw a card.\n" +
        "{3}, {T}, Sacrifice this artifact: Roll a d10. Return up to X cards from among cards exiled with " +
        "this artifact to their owners' hands, where X is the result."

    triggeredAbility {
        trigger = Triggers.you.sacrificesAnother((GameObjectFilter.Artifact or GameObjectFilter.Creature).nontoken())
        effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.EXILE, fromZone = Zone.GRAVEYARD, linkToSource = true)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeAnother(GameObjectFilter.Artifact or GameObjectFilter.Creature)
        )
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.Pipeline {
            val result = rollDiceResult(sides = 10)
            val cards = gather(CardSource.FromLinkedExile())
            val chosen = chooseUpTo(result.amount, from = cards, prompt = "Return cards to their owners’ hands")
            run(Effects.ForEachInCollection(chosen, Effects.Move(EffectTarget.IterationEntity, Zone.HAND, fromZone = Zone.EXILE)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Sean Murray"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d183e52b-432d-4b4d-803c-33f7a5f178f1.jpg?1783926251"
        ruling("2021-07-23", "If the card you sacrifice isn't still in the graveyard as the first ability resolves, it won't be exiled. It won't be a card exiled with Bag of Devouring for the third ability.")
        ruling("2021-07-23", "Bag of Devouring's first ability is a triggered ability that happens when you sacrifice permanents, but you can't just sacrifice permanents whenever you want. You need to have some other means to do so, such as activating Bag of Devouring's second ability.")
    }
}
