package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UnifyingTheory = card("Unifying Theory") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever a player casts a spell, that player may pay {2}. If the player does, they draw a card."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        effect = Effects.MayPay(
            cost = Effects.PayDynamicMana(DynamicAmounts.fixed(2), payer = Player.TriggeringPlayer),
            decisionMaker = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            then = Effects.DrawCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "112"
        artist = "Ron Spears"
        flavorText = "Scribbles of a lunatic and formulas of a genius are often indistinguishable."
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8aa4bf82-65e7-4b0c-9f96-dd84a67dcfb2.jpg?1783945252"
    }
}
