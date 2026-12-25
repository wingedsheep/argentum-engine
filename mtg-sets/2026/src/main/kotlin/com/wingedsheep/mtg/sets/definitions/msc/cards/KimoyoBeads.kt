package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KimoyoBeads = card("Kimoyo Beads") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your end step, choose one that hasn't been chosen —\n" +
        "• AV Bead — Draw a card.\n" +
        "• Communication Bead — Create two 1/1 white Soldier creature tokens.\n" +
        "• Prime Bead — You gain 3 life. Exile this artifact, then return it to the battlefield under its " +
        "owner's control."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = ModalEffect.chooseOneNotYetChosen(
            Mode.noTarget(Effects.DrawCards(1), "AV Bead — Draw a card"),
            Mode.noTarget(Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Soldier"),
            colors = setOf(Color.WHITE),
                imageUri = "https://cards.scryfall.io/normal/front/7/0/70205fb6-7722-4974-a8c6-8909dbb1c96d.jpg?1783902798"
            ), "Communication Bead — Create two 1/1 white Soldier creature tokens"),
            Mode.noTarget(Effects.GainLife(3) then Effects.Exile(EffectTarget.Self) then Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD),
                "Prime Bead — You gain 3 life. Exile this artifact, then return it to the battlefield under its owner's control")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "109"
        artist = "Wero Gallo"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/1138096a-0d7c-461b-af83-3c90f681722d.jpg?1783903258"
    }
}
