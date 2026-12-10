package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cinderhaze Wretch — Shadowmoor #60
 * {4}{B} · Creature — Elemental Shaman · 3/2
 *
 * {T}: Target player discards a card. Activate only during your turn.
 * Put a -1/-1 counter on this creature: Untap this creature.
 *
 * The -1/-1 counter is an activation cost ([Costs.PutCounterOnSelf]), so it lands before the untap
 * resolves — the same shape as Devoted Druid.
 */
val CinderhazeWretch = card("Cinderhaze Wretch") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Elemental Shaman"
    power = 3
    toughness = 2
    oracleText = "{T}: Target player discards a card. Activate only during your turn.\n" +
        "Put a -1/-1 counter on this creature: Untap this creature."

    activatedAbility {
        cost = Costs.Tap
        restrictions = listOf(ActivationRestriction.OnlyDuringYourTurn)
        val player = target(Targets.Player)
        effect = Patterns.Hand.discardCards(1, player)
    }

    activatedAbility {
        cost = Costs.PutCounterOnSelf(CounterType.MINUS_ONE_MINUS_ONE)
        effect = Effects.Untap(EffectTarget.Self)
        description = "Put a -1/-1 counter on this creature: Untap this creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "60"
        artist = "Steven Belledin"
        flavorText = "Thick smoke billows and twists to form disturbing faces that cackle and click " +
            "their teeth to the popping embers."
        imageUri = "https://cards.scryfall.io/normal/front/6/4/644319c2-f122-4369-b1f8-56ad7d8ce861.jpg?1783942756"
        ruling(
            "2008-05-01",
            "You put the -1/-1 counter on Cinderhaze Wretch as a cost. That means it happens when you " +
                "activate the ability, not when it resolves. If paying the cost causes the creature to " +
                "have 0 toughness, it's put into the graveyard before you can untap it and before you " +
                "can even pay the cost again."
        )
    }
}
