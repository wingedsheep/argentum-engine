package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CurseOfTheRestlessDead = card("Curse of the Restless Dead") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "Whenever a land enchanted player controls enters, you create a 2/2 black Zombie creature token " +
        "with decayed. (It can't block. When it attacks, sacrifice it at end of combat.)"

    auraTarget = Targets.Player

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.controlledByEnchantedPlayer()).enters()
        effect = Effects.CreateToken(
            power = 2,
            toughness = 2,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Zombie"),
            keywords = setOf(Keyword.DECAYED),
            imageUri = "https://cards.scryfall.io/normal/front/6/a/6adb8607-1066-451d-a719-74ad32358278.jpg?1783925226"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cdde244a-d2f4-44b3-badd-d6142785e25c.jpg?1783925377"
        ruling("2021-09-24", "Decayed does not create any attacking requirements. You may choose not to attack with a creature that has decayed.")
        ruling("2021-09-24", "Decayed does not grant haste. Creatures with decayed that enter the battlefield during your turn may not attack until your next turn.")
        ruling("2021-09-24", "Decayed represents a static ability and a triggered ability. “Decayed” means “This creature can't block” and “When this creature attacks, sacrifice it at end of combat.”")
        ruling("2021-09-24", "The controller of Curse of the Restless Dead gets the Zombie token. This may not be the same player as the enchanted player.")
        ruling("2021-09-24", "Once a creature with decayed attacks, it will be sacrificed at end of combat, even if it no longer has decayed at that time.")
    }
}
