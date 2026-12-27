package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Ferropede = card("Ferropede") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Insect"
    power = 1
    toughness = 1
    oracleText = "This creature can't be blocked.\n" +
        "Whenever this creature deals combat damage to a player, you may remove a counter from target " +
        "permanent."

    flags(AbilityFlag.CANT_BE_BLOCKED)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter.Permanent)
        optional = true
        effect = Effects.RemoveCounterOfAnyKind(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "122"
        artist = "Jeff Easley"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cdf8248c-ef2c-4b1e-8a0b-05def43ca2af.jpg?1783944381"
        ruling("2004-12-01", "Any permanent is a legal target for Ferropede’s last ability, not just one with a counter on it.")
        ruling("2004-12-01", "If there’s more than one type of counter on the targeted permanent, Ferropede’s controller chooses which counter to remove from it.")
    }
}
