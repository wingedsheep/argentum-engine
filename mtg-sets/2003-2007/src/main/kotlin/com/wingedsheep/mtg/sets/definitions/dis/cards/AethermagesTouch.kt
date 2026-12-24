package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AethermagesTouch = card("Aethermage's Touch") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Instant"
    oracleText = "Reveal the top four cards of your library. You may put a creature card from among them onto the " +
        "battlefield. It gains \"At the beginning of your end step, return this creature to its owner's " +
        "hand.\" Then put the rest of the cards revealed this way on the bottom of your library in any order."

    spell {
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(4), revealed = true)
            val split = chooseUpToSplit(1, from = revealed, filter = GameObjectFilter.Creature)
            val entered = moveTracked(split.selected, CardDestination.ToZone(Zone.BATTLEFIELD))
            run(Effects.ForEachInCollection(entered, Effects.GrantTriggeredAbility(
                ability = TriggeredAbility.create(
                    trigger = Triggers.you.beginningOf(Step.END),
                    effect = Effects.ReturnToHand(EffectTarget.Self)
                ),
                target = EffectTarget.IterationEntity,
                duration = Duration.Permanent
            )))
            move(
                split.remainder,
                CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
                order = CardOrder.ControllerChooses
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5debdea2-538f-405b-87b0-3789dba95e8e.jpg?1783943406"
        ruling("2017-03-14", "If the creature that you put onto the battlefield leaves the battlefield before your next end step, it won't be returned to your hand at the beginning of your next end step.")
        ruling("2017-03-14", "If you don't reveal any creature cards, or if you choose not to put a revealed creature card onto the battlefield, all the revealed cards go on the bottom of your library.")
        ruling("2017-03-14", "If you put a creature onto the battlefield this way during your end step, it won't be returned to your hand until your next end step.")
        ruling("2017-03-14", "The triggered ability that the creature gains won't be copied if an effect creates a token that's a copy of that creature or causes another object to become a copy of that creature.")
    }
}
