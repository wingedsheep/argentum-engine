package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.partnerWith
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoulbladeCorrupter = card("Soulblade Corrupter") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Warrior"
    power = 3
    toughness = 3
    oracleText = "Partner with Soulblade Renewer (When this creature enters, target player may put Soulblade Renewer into their hand from their library, then shuffle.)\n" +
        "Deathtouch\n" +
        "Whenever a creature with a +1/+1 counter on it attacks one of your opponents, that creature gains deathtouch until end of turn."

    partnerWith("Soulblade Renewer")

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withCounter(CounterType.PLUS_ONE_PLUS_ONE)).attacks()
        triggerRestriction = Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Creature.attackingAnOpponent())
        effect = Effects.GrantKeyword(Keyword.DEATHTOUCH, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Suzanne Helmigh"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d65c040-42f5-4ea0-a313-0e2b364e55df.jpg?1783934873"
        ruling("2018-06-08", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren't included in the ability's reminder text.")
        ruling("2018-06-08", "A nonlegendary creature can't be your commander, even if it has a \"partner with\" ability.")
        ruling("2018-06-08", "Soulblade Corrupter's last ability will trigger if a creature an opponent controls with a +1/+1 counter on it attacks another player who's also your opponent.")
        ruling("2018-06-08", "Soulblade Corrupter's last ability won't trigger if a creature without any +1/+1 counters on it attacks and receives a +1/+1 counter any time after attacking.")
        ruling("2018-06-08", "\"Partner with [name]\" represents two abilities. The first is a triggered ability: \"When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle their library.\"")
        ruling("2018-06-08", "Soulblade Corrupter's last ability won't trigger if a creature attacks a planeswalker.")
    }
}
