package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.NoMaximumHandSize
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AnvilOfBogardan = card("Anvil of Bogardan") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Players have no maximum hand size.\n" +
        "At the beginning of each player's draw step, that player draws an additional card, then discards " +
        "a card."

    staticAbility {
        ability = NoMaximumHandSize(Player.Each)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.DRAW)
        val player = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        effect = Effects.DrawCards(1, player) then Effects.Discard(1, player)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141"
        artist = "Roger Raupp"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7ff965dd-54b4-4f21-a52f-81c0dd1e691e.jpg?1783946975"
        ruling("2013-04-15", "The triggered ability is put onto the stack after you have already drawn your card for the turn.")
        ruling("2013-04-15", "If there are two Anvils on the battlefield, they trigger and resolve separately. This means that you first draw one card and discard one card, and then do it again. You do not draw two cards and then discard two cards.")
        ruling("2009-10-01", "If multiple effects modify your hand size, apply them in timestamp order. For example, if you put Null Profusion (an enchantment that says your maximum hand size is two) onto the battlefield and then put Anvil of Bogardan onto the battlefield, you'll have no maximum hand size. However, if those permanents entered in the opposite order, your maximum hand size would be two.")
        ruling("2004-10-04", "If the draw part of the effect is skipped due to a replacement effect, the discard part of the effect is not skipped.")
    }
}
