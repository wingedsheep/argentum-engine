package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CurseOfBounty = card("Curse of Bounty") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "Whenever enchanted player is attacked, untap all nonland permanents you control. Each opponent " +
        "attacking that player untaps all nonland permanents they control."

    auraTarget = Targets.Player

    triggeredAbility {
        trigger = Triggers.player(Player.EnchantedPlayer).isAttacked()
        val reward = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.NonlandPermanent.youControl()),
            Effects.Untap(EffectTarget.IterationEntity),
        )
        effect = reward then Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.If(Conditions.YouControl(GameObjectFilter.Creature.attackingEnchantedPlayer()), reward),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "30"
        artist = "Kieran Yanner"
        flavorText = "Flavorful aromas beckon many a salivating maw."
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f497641-b73a-4399-bc89-5274c42e17cc.jpg?1783935941"
        ruling("2017-08-25", "Each Curse’s ability triggers only once, no matter how many creatures are attacking the enchanted player.")
        ruling("2017-08-25", "A player is attacking another player if they control a creature that’s attacking that player. If no creatures are attacking the enchanted player as a Curse’s ability resolves (most likely because they’ve left the battlefield), only the Curse’s controller performs its actions.")
        ruling("2017-08-25", "The triggered ability of these Curses won’t trigger if only a planeswalker controlled by the enchanted player is attacked.")
        ruling("2017-08-25", "If you enchant yourself with one of these Curses, you’ll get its effects whenever another player attacks you.")
        ruling("2017-08-25", "Untapping an attacking creature doesn’t remove it from combat.")
    }
}
