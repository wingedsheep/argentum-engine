package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetChooser

val CurseOfInertia = card("Curse of Inertia") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "Whenever a player attacks enchanted player with one or more creatures, that attacking player may " +
        "tap or untap target permanent of their choice."

    auraTarget = Targets.Player

    triggeredAbility {
        trigger = Triggers.player(Player.EnchantedPlayer).isAttacked()
        val permanent = target(TargetFilter.Permanent, chooser = TargetChooser.TriggeringPlayer)
        effect = Effects.ForEachPlayer(
            Player.TriggeringPlayer,
            Effects.May(
                Effects.Modal(
                    modes = listOf(
                        Mode.noTarget(Effects.Tap(permanent), "Tap that permanent"),
                        Mode.noTarget(Effects.Untap(permanent), "Untap that permanent"),
                    ),
                    chooseCount = 1,
                    countsAsModalSpell = false,
                )
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "36"
        artist = "Jasper Sandner"
        flavorText = "\"As long as I pull the strings, you will dance.\"\n—Tezzeret"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f6073c3-43aa-441f-98fe-0135f96ffa04.jpg?1783939685"
        ruling("2013-10-17", "Each of the Curses can be attached to any player, including the player who cast the Curse.")
        ruling("2013-10-17", "Curse is an enchantment type, not a creature type (or any other kind of subtype).")
        ruling("2013-10-17", "The Curse subtype has no inherent rules meaning, but two cards in the Innistrad set (Bitterheart Witch and Witchbane Orb) refer to Curses.")
        ruling("2013-10-17", "Curse of Inertia’s ability will trigger only once per attacking player per combat phase, no matter how many creatures that player attacks with.")
        ruling("2013-10-17", "A Curse spell targets the player it will enchant like any other Aura spell, and a Curse stays on the battlefield like any other Aura. If the enchanted player gains protection from the Curse’s color (or any other characteristic the Curse has), the Curse will be put into its owner’s graveyard.")
        ruling("2013-10-17", "Even though the attacking player chooses the target of the ability, the ability is still controlled by the player who controls Curse of Inertia. Notably, a creature with hexproof controlled by the player who controls Curse of Inertia could be chosen, even though another player may be choosing the target.")
        ruling("2013-10-17", "The ability won’t trigger when a creature attacks a planeswalker controlled by the enchanted player.")
    }
}
