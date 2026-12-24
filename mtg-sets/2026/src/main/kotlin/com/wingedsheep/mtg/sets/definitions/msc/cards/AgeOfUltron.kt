package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AgeOfUltron = card("Age of Ultron") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — For each opponent, destroy up to one target nonartifact creature that player controls.\n" +
        "II — For each opponent, you create a 2/2 colorless Robot Villain artifact creature token.\n" +
        "III — Artifact creatures you control gain deathtouch until end of turn. Put a +1/+1 counter on " +
        "each of them."

    sagaChapter(1) {
        targets(
            TargetFilter(GameObjectFilter.Creature.opponentControls().nonartifact()),
            optional = true,
            dynamicMaxCount = DynamicAmounts.playerCount(Player.EachOpponent),
            differentControllers = true,
        )
        effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0)))
    }

    sagaChapter(2) {
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = DynamicAmounts.playerCount(Player.EachOpponent),
            creatureTypes = setOf("Robot", "Villain"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/9/5/957221ab-3614-446c-b436-f4f620d91a9c.jpg?1783902796"
        )
    }

    sagaChapter(3) {
        effect = Patterns.Group.grantKeywordToAll(Keyword.DEATHTOUCH, GroupFilter(GameObjectFilter.ArtifactCreature.youControl())) then
            Effects.ForEachInGroup(GroupFilter(GameObjectFilter.ArtifactCreature.youControl()), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Serena Malyon"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54050442-c9b1-481a-a1cd-77c147e9013e.jpg?1783903290"
    }
}
