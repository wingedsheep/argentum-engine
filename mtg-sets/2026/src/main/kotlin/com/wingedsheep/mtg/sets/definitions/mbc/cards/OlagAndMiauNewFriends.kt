package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OlagAndMiauNewFriends = card("Olag and Miau, New Friends") {
    manaCost = "{W}{B}{G}"
    colorIdentity = "WBG"
    typeLine = "Legendary Creature — Zombie Cat"
    power = 3
    toughness = 3
    oracleText = "Whenever another Zombie you control enters, put a +1/+1 counter on target Cat you control.\n" +
        "Whenever another Cat you control enters, put a +1/+1 counter on target Zombie you control.\n" +
        "At the beginning of your end step, each opponent loses life equal to the number of tapped Cats " +
        "and/or Zombies you control."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.youControl().withSubtype("Zombie")).enters()
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl().withSubtype("Cat")))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.youControl().withSubtype("Cat")).enters()
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl().withSubtype("Zombie")))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.LoseLife(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.tapped().withAnySubtype("Cat", "Zombie")).count(), EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Steve Argyle"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d77ee4fa-1e10-4668-8666-86d37471a1b6.jpg?1796744317"
    }
}
