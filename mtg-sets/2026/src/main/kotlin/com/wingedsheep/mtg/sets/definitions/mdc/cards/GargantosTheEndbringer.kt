package com.wingedsheep.mtg.sets.definitions.mdc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GargantosTheEndbringer = card("Gargantos, the Endbringer") {
    manaCost = "{2}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Elder God Horror"
    power = 0
    toughness = 0
    oracleText = "Deathtouch\n" +
        "Gargantos enters with three +1/+1 counters on him.\n" +
        "At the beginning of your upkeep, double the number of +1/+1 counters on Gargantos.\n" +
        "Whenever Gargantos deals combat damage to an opponent, he deals that much damage to each other " +
        "opponent."

    keywords(Keyword.DEATHTOUCH)
    replacementEffect(EntersWithCounters(count = 3, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.DoubleCounters(CounterType.PLUS_ONE_PLUS_ONE, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.Opponent)
        // ForEachPlayer binds "you" to the current opponent. Skip the one hit in combat.
        effect = Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.If(
                Conditions.Not(Conditions.TriggeringPlayerIs(Player.You)),
                Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "399"
        artist = "Javier Charro"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60b48730-3590-4c8c-b0e8-6007bb36d6b6.jpg?1791578335"
    }
}
