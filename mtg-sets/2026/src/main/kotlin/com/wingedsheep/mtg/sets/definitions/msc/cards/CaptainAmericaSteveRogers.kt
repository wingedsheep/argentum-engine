package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CaptainAmericaSteveRogers = card("Captain America, Steve Rogers") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier Hero"
    power = 4
    toughness = 4
    oracleText = "Lifelink (Damage dealt by this creature also causes you to gain that much life.)\n" +
        "Whenever Captain America attacks, put a +1/+1 counter on another target creature you control. " +
        "That creature gains indestructible until end of turn. (Damage and effects that say \"destroy\" " +
        "don't destroy it.)"

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t) then Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "835"
        artist = "Alexander Lozano"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cdbfb76f-0ec1-445f-8341-0a64f495c79f.jpg?1783902999"
    }
}
