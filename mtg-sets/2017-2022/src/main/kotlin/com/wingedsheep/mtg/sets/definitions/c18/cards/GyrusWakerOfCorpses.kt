package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GyrusWakerOfCorpses = card("Gyrus, Waker of Corpses") {
    manaCost = "{X}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Hydra"
    power = 0
    toughness = 0
    oracleText = "Gyrus enters with a number of +1/+1 counters on it equal to the amount of mana spent to cast it.\n" +
        "Whenever Gyrus attacks, you may exile target creature card with lesser power from your graveyard. " +
        "If you do, create a token that's a copy of that card and that's tapped and attacking. Exile the " +
        "token at end of combat."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.totalManaSpent()))

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.CreatureInYourGraveyard.powerLessThanEntity(EffectTarget.Self))
        effect = Effects.May(Effects.Pipeline {
            val exiled = moveTracked(gather(CardSource.Entity(t)), CardDestination.ToZone(Zone.EXILE))
            ifNotEmpty(exiled) {
                run(Effects.CreateTokenCopyOfTarget(
                    exiled.asTarget,
                    tapped = true, attacking = true,
                    attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
                    exileAtStep = Step.END_COMBAT,
                ))
            }
        })
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "41"
        artist = "Slawomir Maniak"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91585912-038d-4d26-b552-0e7c48ba1e4f.jpg?1783934330"
        ruling("2018-07-13", "Any enters-the-battlefield abilities of the copied creature card will trigger when the token enters the battlefield. Any \"as [this creature card] enters the battlefield\" or \"[this creature card] enters the battlefield with\" abilities of the chosen creature card will also work.")
        ruling("2018-07-13", "Although the token is attacking, it was never declared as an attacking creature (for the purposes of abilities that trigger whenever a creature attacks, for example).")
        ruling("2018-07-13", "If the copied creature card has {X} in its mana cost, X is considered to be 0.")
        ruling("2018-07-13", "The amount of mana you spent to cast Gyrus is usually equal to its mana value, normally 3 plus the value chosen for X. However, you also include any additional costs you pay, including the commander tax.")
        ruling("2018-07-13", "Gyrus's token copies exactly what was printed on the original creature card and nothing else. It doesn't copy any effects that modified it before it was put into your graveyard.")
        ruling("2018-07-13", "You choose which player or planeswalker the token is attacking. It doesn't have to be attacking the same player or planeswalker that Gyrus is attacking.")
        ruling("2018-07-13", "If another creature enters the battlefield as a copy of Gyrus, consider how much mana was spent to cast that creature to determine how many +1/+1 counters it enters with.")
        ruling("2018-07-13", "If Gyrus enters the battlefield without being cast, then no mana was spent to cast it. It enters the battlefield without any +1/+1 counters. If no other effects are increasing its toughness at that time, it will be put into its owner's graveyard as a state-based action.")
    }
}
