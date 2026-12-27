package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Fumble = card("Fumble") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return target creature to its owner's hand. Gain control of all Auras and Equipment that were attached to it, then attach them to another creature."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val attachments = gather(CardSource.AttachedTo(
                host = creature,
                filter = GameObjectFilter.Permanent.withAnySubtype("Aura", "Equipment")
            ))
            run(Effects.ReturnToHand(creature))
            run(Effects.ForEachInCollection(attachments, Effects.GainControl(EffectTarget.IterationEntity)))
            run(Effects.AttachAllToChosenHost(attachments))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Gabor Szikszai"
        flavorText = "A moment of distraction, a lifetime of regret."
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64019dd4-b00b-4521-a869-e302f23167da.jpg?1783934867"
        ruling("2018-06-08", "The Auras and Equipment must be attached to a creature if possible, even if the only creature they can all be attached to is an opponent’s creature.")
        ruling("2018-06-08", "Fumble doesn’t target the creature that it attaches Auras and Equipment to. You can attach Auras and Equipment to creatures you can’t target, such as an opponent’s creature with hexproof.")
        ruling("2018-06-08", "The Auras and Equipment that you gain control of must all be attached to one creature that they can all legally be attached to. If they can’t all legally be attached to one creature, they all remain on the battlefield unattached (and Auras among them will be put into their owners’ graveyards).")
    }
}
