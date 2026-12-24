package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val BragoKingEternal = card("Brago, King Eternal") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Spirit Noble"
    power = 2
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever Brago deals combat damage to a player, exile any number of target nonland permanents you " +
        "control, then return those cards to the battlefield under their owner's control."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        target(TargetObject(filter = TargetFilter.NonlandPermanent.youControl(), unlimited = true))
        effect = Effects.Pipeline {
            val permanents = gather(CardSource.ChosenTargets)
            val exiled = moveTracked(permanents, CardDestination.ToZone(Zone.EXILE))
            move(exiled, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Karla Ortiz"
        flavorText = "\"My rule persists beyond death itself.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/6/1691145e-e9c2-45e7-be35-83245a6e5eaf.jpg?1783939373"
        ruling("2020-11-10", "You may exile and return Brago using its own ability.")
        ruling("2020-11-10", "Brago's last ability exiles and returns all the targets during the combat damage step, after combat damage is dealt. You can't target any creature that didn't survive combat.")
        ruling("2020-11-10", "If you exile an Aura with Brago's last ability, the Aura's owner chooses what it will enchant as it comes back onto the battlefield. An Aura put onto the battlefield this way doesn't target anything (so it could be attached to an opponent's permanent with hexproof, for example), but the Aura's enchant ability restricts what it can be attached to. The Aura can't enter the battlefield enchanting a permanent that enters the battlefield at the same time. If the Aura can't legally be attached to anything, it remains exiled.")
    }
}
