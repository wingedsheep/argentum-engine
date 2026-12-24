package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val CurseOfDisturbance = card("Curse of Disturbance") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "Whenever enchanted player is attacked, create a 2/2 black Zombie creature token. Each opponent " +
        "attacking that player does the same."

    auraTarget = Targets.Player

    triggeredAbility {
        trigger = Triggers.player(Player.EnchantedPlayer).isAttacked()
        val reward = Effects.CreateToken(
            power = 2, toughness = 2,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Zombie"),
            imageUri = "https://cards.scryfall.io/normal/front/d/2/d2bd70ba-91a6-4944-92a1-89d561355c25.jpg?1783935827",
        )
        effect = reward then Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.If(Conditions.YouControl(GameObjectFilter.Creature.attackingEnchantedPlayer()), reward),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Kieran Yanner"
        flavorText = "Sounds of life beckon many a restless soul."
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d022b7d7-e9f5-4f58-8010-331baaa4e3c4.jpg?1783935946"
        ruling("2017-08-25", "The triggered ability of these Curses won’t trigger if only a planeswalker controlled by the enchanted player is attacked.")
        ruling("2017-08-25", "If you enchant yourself with one of these Curses, you’ll get its effects whenever another player attacks you.")
        ruling("2017-08-25", "Each Curse’s ability triggers only once, no matter how many creatures are attacking the enchanted player.")
        ruling("2017-08-25", "A player is attacking another player if they control a creature that’s attacking that player. If no creatures are attacking the enchanted player as a Curse’s ability resolves (most likely because they’ve left the battlefield), only the Curse’s controller performs its actions.")
    }
}
