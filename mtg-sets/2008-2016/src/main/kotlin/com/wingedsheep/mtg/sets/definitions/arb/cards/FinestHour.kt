package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Finest Hour — Alara Reborn #126 (canonical printing)
 * {2}{G}{W}{U} · Enchantment
 *
 * Exalted
 * Whenever a creature you control attacks alone, if it's the first combat phase of the turn, untap
 * that creature. After this phase, there is an additional combat phase.
 *
 * Exalted is engine-handled from the keyword (as on `arb/cards/EthercasteKnight.kt`). The second
 * ability is Raiyuu, Storm's Edge's attacks-alone trigger untapping the lone attacker
 * ([EffectTarget.TriggeringEntity]) and adding a combat-only phase, but with the first-combat check as
 * an intervening "if" (Karlach, Fury of Avernus's [Conditions.IsFirstCombatPhaseOfTurn] guard), so it
 * doesn't trigger at all in the extra combat. No extra main phase, per the ruling.
 */
val FinestHour = card("Finest Hour") {
    manaCost = "{2}{G}{W}{U}"
    colorIdentity = "GWU"
    typeLine = "Enchantment"
    oracleText = "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until " +
        "end of turn.)\n" +
        "Whenever a creature you control attacks alone, if it's the first combat phase of the turn, " +
        "untap that creature. After this phase, there is an additional combat phase."

    keywords(Keyword.EXALTED)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks(setOf(AttackPredicate.Alone))
        interveningIf = Conditions.IsFirstCombatPhaseOfTurn
        effect = Effects.Untap(EffectTarget.TriggeringEntity) then Effects.AddCombatPhase
        description = "Whenever a creature you control attacks alone, if it's the first combat phase of " +
            "the turn, untap that creature. After this phase, there is an additional combat phase."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "Michael Komarck"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3bb726e-e561-4a14-913d-afde1964c64a.jpg?1783942413"
        ruling(
            "2009-05-01",
            "Finest Hour's second ability has an \"intervening 'if' clause.\" The ability won't trigger " +
                "at all unless it's the first combat phase of the turn."
        )
        ruling(
            "2009-05-01",
            "Unlike other similar cards, Finest Hour doesn't create a main phase in between the two combat " +
                "phases. The second combat phase will begin immediately after the current one ends."
        )
    }
}
