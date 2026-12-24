package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CurseOfObsession = card("Curse of Obsession") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura Curse"
    oracleText = "Enchant player\n" +
        "At the beginning of enchanted player's draw step, that player draws two additional cards.\n" +
        "At the beginning of enchanted player's end step, that player discards their hand."

    auraTarget = Targets.Player

    triggeredAbility {
        trigger = Triggers.player(Player.EnchantedPlayer).beginningOf(Step.DRAW)
        effect = Effects.DrawCards(2, EffectTarget.PlayerRef(Player.ActivePlayer))
    }

    triggeredAbility {
        trigger = Triggers.player(Player.EnchantedPlayer).beginningOf(Step.END)
        effect = Patterns.Hand.discardHand(EffectTarget.PlayerRef(Player.ActivePlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Irvin Rodriguez"
        flavorText = "He ripped up board after board until his hands were bloody. Still, he could not find whatever it was he sought."
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69ba6262-a3b1-4009-b2ed-ae684dfae022.jpg?1783925370"
    }
}
