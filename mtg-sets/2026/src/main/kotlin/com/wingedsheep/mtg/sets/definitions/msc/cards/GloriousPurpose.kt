package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GloriousPurpose = card("Glorious Purpose") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Plan"
    oracleText = "Whenever a creature you control connives, put a +1/+1 counter on that creature and a plan counter " +
        "on this enchantment.\n" +
        "When the sixth plan counter is put on this enchantment, sacrifice it. If you do, exile the top " +
        "four cards of your library. You may cast any number of spells from among them without paying " +
        "their mana costs. Put the rest into your hand."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).connives()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity) then Effects.AddCounters(CounterType.PLAN, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.getsCounters(CounterType.PLAN, nth = 6)
        effect = Effects.IfYouDo(
            action = Effects.SacrificeTarget(EffectTarget.Self),
            successCriterion = SuccessCriterion.PermanentsSacrificed,
            then = Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(4))
                exile(top)
                val cast = castSpellsForFreeTracked(top)
                toHand(exclude(top, cast))
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Fariba Khamseh"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d78f2105-030f-4951-aa02-0d4db3d34f59.jpg?1783903293"
    }
}
