package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MirrorOfLifeTrapping = card("Mirror of Life Trapping") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever a creature enters, if it was cast, exile it, then return all other permanent cards " +
        "exiled with this artifact to the battlefield under their owners' control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.cast()).enters()
        effect = Effects.Pipeline {
            val previous = gather(CardSource.FromLinkedExile())
            move(gather(CardSource.Entity(EffectTarget.TriggeringEntity)), CardDestination.ToZone(Zone.EXILE), linkToSource = true)
            move(previous, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true, unlinkFromSource = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "326"
        artist = "Dallas Williams"
        flavorText = "Quenton barely had a second to admire his exquisite handsomeness before reality collapsed around him."
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0937a60-887b-46d0-b573-099626d57bcf.jpg?1783922671"
    }
}
