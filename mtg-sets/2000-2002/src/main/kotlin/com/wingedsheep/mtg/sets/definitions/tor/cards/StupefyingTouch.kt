package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Stupefying Touch — Torment #48
 * {1}{U} · Enchantment — Aura
 *
 * Enchant creature
 * When this Aura enters, draw a card.
 * Enchanted creature's activated abilities can't be activated.
 *
 * Mana abilities are stopped too, so the activation lock keeps its default scope of every
 * activated ability.
 */
val StupefyingTouch = card("Stupefying Touch") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When this Aura enters, draw a card.\n" +
        "Enchanted creature's activated abilities can't be activated."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
    }

    staticAbility {
        ability = PreventActivatedAbilities(filter = GameObjectFilter.Permanent.attachedToBySource())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "48"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f817379-9c0b-4e43-a345-492516ccb6e1.jpg?1783945161"
        ruling(
            "2016-06-08",
            "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some " +
                "keywords are activated abilities and will have colons in their reminder text."
        )
        ruling(
            "2016-06-08",
            "Unlike many similar abilities, Stupefying Touch's last ability stops mana abilities from " +
                "being activated."
        )
    }
}
