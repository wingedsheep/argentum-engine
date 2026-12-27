package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TwistAllegiance = card("Twist Allegiance") {
    manaCost = "{6}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "You and target opponent each gain control of all creatures the other controls until end of turn. Untap those creatures. Those creatures gain haste until end of turn."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val mine = gather(GameObjectFilter.Creature, player = Player.You)
            val theirs = gather(GameObjectFilter.Creature, player = t.asPlayer)
            val creature = EffectTarget.IterationEntity
            run(Effects.ForEachInCollection(mine, Effects.GiveControl(creature, t, Duration.EndOfTurn)))
            run(Effects.ForEachInCollection(theirs, Effects.GainControl(creature, Duration.EndOfTurn)))
            val ready = Effects.Untap(creature) then Effects.GrantKeyword(Keyword.HASTE, creature)
            run(Effects.ForEachInCollection(mine, ready))
            run(Effects.ForEachInCollection(theirs, ready))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "120"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24b6607c-0c34-4ffc-b1b7-154417492766.jpg?1783944187"
    }
}
