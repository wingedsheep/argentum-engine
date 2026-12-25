package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KillmongerRuthlessUsurper = card("Killmonger, Ruthless Usurper") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Villain"
    power = 3
    toughness = 3
    oracleText = "Trample\n" +
        "Whenever Killmonger attacks, he gets +1/+0 until end of turn for each artifact defending player " +
        "controls.\n" +
        "Whenever Killmonger deals combat damage to a player, that player sacrifices an artifact of their " +
        "choice and you create a Treasure token."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(DynamicAmounts.battlefield(Player.DefendingPlayer, GameObjectFilter.Artifact).count(), DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Sacrifice(GameObjectFilter.Artifact, 1, EffectTarget.PlayerRef(Player.TriggeringPlayer)) then Effects.CreateTreasure()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "L.A. Draws"
        flavorText = "\"Join me, run, or die. The choice is yours.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0ec1ec8b-24d7-40e4-9e9d-4d9ec4f0a4f8.jpg?1783903282"
    }
}
