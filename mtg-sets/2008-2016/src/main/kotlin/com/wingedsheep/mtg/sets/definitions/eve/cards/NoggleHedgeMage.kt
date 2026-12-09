package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Noggle Hedge-Mage
 * {2}{U/R}
 * Creature — Noggle Wizard
 * 2/2
 *
 * When this creature enters, if you control two or more Islands, you may tap two target permanents.
 * When this creature enters, if you control two or more Mountains, you may have this creature deal
 * 2 damage to target player or planeswalker.
 *
 * Hedge-Mage cycle shape — see [DuergarHedgeMage]. "Two target permanents" is exactly two: the
 * ability can't be put on the stack without two legal targets.
 */
val NoggleHedgeMage = card("Noggle Hedge-Mage") {
    manaCost = "{2}{U/R}"
    typeLine = "Creature — Noggle Wizard"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, if you control two or more Islands, you may tap two target permanents.\n" +
        "When this creature enters, if you control two or more Mountains, you may have this creature deal 2 damage to target player or planeswalker."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouControlAtLeast(2, GameObjectFilter.Land.withSubtype("Island"))
        optional = true
        targets(TargetFilter.Permanent, count = 2)
        effect = Effects.TapEachTarget()
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouControlAtLeast(2, GameObjectFilter.Land.withSubtype("Mountain"))
        optional = true
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(2, victim)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Larry MacDougall"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/497e1713-dd2d-4f25-8c8c-0c515eec7040.jpg?1783942671"
        ruling("2008-08-01", "Each of the triggered abilities has an \"intervening 'if' clause.\" That means (1) the ability won't trigger at all unless you control two or more lands of the appropriate land type when the Hedge-Mage enters, and (2) the ability will do nothing if you don't control two or more lands of the appropriate land type by the time it resolves.")
        ruling("2008-08-01", "Both abilities trigger at the same time. You can put them on the stack in any order.")
        ruling("2008-08-01", "Each of the triggered abilities look at your lands individually. This means that if you only control two dual-lands of the appropriate types, both of the abilities will trigger.")
        ruling("2008-08-01", "Both abilities are optional; you choose whether to use them when they resolve. If an ability has a target, you must choose a target even if you don't plan to use the ability.")
    }
}
