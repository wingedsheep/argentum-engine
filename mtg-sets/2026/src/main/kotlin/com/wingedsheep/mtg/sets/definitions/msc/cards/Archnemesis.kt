package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Archnemesis = card("Archnemesis") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant opponent\n" +
        "Whenever you attack enchanted player, that player loses 2 life. You draw a card and gain 2 life.\n" +
        "Whenever a player attacks you, you may attach this Aura to that player."

    auraTarget = Targets.Opponent

    triggeredAbility {
        trigger = Triggers.you.attacks(with = GameObjectFilter.Creature.attackingEnchantedPlayer())
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.EnchantedPlayer)) then
            Effects.DrawCards(1) then Effects.GainLife(2)
    }

    triggeredAbility {
        trigger = Triggers.you.isAttacked()
        effect = Effects.May(Effects.AttachToChosenHost(EffectTarget.Self, playerHosts = Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "Riccardo Federici"
        flavorText = "Rivals at the start, and rivals to the end."
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b440109f-af52-415e-94d3-d4997f5bee3e.jpg?1783903274"
    }
}
