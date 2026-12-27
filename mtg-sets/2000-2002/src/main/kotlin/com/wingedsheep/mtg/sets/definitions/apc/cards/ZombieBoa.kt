package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ZombieBoa = card("Zombie Boa") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Snake"
    power = 3
    toughness = 3
    oracleText = "{1}{B}: Choose a color. Whenever this creature becomes blocked by a creature of that color this " +
        "turn, destroy that creature. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Mana("{1}{B}")
        effect = Effects.ChooseColorThen(
            Effects.CreateDelayedTrigger(
                trigger = Triggers.self.becomesBlocked(by = GameObjectFilter.Creature.withChosenColor()),
                watchedTarget = EffectTarget.Self,
                effect = Effects.Destroy(EffectTarget.TriggeringEntity)
            )
        )
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "54"
        artist = "Greg Staples"
        flavorText = "It doesn't need to feed, but still it hungers."
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1fb8c277-3154-47c9-835f-327cac297a5e.jpg?1783945346"
    }
}
