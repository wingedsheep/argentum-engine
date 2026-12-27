package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RavingOniSlave = card("Raving Oni-Slave") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Ogre Warrior"
    power = 3
    toughness = 3
    oracleText = "When this creature enters or leaves the battlefield, you lose 3 life if you don't control a Demon."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.If(
            Conditions.Not(Conditions.ControlPermanentOfType(Subtype("Demon"))),
            Effects.LoseLife(3, EffectTarget.Controller)
        )
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.If(
            Conditions.Not(Conditions.ControlPermanentOfType(Subtype("Demon"))),
            Effects.LoseLife(3, EffectTarget.Controller)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "86"
        artist = "Eric Polak"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4d16271-9302-463b-938d-01dad0c3ce29.jpg?1783944150"
    }
}
