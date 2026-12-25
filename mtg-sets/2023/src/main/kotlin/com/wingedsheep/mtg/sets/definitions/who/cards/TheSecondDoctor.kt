package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.NoMaximumHandSize
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheSecondDoctor = card("The Second Doctor") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 2
    toughness = 4
    oracleText = "Players have no maximum hand size.\n" +
        "How Civil of You — At the beginning of your end step, each player may draw a card. Each opponent " +
        "who does can't attack you or permanents you control during their next turn."

    staticAbility {
        ability = NoMaximumHandSize(Player.Each)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.May(Effects.DrawCards(1)) then Effects.Pipeline {
            val opponents = collectFrom(Player.EachOpponent) { storePlayer() }
            run(Effects.ForEachInCollection(
                opponents,
                Effects.May(
                    Effects.IfYouDo(
                        Effects.DrawCards(1, EffectTarget.IterationEntity),
                        Effects.GrantStaticAbility(
                            CantAttackYou(GroupFilter.AllCreatures, coversPlaneswalkers = true),
                            EffectTarget.IterationEntity, Duration.DuringAffectedPlayersNextTurn
                        ),
                        successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.DREW_CARD)
                    ),
                    decisionMaker = EffectTarget.IterationEntity
                )
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "156"
        artist = "Bryan Sola"
        flavorText = "\"Well . . . it is a fact, Jamie, that I do tend to get involved.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/6/568c2687-4381-4954-9cab-f669d1fe6306.jpg?1783914623"
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
    }
}
