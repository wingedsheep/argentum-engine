package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HallOfMirrors = card("Hall of Mirrors") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Choose target creature you control. Each other creature you control becomes a copy of that creature until end of turn, except it isn't legendary."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        val creature = target(TargetFilter.Creature.youControl())
        effect = Effects.EachPermanentBecomesCopyOfTarget(
            target = creature, filter = GroupFilter.AllCreaturesYouControl,
            duration = Duration.EndOfTurn, excludeTarget = true,
            exceptions = CopyExceptions(removedSupertypes = setOf(Supertype.LEGENDARY))
        )
    }

    metadata {
        attractionFaces = mapOf(
            "216a" to AttractionFace(setOf(2, 6), "https://cards.scryfall.io/normal/front/8/2/825c887a-9879-4f62-8058-ece831d6fb65.jpg?1783920500"),
            "216b" to AttractionFace(setOf(4, 6), "https://cards.scryfall.io/normal/front/b/c/bc1ce311-3a27-432b-8d77-1548c50afa52.jpg?1783920500"),
        )
        rarity = Rarity.RARE
        collectorNumber = "216a"
        artist = "Vincent Christiaens"
        flavorText = "For a smaller fee, you can pop in quickly to try on a pair of jeans."
        imageUri = "https://cards.scryfall.io/normal/front/8/2/825c887a-9879-4f62-8058-ece831d6fb65.jpg?1783920500"
        ruling("2022-10-07", "Hall of Mirrors copies the printed values of the target creature. It won’t copy any counters or stickers on that creature or any effects that have changed its power, toughness, types, color, and so on, and a creature becoming a copy doesn’t remove any such counters or effects that are already applying to it. Notably, Hall of Mirrors won’t copy any type-changing effects that are currently making the target a creature. For example, if you choose a land that’s become a creature, all your other creatures will become noncreature lands until end of turn.")
        ruling("2022-10-07", "Hall of Mirrors affects only creatures you control at the time its ability resolves. Creatures that come under your control later in the turn won’t be copies of the chosen creature.")
        ruling("2022-10-07", "If the chosen creature is copying something else, other creatures you control become copies of whatever the chosen creature is copying.")
        ruling("2022-10-07", "If the target creature is a token, other creatures you control will copy the original characteristics of that token as stated by the effect that created the token. Any of those creatures that aren’t tokens won’t become tokens in this case. Similarly, if the target creature is a nontoken creature, creature tokens you control won’t stop being tokens.")
    }
}
