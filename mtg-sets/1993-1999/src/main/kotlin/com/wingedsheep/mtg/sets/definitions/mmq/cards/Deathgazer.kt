package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Deathgazer = card("Deathgazer") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Lizard"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature blocks or becomes blocked by a nonblack creature, destroy that creature at " +
        "end of combat."

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(GameObjectFilter.Creature.notColor(Color.BLACK))
        effect = Effects.CreateDelayedTrigger(step = Step.END_COMBAT, effect = Effects.Destroy(EffectTarget.TriggeringEntity))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "130"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0fff328-704e-462d-9613-82d05371f544.jpg?1783945953"
    }
}
