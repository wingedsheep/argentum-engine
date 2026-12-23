package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BarrelingAttack = card("Barreling Attack") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Target creature gains trample until end of turn. When that creature becomes blocked this turn, it " +
        "gets +1/+1 until end of turn for each creature blocking it."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.TRAMPLE, creature) then Effects.CreateDelayedTrigger(
            trigger = Triggers.self.becomesBlocked(),
            watchedTarget = creature,
            effect = Effects.ModifyStats(
                DynamicAmounts.numberOfBlockers(),
                DynamicAmounts.numberOfBlockers(),
                EffectTarget.TriggeringEntity
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "157"
        artist = "Ian Miller"
        flavorText = "\"The trollish game of push-fall inspired this impressive tactic.\"\n—Sidar Jabari"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3a2955e-e714-419e-9e3d-7ae3d7fae041.jpg?1783947082"
        ruling("2012-05-01", "Upon resolution, this gives the targeted creature trample and creates a delayed-triggered ability that will trigger when the creature becomes blocked. The creature will get +1/+1 for each creature blocking it as that ability resolves. This means that if Barreling Attack is cast after blockers are declared, the targeted creature will gain trample but won’t be able to get +1/+1 because it’s too late for the ability to trigger (unless there is another combat phase in the turn).")
        ruling("2004-10-04", "Both the +1/+1 and trample last only until end of turn.")
    }
}
