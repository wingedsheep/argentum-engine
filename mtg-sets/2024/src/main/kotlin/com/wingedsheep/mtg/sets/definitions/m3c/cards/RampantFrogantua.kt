package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val RampantFrogantua = card("Rampant Frogantua") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Frog"
    power = 3
    toughness = 3
    oracleText = "Trample\n" +
        "This creature gets +10/+10 for each player who has lost the game.\n" +
        "Whenever this creature deals combat damage to a player, you may mill that many cards. Put any " +
        "number of land cards from among them onto the battlefield tapped."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = GrantDynamicStats(GroupFilter.source(), DynamicAmounts.playersLost() * 10, DynamicAmounts.playersLost() * 10)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(Effects.Pipeline {
            val cards = mill(DynamicAmounts.triggerDamageAmount())
            val lands = chooseAnyNumber(cards, filter = GameObjectFilter.Land, prompt = "Put milled lands onto the battlefield tapped")
            move(lands, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You, ZonePlacement.Tapped))
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Filipe Pagliuso"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/8549b26f-f1fb-42d2-b20d-987e6461d191.jpg?1783911418"
        ruling("2024-06-07", "Rampant Frogantua's second ability counts players who lost the game before Rampant Frogantua entered the battlefield.")
        ruling("2024-06-07", "If the number of cards remaining in your library is less than the amount of combat damage dealt to a player by Rampant Frogantua, you can't choose to mill that many cards with Rampant Frogantua's last ability.")
        ruling("2024-06-07", "Rampant Frogantua's second ability counts every player who has lost, no matter how the player lost the game: due to a state-based action (having 0 or less life, trying to draw a card from an empty library, having 10 or more poison counters), because of a spell or effect that states they lose the game, because your awesome might has left them with no choice other than concession, or for any other reason.")
    }
}
