package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val CurseOfVitality = card("Curse of Vitality") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "Whenever enchanted player is attacked, you gain 2 life. Each opponent attacking that player does " +
        "the same."

    auraTarget = Targets.Player

    triggeredAbility {
        trigger = Triggers.player(Player.EnchantedPlayer).isAttacked()
        val reward = Effects.GainLife(2)
        effect = reward then Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.If(Conditions.YouControl(GameObjectFilter.Creature.attackingEnchantedPlayer()), reward),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "3"
        artist = "Kieran Yanner"
        flavorText = "Good health beckons many a vigorous follower."
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1a80504-d991-4eef-8407-2acf444401f0.jpg?1783935951"
        ruling("2017-08-25", "Each Curse’s ability triggers only once, no matter how many creatures are attacking the enchanted player.")
        ruling("2017-08-25", "A player is attacking another player if they control a creature that’s attacking that player. If no creatures are attacking the enchanted player as a Curse’s ability resolves (most likely because they’ve left the battlefield), only the Curse’s controller performs its actions.")
        ruling("2017-08-25", "If you enchant yourself with one of these Curses, you’ll get its effects whenever another player attacks you.")
        ruling("2017-08-25", "The triggered ability of these Curses won’t trigger if only a planeswalker controlled by the enchanted player is attacked.")
    }
}
