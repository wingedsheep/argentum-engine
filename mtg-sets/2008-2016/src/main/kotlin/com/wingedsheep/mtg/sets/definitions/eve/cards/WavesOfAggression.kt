package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Waves of Aggression
 * {3}{R/W}{R/W}
 * Sorcery
 * Untap all creatures that attacked this turn. After this main phase, there is an additional
 * combat phase followed by an additional main phase.
 * Retrace (You may cast this card from your graveyard by discarding a land card in addition to
 * paying its other costs.)
 *
 * - The spell body is Relentless Assault's: untap every creature that attacked at any point this
 *   turn, then add a combat phase and a main phase after this one.
 * - Retrace is the graveyard self-cast permission with a land-discard additional cost (see Flame Jab).
 */
val WavesOfAggression = card("Waves of Aggression") {
    manaCost = "{3}{R/W}{R/W}"
    colorIdentity = "RW"
    typeLine = "Sorcery"
    oracleText = "Untap all creatures that attacked this turn. After this main phase, there is an additional " +
        "combat phase followed by an additional main phase.\n" +
        "Retrace (You may cast this card from your graveyard by discarding a land card in addition to " +
        "paying its other costs.)"

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.attackedThisTurn()),
            Effects.Untap(EffectTarget.IterationEntity)
        ) then Effects.AddCombatPhase then Effects.AddMainPhase
    }

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            additionalCost = Costs.additional.DiscardCards(1, GameObjectFilter.Land)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "148"
        artist = "Jim Pavelec"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/83d52ba7-ffb3-4c24-85d8-8635ef1880d9.jpg?1783942661"
        ruling(
            "2008-08-01",
            "If it's somehow not a main phase when Waves of Aggression resolves, all it does is untap all " +
                "creatures that attacked that turn. No new phases are created."
        )
        ruling(
            "2008-08-01",
            "Waves of Aggression untaps all creatures that attacked this turn, not just those that attacked " +
                "during the most recent combat phase."
        )
        ruling(
            "2008-08-01",
            "When a retrace card you cast from your graveyard resolves, fails to resolve, or is countered, it's " +
                "put back into your graveyard. You may use the retrace ability to cast it again."
        )
    }
}
