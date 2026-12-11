package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Auntie's Snitch
 * {2}{B}
 * Creature — Goblin Rogue
 * 3/1
 * This creature can't block.
 * Prowl {1}{B} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Goblin or Rogue.)
 * Whenever a Goblin or Rogue you control deals combat damage to a player, if this card is in your
 * graveyard, you may return this card to your hand.
 *
 * The recursion trigger functions only from the graveyard (`triggerZone = Zone.GRAVEYARD`) and fires
 * once per Goblin or Rogue that connects (a per-creature damage observer, as Moria Marauder). The
 * intervening "if" is re-checked on resolution, so once one instance has returned the card the rest
 * do nothing.
 */
val AuntiesSnitch = card("Auntie's Snitch") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Goblin Rogue"
    power = 3
    toughness = 1
    oracleText = "This creature can't block.\n" +
        "Prowl {1}{B} (You may cast this for its prowl cost if you dealt combat damage to a player this turn with a Goblin or Rogue.)\n" +
        "Whenever a Goblin or Rogue you control deals combat damage to a player, if this card is in your " +
        "graveyard, you may return this card to your hand."

    staticAbility { ability = CantBlock() }

    keywordAbility(KeywordAbility.prowl("{1}{B}"))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withAnySubtype("Goblin", "Rogue").youControl())
            .dealsCombatDamage(Recipient.AnyPlayer)
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.SourceInZone(Zone.GRAVEYARD)
        effect = Effects.May(Effects.ReturnToHandFromGraveyard(EffectTarget.Self))
        description = "Whenever a Goblin or Rogue you control deals combat damage to a player, if this " +
            "card is in your graveyard, you may return this card to your hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Warren Mahy"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc5caf12-9358-490b-aafa-fc4d2b8b9b22.jpg?1783942794"
        ruling(
            "2008-04-01",
            "The last ability will trigger only if Auntie's Snitch is in your graveyard at the moment a Goblin " +
                "or Rogue deals combat damage to a player. The ability will check again when it tries to " +
                "resolve. If Auntie's Snitch hasn't left the graveyard by this time, you may return it to your hand."
        )
        ruling(
            "2008-04-01",
            "If a Goblin or Rogue you control deals combat damage to a player while Auntie's Snitch is in your " +
                "graveyard, you can return Auntie's Snitch to your hand, then you can cast it for its prowl " +
                "cost that turn."
        )
    }
}
