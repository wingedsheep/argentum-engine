package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SigardianZealot = card("Sigardian Zealot") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Cleric"
    power = 3
    toughness = 3
    oracleText = "At the beginning of combat on your turn, choose any number of creatures with different powers. " +
        "Each of them gets +X/+X and gains vigilance until end of turn, where X is this creature's power."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.Pipeline {
            val creatures = chooseAnyNumber(
                gather(GameObjectFilter.Creature),
                restrictions = listOf(SelectionRestriction.OnePerPower),
                prompt = "Choose any number of creatures with different powers to strengthen"
            )
            val boost = storeNumber(DynamicAmounts.sourcePower()).amount
            run(Effects.ForEachInCollection(
                creatures,
                Effects.ModifyStats(boost, boost, EffectTarget.IterationEntity) then
                    Effects.GrantKeyword(Keyword.VIGILANCE, EffectTarget.IterationEntity)
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Justyna Dura"
        flavorText = "\"We fight together! In Sigarda's name, ready your weapons!\""
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98adcc86-debd-4aa8-86e5-c51ec08dab5a.jpg?1783925373"
        ruling("2021-09-24", "A set of creatures has different powers if every creature's power is a different value. For example, a 1/1 creature, a 2/1 creature, and a 3/1 creature all have different powers.")
        ruling("2021-09-24", "No creatures are targeted by Sigardian Zealot's ability. The set of creatures is chosen as the ability resolves. You may choose a single creature as a valid set. If you do, that creature will get +X/+X and gain vigilance until end of turn.")
    }
}
