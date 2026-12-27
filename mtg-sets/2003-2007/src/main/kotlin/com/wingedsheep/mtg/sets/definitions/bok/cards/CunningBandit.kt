package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

private val CunningBanditUpright = card("Cunning Bandit") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Warrior"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast a Spirit or Arcane spell, you may put a ki counter on this creature.\n" +
        "At the beginning of the end step, if there are two or more ki counters on this creature, you may flip it."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Effects.May(Effects.AddCounters(CounterType.KI, 1, EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.SourceCounterCountAtLeast(CounterType.KI, 2)
        effect = Effects.May(Effects.Flip())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "99"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1fe2b76f-ddb7-49d5-933b-ccb06be5d46f.jpg?1783944191"
    }
}

private val AzamukiTreacheryIncarnate = card("Azamuki, Treachery Incarnate") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Spirit"
    power = 5
    toughness = 2
    oracleText = "Remove a ki counter from Azamuki: Gain control of target creature until end of turn."

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.KI)
        val t = target(TargetFilter.Creature)
        effect = Effects.GainControl(t, Duration.EndOfTurn)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "99"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1fe2b76f-ddb7-49d5-933b-ccb06be5d46f.jpg?1783944191"
    }
}

val CunningBandit: CardDefinition = CardDefinition.flipCard(
    unflipped = CunningBanditUpright,
    flipped = AzamukiTreacheryIncarnate
)
