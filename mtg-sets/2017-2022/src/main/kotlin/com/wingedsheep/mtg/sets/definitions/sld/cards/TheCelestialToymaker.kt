package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheCelestialToymaker = card("The Celestial Toymaker") {
    manaCost = "{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Rogue Artificer"
    power = 2
    toughness = 4
    oracleText = "Whenever The Celestial Toymaker attacks, look at the top three cards of your library. Exile any number of them in a face-down pile and the rest in a face-up pile. Defending player chooses one of those piles. Put that pile into your hand.\n" +
        "At the beginning of each end step, each opponent loses 2 life for each spell or ability that caused one or more players to guess or to group cards or permanents into a pile this turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val seen = gather(CardSource.TopOfLibrary(3))
            val (hidden, open) = chooseAnyNumberSplit(
                seen, selectedLabel = "Face-down pile", remainderLabel = "Face-up pile",
                prompt = "Choose cards to exile face down. The others will be exiled face up.",
                alwaysPrompt = true
            )
            exile(hidden, faceDown = FaceDownMode.HIDDEN)
            exile(open)
            val (taken, _) = choosePile(
                open, hidden, pileALabel = "Face-up pile", pileBLabel = "Face-down pile",
                chooser = Chooser.DefendingPlayer, prompt = "Choose which pile goes into the attacking player's hand"
            )
            toHand(taken)
        }
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.LoseLife(DynamicAmounts.guessesOrPilesThisTurn() * 2, EffectTarget.Controller)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1582"
        artist = "Jake Murray"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55c9e915-9cee-45c3-96aa-9dfd5a600d0a.jpg?1783913387"
    }
}
