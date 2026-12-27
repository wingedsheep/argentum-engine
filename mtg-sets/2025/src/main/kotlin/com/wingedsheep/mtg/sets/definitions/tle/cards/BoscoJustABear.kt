package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BoscoJustABear = card("Bosco, Just a Bear") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Bear"
    power = 4
    toughness = 4
    oracleText = "When Bosco enters, create a Food token for each legendary creature you control. (It's an artifact " +
        "with \"{2}, {T}, Sacrifice this token: You gain 3 life.\")\n" +
        "{2}{G}, Sacrifice a Food: Put two +1/+1 counters on Bosco. He gains trample until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateFood(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.legendary()).count())
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{G}"), Costs.Sacrifice(GameObjectFilter.Artifact.withSubtype("Food")))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "132"
        artist = "Airi Yoshihisa"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/dfb85545-22d0-4265-94e2-8805d2ccf0f8.jpg?1783904817"
        ruling("2025-10-02", "Bosco will count himself as a legendary creature for his first ability. He's a bit of a legend around Ba Sing Se!")
        ruling("2025-10-02", "Some spells and abilities that create Food tokens may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't create any Food tokens.")
        ruling("2025-10-02", "Whatever you do, don't eat the delicious cards.")
        ruling("2025-10-02", "If an effect refers to a Food, it means any Food artifact, not just a Food artifact token. For example, you can sacrifice Tough Cookie (an Artifact Creature — Food Golem) to activate Bosco, Just a Bear's ability (an ability with \"Sacrifice a Food\" in its cost). You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Bosco, Just a Bear's ability.")
        ruling("2025-10-02", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
    }
}
