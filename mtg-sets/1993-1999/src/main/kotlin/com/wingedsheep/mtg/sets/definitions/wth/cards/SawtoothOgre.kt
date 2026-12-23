package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SawtoothOgre = card("Sawtooth Ogre") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature blocks or becomes blocked by a creature, this creature deals 1 damage to " +
        "that creature at end of combat."

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(GameObjectFilter.Creature)
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.DealDamage(1, EffectTarget.TriggeringEntity)
        )
        description = "Whenever this creature blocks or becomes blocked by a creature, this creature deals 1 damage to that creature at end of combat."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "114"
        artist = "Brom"
        flavorText = "\"You will sharpen your teeth on my enemies' bones,\" Maraxus promised them, and his ogres cheered."
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a237580-f7f6-4d6b-a342-0d11fc0b5a59.jpg?1783946723"
        ruling("2004-10-04", "The damage happens even if this card is not on the battlefield at the end of combat.")
    }
}
