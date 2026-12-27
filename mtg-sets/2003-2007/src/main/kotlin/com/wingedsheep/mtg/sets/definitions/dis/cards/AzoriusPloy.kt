package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AzoriusPloy = card("Azorius Ploy") {
    manaCost = "{1}{W}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Instant"
    oracleText = "Prevent all combat damage target creature would deal this turn.\n" +
        "Prevent all combat damage that would be dealt to target creature this turn."

    spell {
        val dealer = target(TargetFilter.Creature)
        val recipient = target(TargetFilter.Creature)
        effect = Effects.PreventAllDamageDealtBy(dealer, scope = PreventionScope.CombatOnly) then
            Effects.PreventDamage(target = recipient, combatOnly = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "106"
        artist = "Michael Sutfin"
        flavorText = "Azorius military tactics, like their legal tactics, capitalize on delay and nullification."
        imageUri = "https://cards.scryfall.io/normal/front/7/6/763f2c68-77a9-43e9-8f9b-2f318afcd686.jpg?1783943405"
        ruling("2006-05-01", "The two targets may be the same creature or they may be different creatures.")
    }
}
