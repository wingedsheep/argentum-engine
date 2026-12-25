package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Somnophore = card("Somnophore") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever this creature deals damage to a player, tap target creature that player controls. That " +
        "creature doesn't untap during its controller's untap step for as long as this creature remains on " +
        "the battlefield."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter.Creature.controlledByTriggeringPlayer())
        effect = Effects.Tap(t) then
            Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, t, Duration.WhileSourceOnBattlefield())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "97"
        artist = "Andrew Robinson"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c35aa7a8-5579-46b7-83ef-f5ecc2b31847.jpg?1783946355"
        ruling("2004-10-04", "It can end up holding more than one creature tapped.")
        ruling("2004-10-04", "You can choose the same creature more than once (for no additional effect).")
    }
}
