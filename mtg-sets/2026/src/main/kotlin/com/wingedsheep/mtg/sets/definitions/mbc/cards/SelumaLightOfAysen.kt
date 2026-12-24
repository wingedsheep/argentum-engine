package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CommanderDeckRule
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SelumaLightOfAysen = card("Seluma, Light of Aysen") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Angel Warrior"
    power = 4
    toughness = 4
    oracleText = "Rulebreaker — A deck with this commander can have Angel cards of any color identity and any basic " +
        "land cards.\n" +
        "Flying\n" +
        "Whenever Seluma deals combat damage to a player, return target Angel creature card from your " +
        "graveyard to the battlefield."

    commanderDeckRule = CommanderDeckRule(offIdentity = GameObjectFilter.BasicLand or GameObjectFilter.Any.withSubtype("Angel"))

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter(GameObjectFilter.Creature.withSubtype("Angel").ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1eb501cc-0f83-40ca-8987-424bbee5f584.jpg?1792739677"
    }
}
