package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MindbenderSpores = card("Mindbender Spores") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Fungus Wall"
    power = 0
    toughness = 1
    oracleText = "Defender (This creature can't attack.)\n" +
        "Flying\n" +
        "Whenever this creature blocks a creature, put four fungus counters on that creature. The creature " +
        "gains \"This creature doesn't untap during your untap step if it has a fungus counter on it\" and " +
        "\"At the beginning of your upkeep, remove a fungus counter from this creature.\""

    keywords(Keyword.DEFENDER, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.blocks(GameObjectFilter.Creature)
        val attacker = EffectTarget.TriggeringEntity
        effect = Effects.AddCounters(CounterType.FUNGUS, 4, attacker) then
            Effects.GrantStaticAbility(
                ability = ConditionalStaticAbility(
                    ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name, GroupFilter.source()),
                    condition = Conditions.SourceHasCounter(CounterType.FUNGUS)
                ),
                target = attacker,
                duration = Duration.Permanent
            ) then
            Effects.GrantTriggeredAbility(
                ability = TriggeredAbility.create(
                    trigger = Triggers.you.beginningOf(Step.UPKEEP),
                    effect = Effects.RemoveCounters(CounterType.FUNGUS, 1, EffectTarget.Self)
                ),
                target = attacker,
                duration = Duration.Permanent
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "229"
        artist = "Ian Miller"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f41066eb-be5e-4a6d-9156-64f5e56c7ab3.jpg?1783947062"
    }
}
