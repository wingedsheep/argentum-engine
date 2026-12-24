package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val SilverSurferCosmicVoyager = card("Silver Surfer, Cosmic Voyager") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Alien Hero"
    power = 5
    toughness = 5
    oracleText = "Flash\n" +
        "Flying\n" +
        "When Silver Surfer enters, exile any number of other target permanents you control. Return those " +
        "cards to the battlefield under their owner's control at the beginning of the next end step. If a " +
        "land enters this way, it enters tapped."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(TargetFilter.Permanent.youControl().other(), unlimited = true)
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            val exiled = moveTracked(chosen, CardDestination.ToZone(Zone.EXILE))
            run(Effects.CreateDelayedTrigger(
                step = Step.END, timing = DelayedTriggerTiming.NEXT_END_STEP,
                expiry = DelayedTriggerExpiry.Never, fireOnce = true, carry = listOf(exiled),
                effect = Effects.Pipeline {
                    val (lands, others) = filterSplit(exiled, GameObjectFilter.Land)
                    move(lands, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You, ZonePlacement.Tapped), underOwnersControl = true)
                    move(others, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
                }
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "639"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f200c66-2356-4aec-978b-6bb509a3d885.jpg?1783903067"
    }
}
