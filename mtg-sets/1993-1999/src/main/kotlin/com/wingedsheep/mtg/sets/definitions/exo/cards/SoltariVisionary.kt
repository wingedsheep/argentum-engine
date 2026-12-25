package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SoltariVisionary = card("Soltari Visionary") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Soltari Cleric"
    power = 2
    toughness = 2
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Whenever this creature deals damage to a player, destroy target enchantment that player controls."

    keywords(Keyword.SHADOW)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter.Enchantment.controlledByTriggeringPlayer())
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "20"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a3ae384-7b60-4264-9dc1-1613917168ca.jpg?1783946528"
        ruling("2021-03-19", "Once a creature has been blocked, that creature remains blocked and will deal and be dealt combat damage even if it gains or loses shadow or if the blocking creature gains or loses shadow.")
        ruling("2021-03-19", "If an attacking creature has multiple evasion abilities, such as shadow and flying, a creature can block it only if that creature satisfies all of the appropriate evasion abilities.")
        ruling("2021-03-19", "Multiple instances of shadow on the same creature are redundant.")
        ruling("2004-10-04", "If the damaged player controls any enchantments, you must choose one to be destroyed. If they do not, nothing happens.")
    }
}
