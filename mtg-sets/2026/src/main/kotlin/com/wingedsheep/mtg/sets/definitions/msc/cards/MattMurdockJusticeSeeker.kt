package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MattMurdockJusticeSeeker = card("Matt Murdock, Justice Seeker") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Advisor Hero"
    power = 2
    toughness = 2
    oracleText = "At the beginning of combat on your turn, you may pay {1}. When you do, put a +1/+1 counter on " +
        "target creature you control.\n" +
        "Each creature you control with a counter on it has ward {1}. (Whenever it becomes the target of a " +
        "spell or ability an opponent controls, counter it unless that player pays {1}.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.ReflexiveTrigger(
            action = Effects.PayMana("{1}"),
            optional = true,
        ) {
            val t = target(TargetFilter.CreatureYouControl)
            effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
        }
    }

    staticAbility {
        ability = GrantWard(WardCost.Mana("{1}"), GroupFilter(GameObjectFilter.Creature.youControl().withAnyCounter()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "602"
        artist = "Gintas Galvanauskas"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab8e5c5d-e6a0-4666-930a-0a1f475d3c2e.jpg?1783903080"
    }
}
