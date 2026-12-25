package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JocastaAutomatonAvenger = card("Jocasta, Automaton Avenger") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Legendary Artifact Creature — Robot Hero"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever your commander deals combat damage to a player, put a +1/+1 counter on Jocasta.\n" +
        "Whenever you attack with your commander, if this card is in your graveyard, you may return it to " +
        "the battlefield tapped and attacking."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.commander().ownedByYou()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.attacks(with = GameObjectFilter.Creature.commander().ownedByYou())
        triggerZone = Zone.GRAVEYARD
        effect = Effects.May(Effects.Pipeline {
            val self = gather(CardSource.Entity(EffectTarget.Self))
            move(
                self, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.TappedAndAttacking),
                attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES
            )
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "108"
        artist = "Myles Wohl"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f666e211-0d80-4f01-b206-dac19bcbcfa7.jpg?1783903267"
    }
}
