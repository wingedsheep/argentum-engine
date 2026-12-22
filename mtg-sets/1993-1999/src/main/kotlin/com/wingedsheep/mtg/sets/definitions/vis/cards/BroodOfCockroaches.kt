package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BroodOfCockroaches = card("Brood of Cockroaches") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Insect"
    power = 1
    toughness = 1
    oracleText = "When this creature is put into your graveyard from the battlefield, at the beginning of the next " +
        "end step, you lose 1 life and return this card to your hand."

    triggeredAbility {
        trigger = Triggers.self.matching(GameObjectFilter.Any.ownedByYou()).dies()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.LoseLife(1, EffectTarget.Controller) then
                Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "Geofrey Darrow & I. Rabarot"
        flavorText = "\"It's like waking on a bed of a thousand olives during an earthquake of subtle force.\"\n—Afari, *Tales*"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30b6150e-7d0c-4361-b99b-79de96dfc53a.jpg?1783946996"
        ruling("2004-10-04", "The loss of life is not optional.")
        ruling("2004-10-04", "The life loss and the return to hand both happen at the beginning of the end step as a single effect. It is not two separate effects.")
    }
}
