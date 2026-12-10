package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DamageAsThoughSourceHad
import com.wingedsheep.sdk.scripting.DamageCantBePrevented
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventLifeGain
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Everlasting Torment — Shadowmoor #186 (canonical).
 * {2}{B/R} · Enchantment
 *
 * Players can't gain life.
 * Damage can't be prevented.
 * All damage is dealt as though its source had wither.
 *
 * The first two lines are Leyline of Punishment's replacement pair. The last is
 * [DamageAsThoughSourceHad] over every recipient: the sources don't gain wither (rulings), and it
 * reaches spells and cards outside the battlefield too.
 */
val EverlastingTorment = card("Everlasting Torment") {
    manaCost = "{2}{B/R}"
    colorIdentity = "BR"
    typeLine = "Enchantment"
    oracleText = "Players can't gain life.\n" +
        "Damage can't be prevented.\n" +
        "All damage is dealt as though its source had wither. " +
        "(A source with wither deals damage to creatures in the form of -1/-1 counters.)"

    replacementEffect(PreventLifeGain(appliesTo = EventPattern.LifeGainEvent(player = Player.Each)))
    replacementEffect(DamageCantBePrevented())
    staticAbility { ability = DamageAsThoughSourceHad(Keyword.WITHER) }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "186"
        artist = "Richard Kane Ferguson"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2fa67c32-aeca-473d-994f-58ffc3a6a310.jpg?1783942727"
    }
}
