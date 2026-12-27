package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val DonatellosScienceLesson = card("Donatello's Science Lesson") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Tap up to two target creatures. Up to two target players each draw a card."

    spell {
        val creatures = targets(TargetFilter.Creature, count = 2, optional = true)
        target(TargetPlayer(count = 2, optional = true))
        effect = Effects.ForEachTargetOf(creatures, Effects.Tap(EffectTarget.IterationEntity)) then
            Effects.ForEachPlayer(Player.EachTargetedPlayer, Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "110"
        artist = "Anthony Devine"
        flavorText = "Now it is the shell who does the shocking."
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d7f0365f-ec72-4472-9506-6cc3e490b2e2.jpg?1783904139"
    }
}
