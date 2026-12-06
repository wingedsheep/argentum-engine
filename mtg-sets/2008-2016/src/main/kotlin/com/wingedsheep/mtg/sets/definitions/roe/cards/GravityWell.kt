package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gravity Well
 * {1}{G}{G}
 * Enchantment
 * Whenever a creature with flying attacks, it loses flying until end of turn.
 *
 * The trigger watches every creature with flying, whoever controls it, and fires once per such
 * attacker. "It" is the triggering attacker; losing flying is a layer-6 ability removal lasting
 * until end of turn, so flying granted after the trigger resolves applies normally.
 */
val GravityWell = card("Gravity Well") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature with flying attacks, it loses flying until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withKeyword(Keyword.FLYING)).attacks()
        effect = Effects.RemoveKeyword(Keyword.FLYING, EffectTarget.TriggeringEntity, Duration.EndOfTurn)
        description = "Whenever a creature with flying attacks, it loses flying until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "185"
        artist = "Rob Alexander"
        flavorText = "Storms spread throughout Oran-Rief, ripping the skies with wind and rain. Airborne creatures sought shelter where they could."
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1feb13d0-1a62-4acd-9267-3b2df4b6a199.jpg?1783941966"
        ruling("2010-06-15", "This ability triggers and resolves during the declare attackers step. The creature will no longer have flying by the time blockers are declared.")
        ruling("2010-06-15", "After attackers are declared and any Gravity Well abilities have resolved, a spell or ability that grants flying to a creature will work normally. This includes other abilities that trigger “whenever [a creature] attacks” (such as the one Order of the Golden Cricket has).")
    }
}
