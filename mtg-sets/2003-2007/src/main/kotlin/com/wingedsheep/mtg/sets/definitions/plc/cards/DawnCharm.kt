package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Dawn Charm
 * {1}{W}
 * Instant
 * Choose one —
 * • Prevent all combat damage that would be dealt this turn.
 * • Regenerate target creature.
 * • Counter target spell that targets you.
 *
 * The third mode can target a spell with several targets as long as at least one of them is you.
 */
val DawnCharm = card("Dawn Charm") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Prevent all combat damage that would be dealt this turn.\n" +
        "• Regenerate target creature.\n" +
        "• Counter target spell that targets you."

    spell {
        modal(chooseCount = 1) {
            mode("Prevent all combat damage that would be dealt this turn") {
                effect = Effects.PreventAllCombatDamage()
            }
            mode("Regenerate target creature") {
                val t = target(TargetFilter.Creature)
                effect = Effects.Regenerate(t)
            }
            mode("Counter target spell that targets you") {
                target(TargetFilter.SpellOnStack.targetsPlayer(Player.You))
                effect = Effects.CounterSpell()
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "4"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4c9667b-1d94-42eb-ae8e-1ae4755e200a.jpg?1783943171"
        ruling("2018-12-07", "Dawn Charm's third mode can target a spell that has multiple targets, as long as at least one of those targets is you.")
    }
}
