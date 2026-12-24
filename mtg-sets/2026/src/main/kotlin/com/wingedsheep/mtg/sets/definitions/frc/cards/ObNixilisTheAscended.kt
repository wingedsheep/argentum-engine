package com.wingedsheep.mtg.sets.definitions.frc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ObNixilisTheAscended = card("Ob Nixilis, the Ascended") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Angel"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "When Ob Nixilis enters, destroy all tapped creatures your opponents control. You gain 1 life for " +
        "each creature destroyed this way.\n" +
        "At the beginning of each end step, if you gained life this turn, create a 4/4 white Angel " +
        "creature token with flying."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val destroyed = runStoringCollection {
                Effects.DestroyAll(GameObjectFilter.Creature.opponentControls().tapped(), storeDestroyedAs = it)
            }
            run(Effects.GainLife(destroyed.count))
        }
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.YouGainedLifeThisTurn
        effect = Effects.CreateToken(
            power = 4, toughness = 4, count = 1,
            creatureTypes = setOf("Angel"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/1/1/1159d02c-0291-42de-91e6-e9a49d5ed968.jpg?1789737317"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Caroline Gariba"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a022d35a-9d24-4818-9ff3-a522cfcb178e.jpg?1789644205"
        ruling("2026-08-21", "The last ability of Ob Nixilis will trigger if you gained any amount of life this turn, even if you also lost life during the same turn. For example, if you gained 2 life this turn but also lost 4 life, you will still create an Angel token.")
    }
}
