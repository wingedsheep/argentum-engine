package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Foxfire = card("Foxfire") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Untap target attacking creature. Prevent all combat damage that would be dealt to and dealt by " +
        "that creature this turn.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val attacker = target(TargetFilter.AttackingCreature)
        effect = Effects.Untap(attacker) then Effects.PreventCombatDamageToAndBy(attacker) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "238"
        artist = "Margaret Organ-Kean"
        flavorText = "\"Only the foolish fear Foxfire.\"\n—Kolbjörn, Elder Druid of the Juniper Order"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88db9685-6a2f-4548-b6c4-669918d653b4.jpg?1783947478"
    }
}
