package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Jhoira of the Ghitu — Future Sight #157
 * {1}{U}{R} · Legendary Creature — Human Wizard · 2/2
 *
 * {2}, Exile a nonland card from your hand: Put four time counters on the exiled card. If it
 * doesn't have suspend, it gains suspend.
 *
 * - The exile is part of the cost, so the card is already in exile when the ability resolves;
 *   `CardSource.ExiledAsCost` names it, and only while it is still in exile (a card that left
 *   exile in response is a new object, CR 400.7, and gets nothing).
 * - [Effects.Suspend] puts the four time counters on it and stamps the engine's suspended marker.
 *   The marker is how the engine runs suspend's two exile-side triggers (the owner's-upkeep
 *   countdown and the last-counter free cast with haste) for *every* suspended card, printed or
 *   granted, so a card that already has suspend ends up exactly as suspended as one that gains it —
 *   the "if it doesn't have suspend" clause only avoids giving it a redundant second instance.
 */
val JhoiraOfTheGhitu = card("Jhoira of the Ghitu") {
    manaCost = "{1}{U}{R}"
    typeLine = "Legendary Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "{2}, Exile a nonland card from your hand: Put four time counters on the exiled card. " +
        "If it doesn't have suspend, it gains suspend. (At the beginning of your upkeep, remove a time " +
        "counter. When the last is removed, you may cast it without paying its mana cost. If it's a " +
        "creature, it has haste.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.ExileFromHand(1, GameObjectFilter.Nonland))
        effect = Effects.Pipeline {
            val exiled = gather(CardSource.ExiledAsCost)
            ifNotEmpty(exiled) {
                run(Effects.Suspend(exiled.asTarget, timeCounters = 4))
            }
        }
        description = "{2}, Exile a nonland card from your hand: Put four time counters on the exiled " +
            "card. If it doesn't have suspend, it gains suspend."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "157"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f437128-3a87-4958-97d0-3940d8761cba.jpg?1783943093"
        ruling("2024-06-07", "If an effect refers to a \"suspended card,\" that means a card that (1) has suspend, (2) is in exile, and (3) has one or more time counters on it.")
        ruling("2024-06-07", "If the spell requires any targets, those targets are chosen when the spell is finally cast, not when it's exiled.")
        ruling("2024-06-07", "A creature cast using suspend will enter the battlefield with haste. It will have haste until another player gains control of it.")
    }
}
