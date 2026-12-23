package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GargantuanGorilla = card("Gargantuan Gorilla") {
    manaCost = "{4}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ape"
    power = 7
    toughness = 7
    oracleText = "At the beginning of your upkeep, you may sacrifice a Forest. If you sacrifice a snow Forest this " +
        "way, this creature gains trample until end of turn. If you don't sacrifice a Forest, sacrifice " +
        "this creature and it deals 7 damage to you.\n" +
        "{T}: This creature deals damage equal to its power to another target creature. That creature " +
        "deals damage equal to its power to this creature."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val forests = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Land.withSubtype(Subtype.FOREST)))
            val chosen = chooseUpTo(1, from = forests, prompt = "You may sacrifice a Forest")
            ifNotEmpty(chosen) {
                val snow = filter(chosen, GameObjectFilter.Land.snow())
                sacrifice(chosen)
                ifNotEmpty(snow) {
                    run(Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.Self, Duration.EndOfTurn))
                }
            } orElse {
                run(Effects.SacrificeTarget(EffectTarget.Self) then Effects.DealDamage(7, EffectTarget.Controller))
            }
        }
        description = "At the beginning of your upkeep, you may sacrifice a Forest. If you sacrifice a snow Forest " +
            "this way, this creature gains trample until end of turn. If you don't sacrifice a Forest, sacrifice " +
            "this creature and it deals 7 damage to you."
    }

    activatedAbility {
        cost = Costs.Tap
        val other = target(TargetFilter.OtherCreature)
        // These are two damage instructions. The first still uses last known power if the source left.
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), other) then
            Effects.DealDamage(DynamicAmounts.powerOf(other), EffectTarget.Self, damageSource = other)
        description = "{T}: This creature deals damage equal to its power to another target creature. " +
            "That creature deals damage equal to its power to this creature."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "Greg Simanson"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49f367c2-f47e-43e1-9936-4324be664475.jpg?1783947172"
        ruling("2004-10-04", "Giving either creature first strike does not affect the ability.")
        ruling("2004-10-04", "If this leaves the battlefield before its activated ability resolves, it will still deal damage to the targeted creature. On the other hand, if the targeted creature leaves the battlefield before the ability resolves, the ability won't resolve and no damage will be dealt.")
    }
}
