package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetChooser

val PowerPack = card("Power Pack") {
    manaCost = "{1}{R}{G}{W}{U}"
    colorIdentity = "WURG"
    typeLine = "Legendary Creature — Human Hero"
    power = 4
    toughness = 4
    oracleText = "Flying, vigilance, trample, haste\n" +
        "Whenever Power Pack deals combat damage to a player, exile target instant or sorcery card from " +
        "your graveyard chosen at random. At the beginning of your next upkeep, you may cast that card " +
        "without paying its mana cost. If that spell would be put into your graveyard, exile it instead."

    keywords(Keyword.FLYING, Keyword.VIGILANCE, Keyword.TRAMPLE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        target(TargetFilter.InstantOrSorceryInYourGraveyard, chooser = TargetChooser.Random)
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            val exiled = moveTracked(chosen, CardDestination.ToZone(Zone.EXILE))
            run(Effects.CreateDelayedTrigger(
                step = Step.UPKEEP, timing = DelayedTriggerTiming.NEXT_TURN,
                fireOnPlayer = EffectTarget.PlayerRef(Player.You), fireOnce = true,
                expiry = DelayedTriggerExpiry.Never, carry = listOf(exiled),
                effect = Effects.May(Effects.CastFromCollectionWithoutPayingCost(
                    exiled, insteadOfGraveyard = AfterResolveDestination.EXILE
                ))
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90"
        artist = "Billy Christian"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04f8aa71-f27b-48b3-9146-b9e785555428.jpg?1783903266"
    }
}
