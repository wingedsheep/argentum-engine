package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FerrisWheel = card("Ferris Wheel") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Choose target creature that hasn't been phased out with this Attraction. That creature phases out until you roll a 3 or less while rolling to visit your Attractions."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.PhaseOut(target(TargetFilter.Creature.notPhasedOutBySource()), untilVisitRollAtMost = 3)
    }

    metadata {
        attractionFaces = mapOf(
            "210" to AttractionFace(setOf(4, 5, 6), "https://cards.scryfall.io/normal/front/9/1/91562ab3-1153-48d9-9f8e-4c79155548f2.jpg?1783920508"),
        )
        rarity = Rarity.RARE
        collectorNumber = "210"
        artist = "Kirsten Zirngibl"
        flavorText = "After a certain point, it becomes more of a prison than a ride."
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91562ab3-1153-48d9-9f8e-4c79155548f2.jpg?1783920508"
        ruling("2022-10-07", "Permanents usually phase back in during their controller’s untap step, immediately before that player untaps their permanents. But Ferris Wheel isn’t so forgiving. The phased-out creatures will stay phased out until a player rolls a 3 or less. If a permanent had counters or stickers on it when it phased out, it will have them when it phases back in.")
        ruling("2022-10-07", "Similarly, if a creature rides the Ferris Wheel, leaves the battlefield, and then returns to the battlefield, it will be a new object with no memory of being phased out by the Ferris Wheel. It is again a legal target.")
        ruling("2022-10-07", "Phased-out permanents are treated as though they don’t exist. They can’t be the targets of spells or abilities, their static abilities have no effect on the game, their triggered abilities can’t trigger, they can’t attack or block, and so on.")
        ruling("2022-10-07", "An attacking or blocking creature that phases out is removed from combat.")
        ruling("2022-10-07", "As a permanent is phased out, Auras and Equipment attached to it also phase out at the same time. Those Auras and Equipment will phase in at the same time that creature does, and they’ll phase in still attached to that permanent.")
        ruling("2022-10-07", "If you visit Ferris Wheel and there are no legal targets to choose, the ability is removed from the stack and has no effect. However, if there’s at least one legal target, you must choose one, even if it’s a creature you don’t want to phase out.")
        ruling("2022-10-07", "Any continuous effects with a “for as long as” duration ignore phased-out objects. If ignoring those objects causes the effect’s conditions to no longer be met, the duration will expire.")
        ruling("2022-10-07", "Phasing out doesn’t cause any “leaves the battlefield” abilities to trigger. Similarly, phasing in won’t cause any “enters the battlefield” abilities to trigger.")
        ruling("2022-10-07", "Choices made for permanents as they entered the battlefield are remembered when they phase in.")
        ruling("2022-10-07", "Each Ferris Wheel that comes under your control is a new, exciting experience. Its ability can target creatures that have been phased out in the past by other Ferris Wheels.")
    }
}
