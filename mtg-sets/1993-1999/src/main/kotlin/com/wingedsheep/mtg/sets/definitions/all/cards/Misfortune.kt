package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Misfortune = card("Misfortune") {
    manaCost = "{1}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Sorcery"
    oracleText = "An opponent chooses one —\n" +
        "• You put a +1/+1 counter on each creature you control and gain 4 life.\n" +
        "• You put a -1/-1 counter on each creature that player controls and Misfortune deals 4 damage to " +
        "that player."

    spell {
        val opponent = EffectTarget.PlayerRef(Player.ChosenOpponent)
        effect = Effects.Modal(
            modeChooser = Player.ChosenOpponent,
            modes = listOf(
                Mode(
                    effect = Effects.Pipeline {
                        val team = gather(GroupFilter.AllCreaturesYouControl)
                        run(Effects.AddCountersToCollection(team, CounterType.PLUS_ONE_PLUS_ONE))
                        run(Effects.GainLife(4))
                    },
                    description = "The caster puts a +1/+1 counter on each creature they control and gains 4 life",
                ),
                Mode(
                    effect = Effects.Pipeline {
                        val team = gather(GroupFilter.AllCreatures, player = Player.ChosenOpponent)
                        run(Effects.AddCountersToCollection(team, CounterType.MINUS_ONE_MINUS_ONE))
                        run(Effects.DealDamage(4, opponent))
                    },
                    description = "The caster puts a -1/-1 counter on each creature you control and Misfortune deals 4 damage to you",
                ),
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "113"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b14cc32a-eb4f-4690-aceb-160780743ebe.jpg?1783947165"
    }
}
