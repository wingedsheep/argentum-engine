package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mayBeginGameOnBattlefield
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Leyline of Vitality — Magic 2011 #183 (canonical; earliest printing).
 * {2}{G}{G} · Enchantment
 *
 * If this card is in your opening hand, you may begin the game with it on the battlefield.
 * Creatures you control get +0/+1.
 * Whenever a creature you control enters, you may gain 1 life.
 *
 * Opening-hand clause is the shared `mayBeginGameOnBattlefield()` helper (Leyline of Punishment);
 * the anthem is Angelic Shield's shape and the trigger is Suture Priest's without "another".
 */
val LeylineOfVitality = card("Leyline of Vitality") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "If this card is in your opening hand, you may begin the game with it on the battlefield.\n" +
        "Creatures you control get +0/+1.\n" +
        "Whenever a creature you control enters, you may gain 1 life."

    mayBeginGameOnBattlefield()

    staticAbility {
        ability = ModifyStats(
            powerBonus = 0,
            toughnessBonus = 1,
            filter = GroupFilter(GameObjectFilter.Creature.youControl())
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
        optional = true
        effect = Effects.GainLife(1)
        description = "Whenever a creature you control enters, you may gain 1 life."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "183"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5318113-9dfb-492c-9151-de90951d881e.jpg?1783941795"
    }
}
