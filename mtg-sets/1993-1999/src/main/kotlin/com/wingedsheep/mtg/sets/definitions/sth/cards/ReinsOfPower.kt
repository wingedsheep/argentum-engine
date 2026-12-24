package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ReinsOfPower = card("Reins of Power") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Untap all creatures you control and all creatures target opponent controls. You and that opponent " +
        "each gain control of all creatures the other controls until end of turn. Those creatures gain " +
        "haste until end of turn."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val yours = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Creature))
            val theirs = gather(CardSource.ControlledPermanents(Player.TargetOpponent, GameObjectFilter.Creature))
            run(Effects.TapCollection(yours, tap = false))
            run(Effects.TapCollection(theirs, tap = false))
            run(Effects.ForEachInCollection(yours, Effects.GiveControl(EffectTarget.IterationEntity, t, Duration.EndOfTurn)))
            run(Effects.ForEachInCollection(theirs, Effects.GainControl(EffectTarget.IterationEntity, Duration.EndOfTurn)))
            run(Effects.ForEachInCollection(yours, Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity)))
            run(Effects.ForEachInCollection(theirs, Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Colin MacNeil"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21a9242f-0516-4dae-8cbc-1f7f78931782.jpg?1783946566"
        ruling("2004-10-04", "It is perfectly legal for either or both players to have zero creatures. They give control of all their zero creatures as instructed.")
        ruling("2007-05-01", "You only untap creatures controlled by you and the targeted opponent, not all creatures.")
    }
}
