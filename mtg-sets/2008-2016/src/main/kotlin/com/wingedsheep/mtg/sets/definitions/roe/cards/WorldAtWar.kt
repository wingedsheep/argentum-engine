package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ExtraPhaseAnchor
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * World at War — Rise of the Eldrazi #172 (canonical printing)
 * {3}{R}{R} · Sorcery
 *
 * After the second main phase this turn, there's an additional combat phase followed by an
 * additional main phase. At the beginning of that combat, untap all creatures that attacked this
 * turn.
 * Rebound
 *
 * The extra phases are anchored to the turn's second main phase ([ExtraPhaseAnchor.MainPhaseOfTurn]),
 * not to the phase the spell resolves in — cast precombat or rebounded in upkeep, they still come
 * after the postcombat main phase. The untap is the extra combat's own beginning trigger (not a
 * resolution-time untap like Relentless Assault), so it reads every creature that attacked this turn,
 * whoever controls it.
 */
val WorldAtWar = card("World at War") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "After the second main phase this turn, there's an additional combat phase followed by an additional main phase. At the beginning of that combat, untap all creatures that attacked this turn.\n" +
        "Rebound (If you cast this spell from your hand, exile it as it resolves. At the beginning of your next upkeep, you may cast this card from exile without paying its mana cost.)"

    keywords(Keyword.REBOUND)

    spell {
        val afterSecondMain = ExtraPhaseAnchor.MainPhaseOfTurn(2)
        effect = Effects.AddCombatPhaseAfter(
            afterSecondMain,
            atBeginningOfThatCombat = Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.attackedThisTurn()),
                Effects.Untap(EffectTarget.IterationEntity)
            )
        ) then Effects.AddMainPhaseAfter(afterSecondMain)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "172"
        artist = "Igor Kieryluk"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a47a05ad-fe86-481e-b770-e1760be4f852.jpg?1783941970"
    }
}
