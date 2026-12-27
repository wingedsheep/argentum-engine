package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReduceActivatedAbilityCost
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheDiningCar = card("The Dining Car") {
    colorIdentity = ""
    typeLine = "Plane — Spacecraft"
    oracleText = "When you planeswalk to The Dining Car, each player creates a Food token.\nSixty-Six Seconds — At the beginning of your upkeep, sacrifice a creature with the least toughness among creatures you control. Then investigate.\nWhenever chaos ensues, activated abilities of artifact tokens you control cost {2} less to activate this turn."

    triggeredAbility {
        trigger = VariantTriggers.planeswalkTo()
        effect = Effects.ForEachPlayer(Player.Each, Effects.CreateFood())
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val least = filter(gather(GameObjectFilter.Creature.youControl()), CollectionFilter.LeastToughness)
            sacrifice(chooseExactly(1, least, prompt = "Sacrifice a creature with the least toughness"))
            run(Effects.Investigate())
        }
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.GrantStaticAbility(
            ReduceActivatedAbilityCost(
                filter = GroupFilter(GameObjectFilter.Artifact.token().youControl()),
                amount = DynamicAmounts.fixed(2),
            ),
            target = EffectTarget.Controller,
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "578"
        artist = "Pablo Mendoza"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf6193ea-4906-4097-8e30-431220f9e35c.jpg?1783914470"
    }
}
