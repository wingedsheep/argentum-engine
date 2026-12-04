package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mayBeginGameOnBattlefield
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DamageCantBePrevented
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventLifeGain
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Leyline of Punishment — Magic 2011 #148 (canonical; only printing).
 * {2}{R}{R} · Enchantment
 *
 * If this card is in your opening hand, you may begin the game with it on the battlefield.
 * Players can't gain life.
 * Damage can't be prevented.
 *
 * The opening-hand clause is the shared `mayBeginGameOnBattlefield()` helper (Leyline of the Void);
 * the two statics are the same replacement pair Sunspine Lynx uses.
 */
val LeylineOfPunishment = card("Leyline of Punishment") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "If this card is in your opening hand, you may begin the game with it on the battlefield.\n" +
        "Players can't gain life.\n" +
        "Damage can't be prevented."

    mayBeginGameOnBattlefield()

    replacementEffect(PreventLifeGain(appliesTo = EventPattern.LifeGainEvent(player = Player.Each)))
    replacementEffect(DamageCantBePrevented())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "148"
        artist = "Charles Urbach"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51a2eec5-f892-4466-b6c6-960626ba5640.jpg?1783941804"
    }
}
