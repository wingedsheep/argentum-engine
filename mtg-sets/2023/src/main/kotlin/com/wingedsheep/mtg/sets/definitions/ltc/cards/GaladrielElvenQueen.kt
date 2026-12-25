package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GaladrielElvenQueen = card("Galadriel, Elven-Queen") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Elf Noble"
    power = 4
    toughness = 5
    oracleText = "Will of the council — At the beginning of combat on your turn, if another Elf entered the " +
        "battlefield under your control this turn, starting with you, each player votes for dominion or " +
        "guidance. If dominion gets more votes, the Ring tempts you, then you put a +1/+1 counter on your " +
        "Ring-bearer. If guidance gets more votes or the vote is tied, draw a card."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.subtypeEnteredUnderControlThisTurn(Subtype.ELF, excludeSource = true),
            ComparisonOperator.GTE, 1
        )
        effect = Effects.Pipeline {
            val (dominion, guidance) = vote("dominion", "guidance")
            run(Effects.If(
                Conditions.CompareAmounts(dominion.amount, ComparisonOperator.GT, guidance.amount),
                Effects.TheRingTemptsYou() then Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.RingBearer()),
                Effects.DrawCards(1)
            ))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Axel Sauerwald"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8fa46d54-563d-4b5c-9c69-5ab37dd529b3.jpg?1783916039"
        ruling("2023-06-16", "Each player can have only one emblem named The Ring and only one Ring-bearer at a time.")
        ruling("2023-06-16", "If the creature you choose as your Ring-bearer was already your Ring-bearer, that still counts as choosing that creature as your Ring-bearer for the purpose of abilities that trigger \"whenever you choose a creature as your Ring-bearer\" or abilities that care about which creature was chosen as your Ring-bearer.")
        ruling("2023-06-16", "The Ring gains its abilities in order from top to bottom. Once it gains an ability, it has that ability for the rest of the game.")
        ruling("2023-06-16", "The phrase \"the vote is tied\" refers only to when there is more than one choice that received the most votes. For example, if a 5-player vote from among three different choices ends 3 votes to 1 vote to 1 vote, the vote isn't tied.")
        ruling("2023-06-16", "Each time the Ring tempts you, you must choose a creature if you control one.")
        ruling("2023-06-16", "Some spells and abilities that cause the Ring to tempt you may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. The Ring won't tempt you.")
        ruling("2023-06-16", "In the case of non-secret voting, votes are cast in turn order, and each player will know the votes of players who voted beforehand.")
        ruling("2023-06-16", "If another Elf hasn't entered the battlefield under your control this turn as your beginning of combat step starts, Galadriel, Elven-Queen's ability won't trigger. No one will vote, and none of the other effects will happen. Putting another Elf onto the battlefield during the beginning of combat step won't cause the ability to trigger.")
        ruling("2023-06-16", "As the Ring tempts you, you get an emblem named The Ring if you don't have one. Then your emblem gains its next ability and you choose a creature you control to become (or remain) your Ring-bearer.")
        ruling("2023-06-16", "Abilities that trigger \"whenever players finish voting\" trigger once all players have voted or once all secret votes are revealed, but they won't go on the stack until the current spell or ability finishes resolving.")
        ruling("2023-06-16", "The Ring can tempt you even if you don't control a creature. In this case, abilities that trigger \"whenever the Ring tempts you\" will still trigger.")
        ruling("2023-06-16", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2023-06-16", "Each player must vote for one of the available options. They can't abstain.")
    }
}
