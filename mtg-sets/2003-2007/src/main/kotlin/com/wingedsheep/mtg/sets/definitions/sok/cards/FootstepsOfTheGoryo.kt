package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FootstepsOfTheGoryo = card("Footsteps of the Goryo") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery — Arcane"
    oracleText = "Return target creature card from your graveyard to the battlefield. Sacrifice that creature at the beginning of the next end step."

    spell {
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.PutOntoBattlefieldFromGraveyard(t) then
            Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.SacrificeTarget(t))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "68"
        artist = "Chippy"
        flavorText = "In the case of violent deaths, kami offered a chance for revenge if the deceased offered up its corpse as a host to the invading kami."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca7bedbe-8b87-402f-9a0c-83e46ae10279.jpg?1783944155"
    }
}
