package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FangOfThePack = card("Fang of the Pack") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wolf"
    power = 5
    toughness = 3
    oracleText = "Melee (Whenever this creature attacks, it gets +1/+1 until end of turn for each opponent you attacked this combat.)\n" +
        "At the beginning of combat on your turn, another target creature you control gains melee until end of turn. (If a creature has multiple instances of melee, each triggers separately.)"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val x = DynamicAmounts.opponentsAttackedThisCombat()
        effect = Effects.ModifyStats(x, x, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter.CreatureYouControl.other())
        val x = DynamicAmounts.opponentsAttackedThisCombat()
        effect = Effects.GrantTriggeredAbility(
            TriggeredAbility.create(
                trigger = Triggers.self.attacks(),
                effect = Effects.ModifyStats(x, x, EffectTarget.Self)
            ), t
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "65"
        artist = "Izzy"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27bcf935-6e35-41bc-b1eb-6ec92b1647d5.jpg?1783937344"
        ruling("2016-08-23", "Creatures that enter the battlefield attacking were never declared as attackers, so they won’t count toward melee’s effect. Similarly, if a creature with melee enters the battlefield attacking, melee won’t trigger.")
        ruling("2016-08-23", "Melee will trigger if the creature with melee attacks a planeswalker. However, the effect counts only opponents (and not planeswalkers) that you attacked with a creature when determining the bonus.")
        ruling("2016-08-23", "You determine the size of the bonus as the melee ability resolves. Count each opponent that you attacked with one or more creatures. It doesn’t matter if the attacking creatures are still attacking or even if they are still on the battlefield. It also doesn’t matter if the opponent you attacked is still in the game.")
        ruling("2016-08-23", "It doesn’t matter how many creatures you attacked a player with, only that you attacked a player with at least one creature. For example, if you attack one player with Wings of the Guard and another player with five creatures, Wings of the Guard will get +2/+2 until end of turn.")
    }
}
