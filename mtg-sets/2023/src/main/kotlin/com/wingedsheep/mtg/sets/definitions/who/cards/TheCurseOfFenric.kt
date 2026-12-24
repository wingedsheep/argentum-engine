package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val TheCurseOfFenric = card("The Curse of Fenric") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — For each player, destroy up to one target creature that player controls. For each creature " +
        "destroyed this way, its controller creates a 3/3 green Mutant creature token with deathtouch.\n" +
        "II — Target nontoken creature becomes a 6/6 legendary Horror creature named Fenric and loses all " +
        "abilities.\n" +
        "III — Target Mutant fights another target creature named Fenric."

    sagaChapter(1) {
        target = TargetObject(
            filter = TargetFilter.Creature,
            ownerDistribution = OwnerDistribution.UP_TO_ONE,
            distributeByController = true
        )
        effect = Effects.ForEachTarget(Effects.IfYouDo(Effects.Destroy(EffectTarget.ContextTarget(0)), Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Mutant"),
            colors = setOf(Color.GREEN),
            keywords = setOf(Keyword.DEATHTOUCH),
            controller = EffectTarget.TargetController,
            imageUri = "https://cards.scryfall.io/normal/front/b/2/b2e4fa4c-b68c-406c-80af-97257518a884.jpg?1783914697"
        ),
            successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.DESTROYED)
        ))
    }

    sagaChapter(2) {
        val creature = target(TargetFilter(GameObjectFilter.Creature.nontoken()))
        effect = Effects.BecomeArtifact(
            target = creature,
            cardTypes = setOf("CREATURE"),
            subtypes = setOf("Horror"),
            colors = null,
            name = "Fenric"
        ) then Effects.SetBasePowerAndToughness(6, 6, creature, Duration.Permanent) then
            Effects.AddCardType("LEGENDARY", creature, Duration.Permanent)
    }

    sagaChapter(3) {
        val mutant = target(TargetFilter(GameObjectFilter.Creature.withSubtype("Mutant")))
        val fenric = target(TargetOther(
            TargetObject(filter = TargetFilter(GameObjectFilter.Creature.named("Fenric"))), excludeSource = false
        ))
        effect = Effects.Fight(mutant, fenric)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "118"
        artist = "Tatiana Veryayskaya"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e399b70-d793-4833-8317-557fa98a611c.jpg?1783914638"
    }
}
