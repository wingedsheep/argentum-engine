package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Bridge from Below
 * {B}{B}{B}
 * Enchantment
 * Whenever a nontoken creature is put into your graveyard from the battlefield, if this card is in
 * your graveyard, create a 2/2 black Zombie creature token.
 * When a creature is put into an opponent's graveyard from the battlefield, if this card is in your
 * graveyard, exile this card.
 *
 * Both abilities function only from the graveyard (`triggerZone = GRAVEYARD`); on the battlefield
 * the card does nothing. "Put into your / an opponent's graveyard" is ownership, not control, so the
 * subjects are `ownedByYou()` / `ownedByOpponent()` (a graveyard card's controller is its owner).
 * The intervening "if" is re-checked on resolution: once the exile trigger has resolved, pending
 * token triggers create nothing.
 */
val BridgeFromBelow = card("Bridge from Below") {
    manaCost = "{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever a nontoken creature is put into your graveyard from the battlefield, if this card " +
        "is in your graveyard, create a 2/2 black Zombie creature token.\n" +
        "When a creature is put into an opponent's graveyard from the battlefield, if this card is in " +
        "your graveyard, exile this card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken().ownedByYou()).dies()
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.SourceInZone(Zone.GRAVEYARD)
        effect = Effects.CreateToken(
            count = 1,
            power = 2,
            toughness = 2,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Zombie"),
            imageUri = "https://cards.scryfall.io/normal/front/1/7/17f001ab-514b-49e7-a657-b2872ad7a1de.jpg?1767954964"
        )
        description = "Whenever a nontoken creature is put into your graveyard from the battlefield, if " +
            "Bridge from Below is in your graveyard, create a 2/2 black Zombie creature token."
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.ownedByOpponent()).dies()
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.SourceInZone(Zone.GRAVEYARD)
        effect = Effects.Exile(EffectTarget.Self)
        description = "When a creature is put into an opponent's graveyard from the battlefield, if " +
            "Bridge from Below is in your graveyard, exile Bridge from Below."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52c44610-6d4b-4c14-839f-2c085badec90.jpg?1783943111"
        ruling(
            "2018-12-07",
            "Neither ability cares who controlled the creature that died, only which graveyard it was put " +
                "into. This means that if an opponent controls a creature you own, its death causes Bridge " +
                "from Below's first ability to trigger, not its second."
        )
        ruling(
            "2018-12-07",
            "If Bridge from Below isn't in your graveyard immediately before a creature dies, its abilities " +
                "won't trigger at all. If Bridge from Below isn't still in your graveyard as its first ability " +
                "resolves, you won't create a token."
        )
        ruling(
            "2018-12-07",
            "If a nontoken creature you control and a creature an opponent controls die at the same time, you " +
                "choose the order in which Bridge from Below's triggered abilities resolve. You can create a " +
                "token before you exile Bridge from Below."
        )
    }
}
